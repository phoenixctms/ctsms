package org.phoenixctms.ctsms.web.model.shared.search.querytext;

import java.util.Iterator;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.web.bundle.Labels;

/**
 * Splits the model's final answer into the query body and an optional note line.
 * <p>
 * The title, description and note headings are the search_query_text_llm_*_heading labels, which the prompts tell the model to write and
 * the comments on top of a generated query show. They are recognized in every supported language, so a query text written in one UI
 * language is still read in another.
 */
public final class QueryTextAnswer {

	// the first line of a query that does not start with a criterion: a parenthesis of its own, a JSON array, a facet placeholder or a comment
	private static final Pattern QUERY_START = Pattern.compile("[(\\s]+|\\[\\s*(?:[\\]{\"].*|//.*)?|\\{\\s*F\\d+[^}]*\\}\\s*|(?:#|//).*", Pattern.CASE_INSENSITIVE);
	private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.MULTILINE;
	// the colon after a heading, also the full-width one of Chinese and Japanese
	private static final String COLON = "[ \\t]*[:\\uFF1A]";

	/**
	 * The indent of the text below a section heading in the comments on top of a generated query, e.g. # Title: then #   Type 1 diabetics.
	 */
	public static final String SECTION_INDENT = "  ";

	// built once from the labels of all languages, on first use
	private static final class Headings {

		// a line naming the query or describing it, also as a comment line of either format, e.g. # Title: Type 1 diabetics on a pump.
		// group 1 is the comment prefix, group 2 the text after the colon, which is empty for a heading with the text in indented lines below
		private static final Pattern TITLE_LINE = headingLine("search_query_text_llm_title_heading");
		private static final Pattern DESCRIPTION_LINE = headingLine("search_query_text_llm_description_heading");
		// a note heading at the start of a line (prompt: blank line then one Note: line); mid-line it stays inside a criterion value,
		// e.g. Text value = Patient Note: pending
		private static final Pattern NOTE_START = Pattern.compile("^[ \\t]*" + anyOf("search_query_text_llm_note_heading", true) + COLON, FLAGS);
		// a note that says there is nothing to note, such as Note: None.
		private static final Pattern EMPTY_NOTE = Pattern.compile("(?:" + anyOf("search_query_text_llm_empty_note", false) + "|-+)[ .!\\u3002]*",
				Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

		private static Pattern headingLine(String l10nKey) {
			return Pattern.compile("^[ \\t]*(#|//)?[ \\t]*" + anyOf(l10nKey, true) + COLON + "[ \\t]*(.*?)[ \\t]*$", FLAGS);
		}

		/**
		 * A non-capturing group of the label's texts in all languages, taken literally: the headings without their colon, or the
		 * |-separated words of a word list label.
		 */
		private static String anyOf(String l10nKey, boolean heading) {
			StringBuilder group = new StringBuilder();
			Iterator<String> it = Labels.getStringAllLocales(l10nKey).iterator();
			while (it.hasNext()) {
				String[] words = heading ? new String[] { it.next().replaceAll("[ \\t]*[:\\uFF1A][ \\t]*$", "") } : it.next().split("\\|");
				for (int i = 0; i < words.length; i++) {
					String word = words[i].trim();
					if (word.length() > 0) {
						group.append(group.length() > 0 ? "|" : "").append(Pattern.quote(word));
					}
				}
			}
			return "(?:" + group.toString() + ")";
		}
	}

	private final String query;
	private final String note;
	private String title;
	private String description;

	/**
	 * This answer with another query text, such as the one with its facet placeholders replaced.
	 */
	QueryTextAnswer withQuery(String text) {
		QueryTextAnswer result = new QueryTextAnswer(text, note);
		result.title = title;
		result.description = description;
		return result;
	}

	private QueryTextAnswer(String query, String note) {
		this.query = query == null ? "" : query;
		this.note = note;
	}

	public String getQuery() {
		return query;
	}

	public String getNote() {
		return note;
	}

	/**
	 * The short name the model gave the query, if any.
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * The sentence the model wrote on what the query finds, if any.
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * The first title of a text, such as a query text with the # Title: comment on top: the text after the colon, or the indented lines
	 * below a heading without one. Null if there is none.
	 */
	public static String findTitle(String text) {
		return findLine(Headings.TITLE_LINE, text);
	}

	/**
	 * The first description of a text, like {@link #findTitle(String)}. Null if there is none.
	 */
	public static String findDescription(String text) {
		return findLine(Headings.DESCRIPTION_LINE, text);
	}

	private static String findLine(Pattern pattern, String text) {
		if (text == null) {
			return null;
		}
		Matcher matcher = pattern.matcher(text);
		while (matcher.find()) {
			if (!CommonUtil.isEmptyString(matcher.group(2))) {
				return matcher.group(2);
			}
			String section = indentedLines(text, matcher.end(), matcher.group(1));
			if (!CommonUtil.isEmptyString(section)) {
				return section;
			}
		}
		return null;
	}

