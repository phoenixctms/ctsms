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

	/**
	 * What the model streams in the round in progress.
	 */
	enum LiveKind {
		THINKING, WRITING, TOOL_CALL
	}

	private static final int LIVE_TEXT_LENGTH = 300;
	private final long startMillis = System.currentTimeMillis();
	private final List<QueryTextStep> steps = new ArrayList<QueryTextStep>();
	// the user's request in natural language, null if a query was given to improve
	private final String naturalLanguageRequest;
	private volatile Status status = Status.RUNNING;
	private volatile long endMillis;
	private volatile QueryTextAnswer answer;
	private volatile boolean continued;
	private volatile boolean answerUnchecked;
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
	private LiveKind liveKind;
	private String liveTool;
	private final StringBuilder liveText = new StringBuilder();
	// for the line at the end of the run
	private int rounds;
	private int toolCalls;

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
			liveTool = null;
			liveText.setLength(0);
		}
		activity();
	}

	/**
	 * Adds a streamed piece of the round in progress: its kind, the tool it calls if any, and its text, of which the end is shown.
	 */
	void addRoundText(LiveKind kind, String toolName, String text) {
		synchronized (steps) {
			if (liveRound > 0) {
				if (kind != liveKind || (toolName != null && !toolName.equals(liveTool))) {
					liveKind = kind;
					liveTool = toolName;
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

	// the round in progress: what the model does, and the end of its text below
	private void addLiveSteps(List<QueryTextStep> result) {
		String elapsed = QueryTextStep.formatDuration(System.currentTimeMillis() - liveStartMillis);
		Integer round = Integer.valueOf(liveRound);
		Integer tokens = Integer.valueOf(liveChunks);
		if (liveKind == null) {
			result.add(new QueryTextStep(QueryTextStep.Kind.LIVE, false, null, "search_query_text_step_live_waiting", round, elapsed));
			return;
		}
		switch (liveKind) {
			case WRITING:
				result.add(new QueryTextStep(QueryTextStep.Kind.LIVE, false, null, "search_query_text_step_live_writing", round, elapsed, tokens));
				break;
			case TOOL_CALL:
				result.add(new QueryTextStep(QueryTextStep.Kind.LIVE, false, null, "search_query_text_step_live_tool", round, elapsed, tokens,
						QueryTextStep.toolAction(liveTool)));
				break;
			default:
				result.add(new QueryTextStep(QueryTextStep.Kind.LIVE, false, null, "search_query_text_step_live_thinking", round, elapsed, tokens));
				break;
		}
		String flat = liveText.toString().replaceAll("\\s+", " ").trim();
		if (flat.length() > 0) {
			result.add(new QueryTextStep(QueryTextStep.Kind.THOUGHTS, false, null, "search_query_text_step_text",
					flat.length() > LIVE_TEXT_LENGTH ? "..." + flat.substring(flat.length() - LIVE_TEXT_LENGTH) : flat));
		}
	}

	/**
	 * Counts a finished model round and a finished tool call, for the line at the end of the run.
	 */
	void countRound() {
		synchronized (steps) {
			rounds++;
		}
	}

	void countToolCall() {
		synchronized (steps) {
			toolCalls++;
		}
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

	void addStep(QueryTextStep step) {
		synchronized (steps) {
			steps.add(step);
		}
	}

	void addStep(QueryTextStep.Kind kind, boolean error, String detail, String key, Object... args) {
		addStep(new QueryTextStep(kind, error, detail, key, args));
	}

	public synchronized void cancel() {
		if (status == Status.RUNNING) {
			// end time first: the unsynchronized getElapsedMillis() reads it once the status is final
			endMillis = System.currentTimeMillis();
			status = Status.CANCELLED;
			addStep(QueryTextStep.Kind.INFO, false, null, "search_query_text_step_cancelled");
			Thread worker = thread;
			if (worker != null) {
				worker.interrupt();
			}
		}
	}

	synchronized void done(QueryTextAnswer answer, String lastValidText, Collection<CriterionInVO> lastValidCriterions) {
		if (status == Status.RUNNING) {
			this.answer = answer;
			this.lastValidText = lastValidText;
			this.lastValidCriterions = lastValidCriterions;
			endMillis = System.currentTimeMillis();
			// a run that ran out of tokens without a query ends with that round, not with a done line; an answer of only a title is no query
			String query = answer.getQuery();
			if (!truncated || (query != null && query.trim().length() > 0) || lastValidText != null) {
				synchronized (steps) {
					addStep(QueryTextStep.Kind.DONE, false, null, "search_query_text_step_done", QueryTextStep.formatDuration(endMillis - startMillis),
							Integer.valueOf(rounds), Integer.valueOf(toolCalls));
				}
			}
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

	public QueryTextAnswer getAnswer() {
		return answer;
	}

	/**
	 * Short model note about omitted criteria or why the query is empty, if any.
	 */
	public String getNote() {
		return answer == null ? null : answer.getNote();
	}

	public String getTitle() {
		return answer == null ? null : answer.getTitle();
	}

	public String getDescription() {
		return answer == null ? null : answer.getDescription();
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

	public List<QueryTextStep> getSteps() {
		synchronized (steps) {
			ArrayList<QueryTextStep> result = new ArrayList<QueryTextStep>(steps);
			if (status == Status.RUNNING && liveRound > 0) {
				addLiveSteps(result);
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

	/**
	 * Whether the model had to be asked to go on, as it ended without an answer.
	 */
	public boolean isContinued() {
		return continued;
	}

	void setContinued(boolean continued) {
		this.continued = continued;
	}

	/**
	 * Whether the query of the answer is another one than the last query parseQuery accepted, also after the model was asked to check it.
	 * The editor then shows the accepted query, and the title and description of the answer may describe the other one.
	 */
	public boolean isAnswerUnchecked() {
		return answerUnchecked;
	}

	void setAnswerUnchecked(boolean answerUnchecked) {
		this.answerUnchecked = answerUnchecked;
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
