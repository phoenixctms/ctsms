package org.phoenixctms.ctsms.web.model.shared.search.querytext;

import org.phoenixctms.ctsms.web.bundle.Labels;

/**
 * One line of the progress panel of a query agent run. It holds a label key and its arguments and is translated only when the panel renders,
 * as the worker thread that adds it has no faces context and no locale. The detail is the technical text, shown as the tooltip.
 */
public final class QueryTextStep {

	public enum Kind {
		// the model and server of the run
		MODEL,
		// a finished model round
		ROUND,
		// a tool call with its result
		TOOL,
		// the end of the thinking of a round that ran out of tokens, or of the round in progress
		THOUGHTS,
		// any other note, such as asking the model to continue
		INFO,
		// the round in progress
		LIVE,
		// the end of the run
		DONE
	}

	/**
	 * An argument that is itself a label, such as the action of a tool.
	 */
	public static final class Label {

		private final String key;

		public Label(String key) {
			this.key = key;
		}
	}

	private static final String STYLE_CLASS_PREFIX = "ctsms-query-text-step-";
	private final Kind kind;
	private final boolean error;
	private final String key;
	private final Object[] args;
	private final String detail;

	public QueryTextStep(Kind kind, boolean error, String detail, String key, Object... args) {
		this.kind = kind;
		this.error = error;
		this.detail = detail;
		this.key = key;
		this.args = args;
	}

	public QueryTextStep withDetail(String newDetail) {
		return new QueryTextStep(kind, error, newDetail, key, args);
	}

	public Kind getKind() {
		return kind;
	}

	public boolean isError() {
		return error;
	}

	public String getDetail() {
		return detail;
	}

	public String getStyleClass() {
		return STYLE_CLASS_PREFIX + kind.name().toLowerCase() + (error ? " " + STYLE_CLASS_PREFIX + "error" : "");
	}

	public String getText() {
		Object[] localized = new Object[args.length];
		for (int i = 0; i < args.length; i++) {
			localized[i] = args[i] instanceof Label ? Labels.getStringLocalized(((Label) args[i]).key) : args[i];
		}
		return Labels.getMessageLocalized(key, localized);
	}

	/**
	 * A duration as the panel shows it: seconds below a minute, else minutes and seconds.
	 */
	public static String formatDuration(long millis) {
		long seconds = Math.round(millis / 1000.0);
		if (seconds < 60L) {
			return seconds + " s";
		}
		return String.format("%d:%02d min", seconds / 60L, seconds % 60L);
	}

	/**
	 * The action of a tool, such as looking up fields, as a label argument.
	 */
	public static Label toolAction(String toolName) {
		return new Label("search_query_text_tool_" + toolName);
	}
}
