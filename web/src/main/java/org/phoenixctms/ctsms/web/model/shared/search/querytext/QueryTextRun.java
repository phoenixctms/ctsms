package org.phoenixctms.ctsms.web.model.shared.search.querytext;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.phoenixctms.ctsms.vo.CriterionInVO;

/**
 * State of one background query agent run, shared between the worker thread and the polling view.
 */
public class QueryTextRun {

	public enum Status {
		RUNNING, DONE, FAILED, CANCELLED
	}

	private final long startMillis = System.currentTimeMillis();
	private final List<String> steps = new ArrayList<String>();
	// the user's request in natural language, null if a query was given to improve
	private final String naturalLanguageRequest;
	private volatile Status status = Status.RUNNING;
	private volatile long endMillis;
	private volatile String answer;
	private volatile String note;
	private volatile String lastValidText;
	private volatile Collection<CriterionInVO> lastValidCriterions;
	private volatile String error;
	private volatile boolean applied;
	private volatile boolean truncated;
	private volatile Thread thread;
	// when the view polled the run last: a run nobody polls any more, e.g. after the page was left, is cancelled
	private volatile long lastPolledMillis = startMillis;
	// when the model streamed something or a tool ran last: a run without either for the timeout is stuck
	private volatile long lastActivityMillis = startMillis;
	// a tool at work, e.g. counting sets in the database, is activity for as long as it runs
	private volatile boolean toolRunning;
	// the model round in progress, shown below the steps while it streams; guarded by steps
	private int liveRound;
	private long liveStartMillis;
	private int liveChunks;
	private String liveKind;
	private final StringBuilder liveText = new StringBuilder();
	private static final int LIVE_TEXT_LENGTH = 300;

	public QueryTextRun(String naturalLanguageRequest) {
		this.naturalLanguageRequest = naturalLanguageRequest;
	}

	/**
	 * Notes that the model or a tool is still at work.
	 */
	void activity() {
		lastActivityMillis = System.currentTimeMillis();
	}

	/**
	 * Notes that a tool starts or finished; langchain4j runs the tools of a round one after the other.
	 */
	void toolRunning(boolean running) {
		toolRunning = running;
		activity();
	}

	/**
	 * How long neither the model streamed anything nor a tool ran.
	 */
	long getInactiveMillis() {
		return toolRunning ? 0L : System.currentTimeMillis() - lastActivityMillis;
	}

	/**
	 * Starts the live line of a model round.
	 */
	void startRound(int round) {
		synchronized (steps) {
			liveRound = round;
			liveStartMillis = System.currentTimeMillis();
			liveChunks = 0;
			liveKind = null;
			liveText.setLength(0);
		}
		activity();
	}

	/**
	 * Adds a streamed piece of the round in progress: its kind (thinking, writing, a tool call) and its text, of which the end is shown.
	 */
	void addRoundText(String kind, String text) {
		synchronized (steps) {
			if (liveRound > 0) {
				if (!kind.equals(liveKind)) {
					liveKind = kind;
					liveText.setLength(0);
				}
				liveChunks++;
				if (text != null) {
					liveText.append(text);
					if (liveText.length() > 2 * LIVE_TEXT_LENGTH) {
						liveText.delete(0, liveText.length() - LIVE_TEXT_LENGTH);
					}
				}
			}
		}
		activity();
	}

	/**
	 * Ends the live line once the round is listed as a step.
	 */
	void endRound() {
		synchronized (steps) {
			liveRound = 0;
		}
		activity();
	}

	private String liveStep() {
		StringBuilder line = new StringBuilder();
		line.append('#').append(liveRound).append(' ').append(String.format("%.1fs", (System.currentTimeMillis() - liveStartMillis) / 1000.0));
		line.append(", ").append(liveChunks).append(" tokens so far");
		if (liveKind != null) {
			String flat = liveText.toString().replaceAll("\\s+", " ").trim();
			line.append(", ").append(liveKind).append(": ");
			line.append(flat.length() > LIVE_TEXT_LENGTH ? "..." + flat.substring(flat.length() - LIVE_TEXT_LENGTH) : flat);
		}
		return line.toString();
	}

	/**
	 * Notes that the view still polls the run.
	 */
	public void touch() {
		lastPolledMillis = System.currentTimeMillis();
	}

	/**
	 * How long the view has not polled the run.
	 */
	long getUnpolledMillis() {
		return System.currentTimeMillis() - lastPolledMillis;
	}

	public String getNaturalLanguageRequest() {
		return naturalLanguageRequest;
	}

	public void addStep(String step) {
		synchronized (steps) {
			steps.add(step);
		}
	}

	public synchronized void cancel() {
		if (status == Status.RUNNING) {
			// end time first: the unsynchronized getElapsedMillis() reads it once the status is final
			endMillis = System.currentTimeMillis();
			status = Status.CANCELLED;
			addStep("cancelled");
			Thread worker = thread;
			if (worker != null) {
				worker.interrupt();
			}
		}
	}

	synchronized void done(String answer, String note, String lastValidText, Collection<CriterionInVO> lastValidCriterions) {
		if (status == Status.RUNNING) {
			this.answer = answer;
			this.note = note;
			this.lastValidText = lastValidText;
			this.lastValidCriterions = lastValidCriterions;
			endMillis = System.currentTimeMillis();
			status = Status.DONE;
		}
	}

	synchronized void failed(String error) {
		if (status == Status.RUNNING) {
			this.error = error;
			endMillis = System.currentTimeMillis();
			status = Status.FAILED;
		}
	}

	public String getAnswer() {
		return answer;
	}

	/**
	 * Short model note about omitted criteria or why the query is empty, if any.
	 */
	public String getNote() {
		return note;
	}

	public long getElapsedMillis() {
		return (status == Status.RUNNING ? System.currentTimeMillis() : endMillis) - startMillis;
	}

	public String getError() {
		return error;
	}

	public String getLastValidText() {
		return lastValidText;
	}

	public Collection<CriterionInVO> getLastValidCriterions() {
		return lastValidCriterions;
	}

	public Status getStatus() {
		return status;
	}

	public List<String> getSteps() {
		synchronized (steps) {
			ArrayList<String> result = new ArrayList<String>(steps);
			if (status == Status.RUNNING && liveRound > 0) {
				result.add(liveStep());
			}
			return result;
		}
	}

	public boolean isApplied() {
		return applied;
	}

	public boolean isRunning() {
		return status == Status.RUNNING;
	}

	/**
	 * Whether the last model round, the one giving the answer, stopped at the output token limit.
	 */
	public boolean isTruncated() {
		return truncated;
	}

	void setTruncated(boolean truncated) {
		this.truncated = truncated;
	}

	/**
	 * Marks the finished run as handed to the view, so the result is applied only once.
	 */
	public synchronized boolean markApplied() {
		if (status == Status.RUNNING || applied) {
			return false;
		}
		applied = true;
		return true;
	}

	void setThread(Thread thread) {
		this.thread = thread;
	}
}