	/**
	 * The lines right after a heading that are indented below it, joined by blanks. Below a comment heading they are comment lines
	 * with the same prefix and the indent after it (#   text); the first other line ends them, such as the next heading or the query.
	 */
	private static String indentedLines(String text, int headingEnd, String prefix) {
		String[] lines = text.substring(headingEnd).split("\r\n|\n|\r", -1);
		StringBuilder result = new StringBuilder();
		// the first element is the rest of the heading line, which is empty
		for (int i = 1; i < lines.length; i++) {
			String line = lines[i];
			if (prefix != null) {
				String comment = line.trim();
				if (!comment.startsWith(prefix)) {
					break;
				}
				line = comment.substring(prefix.length());
			}
			int indent = 0;
			while (indent < line.length() && (line.charAt(indent) == ' ' || line.charAt(indent) == '\t')) {
				indent++;
			}
			// a comment line has one blank after the prefix anyway (# Note:), so it takes the full indent to belong to the heading
			if (indent < SECTION_INDENT.length() || indent == line.length()) {
				break;
			}
			if (result.length() > 0) {
				result.append(' ');
			}
			result.append(line.trim());
		}
		return result.toString();
	}

	/**
	 * Splits an answer of the model.
	 *
	 * @param criterion tells whether a line starts with a criterion of the search, i.e. a property name and one of its operators
	 */
	public static QueryTextAnswer parse(String answer, Predicate<String> criterion) {
		// the title and description lines go anywhere in the answer, also after a code fence, and must not end up in the query or the note
		String visible = afterThinking(answer);
		String title = findTitle(visible);
		String description = findDescription(visible);
		String text = stripFence(answer);
		if (CommonUtil.isEmptyString(text)) {
			QueryTextAnswer empty = new QueryTextAnswer("", null);
			empty.title = title;
			empty.description = description;
			return empty;
		}
		text = Headings.DESCRIPTION_LINE.matcher(Headings.TITLE_LINE.matcher(text).replaceAll("")).replaceAll("").trim();
		QueryTextAnswer result = parseQueryAndNote(text, criterion);
		result.title = title;
		result.description = description;
		return result;
	}

	private static QueryTextAnswer parseQueryAndNote(String text, Predicate<String> criterion) {
		if (CommonUtil.isEmptyString(text)) {
			return new QueryTextAnswer("", null);
		}
		Matcher noteStart = Headings.NOTE_START.matcher(text);
		if (!noteStart.find()) {
			return new QueryTextAnswer(text.trim(), null);
		}
		String query = text.substring(0, noteStart.start()).trim();
		String rest = text.substring(noteStart.end()).trim();
		if (query.length() == 0) {
			// the note came first: the query starts at the first later line that looks like one, with or without a blank line before it;
			// the lines before continue the note, so a note-only answer, also one of several paragraphs, stays note-only
			int lineStart = rest.indexOf('\n') + 1;
			while (lineStart > 0 && lineStart < rest.length()) {
				int lineEnd = rest.indexOf('\n', lineStart);
				String line = (lineEnd < 0 ? rest.substring(lineStart) : rest.substring(lineStart, lineEnd)).trim();
				if (looksLikeQuery(line, criterion)) {
					query = rest.substring(lineStart).trim();
					rest = rest.substring(0, lineStart);
					break;
				}
				lineStart = lineEnd + 1;
			}
		}
		String note = rest.replaceAll("\\s+", " ").trim();
		// a note that says there is nothing to note, such as Note: None., is no note
		return new QueryTextAnswer(query, CommonUtil.isEmptyString(note) || Headings.EMPTY_NOTE.matcher(note).matches() ? null : note);
	}

	private static boolean startsWithNoteMarker(String text) {
		return Headings.NOTE_START.matcher(text).lookingAt();
	}

	// prose and lists of a note also hold comparisons, parentheses and tie symbols, such as - HbA1c >= 8 could not be resolved,
	// so only a line starting with a criterion or with what a query starts with otherwise counts
	private static boolean looksLikeQuery(String text, Predicate<String> criterion) {
		if (CommonUtil.isEmptyString(text)) {
			return false;
		}
		return QUERY_START.matcher(text).matches() || criterion.test(text.replaceFirst("^[(\\s]+", ""));
	}

	// reasoning models may put their thinking before the answer
	private static String afterThinking(String text) {
		if (text == null) {
			return "";
		}
		String trimmed = text.trim();
		int think = trimmed.lastIndexOf("</think>");
		if (think >= 0) {
			trimmed = trimmed.substring(think + "</think>".length()).trim();
		}
		return trimmed;
	}

	private static String stripFence(String text) {
		String trimmed = afterThinking(text);
		// take the last fenced block, models tend to wrap the query in prose
		int end = trimmed.lastIndexOf("```");
		int start = end > 0 ? trimmed.lastIndexOf("```", end - 1) : -1;
		if (start >= 0) {
			String block = trimmed.substring(start + 3, end);
			int newline = block.indexOf('\n');
			if (newline >= 0) {
				block = block.substring(newline + 1);
			}
			// the title and description lines are taken from the whole answer, so a Note after them still counts
			String after = Headings.DESCRIPTION_LINE.matcher(Headings.TITLE_LINE.matcher(trimmed.substring(end + 3)).replaceAll("")).replaceAll("").trim();
			trimmed = block.trim();
			// keep a trailing Note / Hinweis that the model put after the fence, but no other prose, which would end up in the query
			if (!CommonUtil.isEmptyString(after) && startsWithNoteMarker(after)) {
				trimmed = trimmed + "\n" + after;
			}
		}
		return trimmed;
	}
}
