package org.phoenixctms.ctsms.web.model.shared.search.querytext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

/**
 * Says in words what a query requires, excludes or takes as alternatives, from the set tokens of its text. Models write ∩ for a condition
 * the request excludes and still describe it as excluded, so parseQuery shows them the structure they actually wrote.
 * ∩ binds tighter than ∪ and ∖, which bind equally from left to right, as in the criterion parser.
 */
final class QueryStructure {

	private static final int MAX_OPERAND_LENGTH = 100;
	private static final int MAX_LISTED_OPERANDS = 8;
	private static final int MAX_LENGTH = 2000;

	private static final class Node {

		// '∩', '∪' or '∖', or 0 for a criterion or a group placeholder
		private final char tie;
		private final ArrayList<Node> operands = new ArrayList<Node>();
		private final String text;

		private Node(String text) {
			this.tie = 0;
			this.text = text;
		}

		private Node(char tie, Node left, Node right) {
			this.tie = tie;
			this.text = null;
			operands.add(left);
			operands.add(right);
		}
	}

	private final List<String> tokens;
	private final List<String> texts;
	private final Function<String, String> facetText;
	private int position;

	private QueryStructure(List<String> tokens, List<String> texts, Function<String, String> facetText) {
		this.tokens = tokens;
		this.texts = texts;
		this.facetText = facetText;
	}

	/**
	 * The lines of the structure, or an empty text if the tokens do not make one.
	 *
	 * @param tokens the set tokens: parentheses, set operators, group placeholders like "F1 B2" and an empty token for other text
	 * @param texts the text of each token, the criteria for an empty one
	 * @param facetText names a group placeholder token in words
	 */
	static String describe(List<String> tokens, List<String> texts, Function<String, String> facetText) {
		if (tokens == null || texts == null || tokens.isEmpty() || tokens.size() != texts.size()) {
			return "";
		}
		QueryStructure structure = new QueryStructure(tokens, texts, facetText);
		Node root;
		try {
			root = structure.parseSets();
		} catch (IllegalStateException e) {
			return "";
		}
		if (root == null || structure.position < tokens.size()) {
			return "";
		}
		StringBuilder result = new StringBuilder();
		if (root.tie == '∪') {
			result.append("  alternatives (any one is enough): ").append(list(root.operands, " | "));
		} else {
			List<Node> required;
			List<Node> excluded = null;
			Node base = root;
			if (root.tie == '∖') {
				base = root.operands.get(0);
				excluded = root.operands.subList(1, root.operands.size());
			}
			required = base.tie == '∩' ? base.operands : List.of(base);
			result.append("  requires: ").append(list(required, "; "));
			if (excluded != null) {
				result.append("\n  excludes: ").append(list(excluded, "; "));
			}
		}
		return result.length() > MAX_LENGTH ? result.substring(0, MAX_LENGTH) + " ..." : result.toString();
	}

	private String peek() {
		return position < tokens.size() ? tokens.get(position) : null;
	}

	private static boolean isTie(String token) {
		return "∩".equals(token) || "∪".equals(token) || "∖".equals(token);
	}

	// sets combined with ∪ and ∖
	private Node parseSets() {
		Node node = parseIntersection();
		while ("∪".equals(peek()) || "∖".equals(peek())) {
			char tie = tokens.get(position++).charAt(0);
			node = combine(tie, node, parseIntersection());
		}
		return node;
	}

	private Node parseIntersection() {
		Node node = parseOperand();
		while ("∩".equals(peek())) {
			position++;
			node = combine('∩', node, parseOperand());
		}
		return node;
	}

	// a parenthesis, a placeholder or a run of criteria; parts next to each other without a set operator belong to one set
	private Node parseOperand() {
		StringBuilder text = new StringBuilder();
		Node single = null;
		int parts = 0;
		String token = peek();
		while (token != null && !isTie(token) && !")".equals(token)) {
			Node part;
			boolean parenthesis = "(".equals(token);
			if (parenthesis) {
				position++;
				part = parseSets();
				if (!")".equals(peek())) {
					throw new IllegalStateException();
				}
				position++;
			} else {
				part = new Node(token.isEmpty() ? criteriaText(texts.get(position)) : facetText.apply(token));
				position++;
			}
			// consecutive criteria lines form one run
			if (part.tie == 0 && single != null && single.tie == 0 && token.isEmpty() && tokens.get(position - 2).isEmpty()) {
				single = new Node(single.text + " " + part.text);
			} else {
				single = part;
				parts++;
			}
			text.append(text.length() == 0 ? "" : " ").append(parenthesis ? "(" + inline(part) + ")" : part.text);
			token = peek();
		}
		if (single == null) {
			throw new IllegalStateException();
		}
		return parts == 1 ? single : new Node(text.toString());
	}

	private static Node combine(char tie, Node left, Node right) {
		// A ∖ B ∖ C excludes both from A
		if (left.tie == tie) {
			left.operands.add(right);
			return left;
		}
		return new Node(tie, left, right);
	}

	private static String criteriaText(String text) {
		return text == null ? "" : text.replace("∧", " and ").replace("∨", " or ").replaceAll("\\s+", " ").trim();
	}

	private static String inline(Node node) {
		switch (node.tie) {
			case '∪':
				return "one of (" + list(node.operands, " | ") + ")";
			case '∩':
				return "all of (" + list(node.operands, "; ") + ")";
			case '∖':
				List<Node> excluded = node.operands.subList(1, node.operands.size());
				Node single = excluded.get(0);
				return inline(node.operands.get(0)) + " without " + (excluded.size() > 1 ? "any of (" + list(excluded, " | ") + ")"
						: single.tie == '∖' ? "(" + inline(single) + ")" : inline(single));
			default:
				return node.text.length() > MAX_OPERAND_LENGTH ? node.text.substring(0, MAX_OPERAND_LENGTH) + " ..." : node.text;
		}
	}

	private static String list(List<Node> nodes, String separator) {
		StringBuilder result = new StringBuilder();
		Iterator<Node> it = nodes.iterator();
		int count = 0;
		while (it.hasNext() && count < MAX_LISTED_OPERANDS) {
			result.append(count++ == 0 ? "" : separator).append(inline(it.next()));
		}
		if (nodes.size() > count) {
			result.append(separator).append(nodes.size() - count).append(" more");
		}
		return result.toString();
	}
}
