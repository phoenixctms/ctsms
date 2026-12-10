package org.phoenixctms.ctsms.web.util;

import java.awt.geom.Point2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.SwingConstants;

import org.phoenixctms.ctsms.enumeration.Color;

import com.mxgraph.layout.hierarchical.mxHierarchicalLayout;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.util.mxPoint;
import com.mxgraph.view.mxGraph;

/**
 * Draws the states an entity can have and the transitions between them as SVG: a circle per state in the color of the state,
 * initial states with a double and final states with a bold border. JGraphX arranges the states from left to right.
 */
public class StateDiagram {

	public static class State {

		private final Long id;
		private final String name;
		private final Color color;

		public State(Long id, String name, Color color) {
			this.id = id;
			this.name = name;
			this.color = color;
		}

		@Override
		public String toString() {
			return id + "," + color + "," + name;
		}
	}

	private static final double SCALE = 0.8; // of the image
	private static final double RADIUS = 40.0;
	private static final double INITIAL_STATE_RADIUS = RADIUS + 5.0;
	private static final double LOOP_HEIGHT = 30.0;
	private static final double MARGIN = 8.0;
	private static final double LAYER_SPACING = 55.0;
	private static final double STATE_SPACING = 38.0;
	private static final double EDGE_SPACING = 12.0;
	private static final double MAX_FONT_SIZE = 13.0;
	private static final double MIN_FONT_SIZE = 7.0;
	private static final double LINE_HEIGHT = 1.15; // of the font size
	private static final Set<String> DARK_COLORS = new HashSet<String>(Arrays.asList("black", "blue", "brown", "darkblue", "darkgreen", "darkmagenta", "darkolivegreen",
			"darkred", "darkslateblue", "darkslategray", "darkslategrey", "firebrick", "forestgreen", "green", "indigo", "maroon", "mediumblue", "midnightblue", "navy",
			"purple", "saddlebrown"));
	private static final String SVG_HEADER = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%8$s\" height=\"%9$s\" viewBox=\"%3$s %4$s %1$s %2$s\">\n"
			+ "<defs><marker id=\"arrow\" viewBox=\"0 0 10 10\" refX=\"10\" refY=\"5\" markerWidth=\"9\" markerHeight=\"9\" orient=\"auto-start-reverse\" markerUnits=\"userSpaceOnUse\">"
			+ "<path d=\"M0 1L10 5L0 9z\" fill=\"#333333\"/></marker></defs>\n"
			+ "<rect x=\"%3$s\" y=\"%4$s\" width=\"%1$s\" height=\"%2$s\" fill=\"white\"/>\n" // for dark themes
			+ "<g fill=\"none\" stroke=\"#333333\" stroke-width=\"1.2\">\n%5$s</g>\n"
			+ "<g stroke=\"#000000\">\n%6$s</g>\n"
			+ "<g font-family=\"Helvetica,Arial,sans-serif\" text-anchor=\"middle\">\n%7$s</g>\n</svg>\n";

	private static String escape(String text) {
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	private static String format(double value) {
		return String.format(Locale.ROOT, "%.1f", value);
	}

	private static String format(Point2D point) {
		return format(point.getX()) + " " + format(point.getY());
	}

	private static boolean isCjk(char c) {
		return c > 0x2e80;
	}

	/**
	 * The approximate width of a text for a font size of 1, there is no need for fonts on the server.
	 */
	private static double getTextWidth(String text) {
		double result = 0.0;
		for (char c : text.toCharArray()) {
			if (isCjk(c)) {
				result += 1.0;
			} else if (c >= 'A' && c <= 'Z' && c != 'I' && c != 'J') {
				result += 0.68;
			} else if ("il.,()/ jtfr-I".indexOf(c) >= 0) {
				result += 0.33;
			} else {
				result += 0.55;
			}
		}
		return result;
	}

	/**
	 * Lines can break after spaces, hyphens and slashes, and between CJK characters.
	 */
	private static List<String> wrap(String text, double maxWidth) {
		ArrayList<String> parts = new ArrayList<String>();
		StringBuilder part = new StringBuilder();
		for (char c : text.toCharArray()) {
			if (isCjk(c) && part.length() > 0 && c != '\uff09' && part.charAt(part.length() - 1) != '\uff08') { // fullwidth parentheses
				parts.add(part.toString());
				part.setLength(0);
			}
			part.append(c);
			if (c == ' ' || c == '-' || c == '/') {
				parts.add(part.toString());
				part.setLength(0);
			}
		}
		parts.add(part.toString());
		ArrayList<String> result = new ArrayList<String>();
		String line = "";
		for (String next : parts) {
			if (line.isEmpty() || getTextWidth((line + next).trim()) <= maxWidth) {
				line += next;
			} else {
				result.add(line.trim());
				line = next;
			}
		}
		result.add(line.trim());
		return result;
	}

	private static boolean fits(List<String> lines, double fontSize) {
		double radius = RADIUS - 3.0;
		for (int i = 0; i < lines.size(); i++) {
			double y = Math.abs((i - (lines.size() - 1) / 2.0) * fontSize * LINE_HEIGHT) + fontSize * 0.4;
			if (y >= radius || getTextWidth(lines.get(i)) * fontSize / 2.0 > Math.sqrt(radius * radius - y * y)) {
				return false;
			}
		}
		return true;
	}

	private static Point2D moveTowards(Point2D from, Point2D to, double distance) {
		double factor = distance / from.distance(to);
		return new Point2D.Double(from.getX() + (to.getX() - from.getX()) * factor, from.getY() + (to.getY() - from.getY()) * factor);
	}

	private static Point2D getCenter(Point2D a, Point2D b) {
		return new Point2D.Double((a.getX() + b.getX()) / 2.0, (a.getY() + b.getY()) / 2.0);
	}

	private final LinkedHashMap<Long, State> states = new LinkedHashMap<Long, State>();
	private final HashSet<Long> initialStates = new HashSet<Long>();
	private final HashMap<Long, Collection<Long>> transitions = new HashMap<Long, Collection<Long>>();

	/**
	 * Transitions to the state itself are included.
	 */
	public interface Transitions {

		public Collection<State> get(Long id) throws Exception;
	}

	public StateDiagram(Collection<State> initial, Transitions transitions) throws Exception {
		ArrayDeque<Long> queue = new ArrayDeque<Long>();
		for (State state : initial) {
			initialStates.add(state.id);
			states.put(state.id, state);
			queue.add(state.id);
		}
		while (!queue.isEmpty()) {
			Long id = queue.remove();
			ArrayList<Long> targets = new ArrayList<Long>();
			for (State state : transitions.get(id)) {
				targets.add(state.id);
				if (states.putIfAbsent(state.id, state) == null) {
					queue.add(state.id);
				}
			}
			this.transitions.put(id, targets);
		}
	}

	public boolean isEmpty() {
		return states.isEmpty();
	}

	/**
	 * Diagrams with the same key look the same.
	 */
	public String getKey() {
		StringBuilder result = new StringBuilder();
		for (State state : states.values()) {
			result.append(state).append(initialStates.contains(state.id)).append(transitions.get(state.id)).append('\n');
		}
		return result.toString();
	}

	private double getRadius(Long id) {
		return initialStates.contains(id) ? INITIAL_STATE_RADIUS : RADIUS;
	}

	private boolean isTransition(Long from, Long to) {
		return transitions.get(from).contains(to);
	}

	private boolean isFinal(Long id) {
		for (Long target : transitions.get(id)) {
			if (!target.equals(id)) {
				return false;
			}
		}
		return true;
	}

	public String toSvg() {
		mxGraph graph = new mxGraph();
		Object parent = graph.getDefaultParent();
		LinkedHashMap<Long, mxCell> vertices = new LinkedHashMap<Long, mxCell>();
		ArrayList<mxCell> edges = new ArrayList<mxCell>();
		ArrayList<Object> roots = new ArrayList<Object>();
		graph.getModel().beginUpdate();
		try {
			for (Long id : states.keySet()) {
				double size = 2.0 * getRadius(id);
				mxCell vertex = (mxCell) graph.insertVertex(parent, null, id, 0.0, 0.0, size, size);
				vertices.put(id, vertex);
				if (initialStates.contains(id)) {
					roots.add(vertex);
				}
			}
			ArrayList<Long> ids = new ArrayList<Long>(states.keySet());
			for (int i = 0; i < ids.size(); i++) {
				for (Long to : transitions.get(ids.get(i))) {
					// transitions in both directions are one edge with two arrows
					if (!to.equals(ids.get(i)) && (ids.indexOf(to) > i || !isTransition(to, ids.get(i)))) {
						edges.add((mxCell) graph.insertEdge(parent, null, null, vertices.get(ids.get(i)), vertices.get(to)));
					}
				}
			}
			mxHierarchicalLayout layout = new mxHierarchicalLayout(graph, SwingConstants.WEST);
			layout.setInterRankCellSpacing(LAYER_SPACING);
			layout.setIntraCellSpacing(STATE_SPACING);
			layout.setParallelEdgeSpacing(EDGE_SPACING);
			layout.setFineTuning(true);
			layout.setDisableEdgeStyle(true);
			layout.execute(parent, roots);
		} finally {
			graph.getModel().endUpdate();
		}
		double left = Double.POSITIVE_INFINITY;
		double top = Double.POSITIVE_INFINITY;
		double right = Double.NEGATIVE_INFINITY;
		double bottom = Double.NEGATIVE_INFINITY;
		HashMap<Long, Point2D> centers = new HashMap<Long, Point2D>();
		StringBuilder arrows = new StringBuilder();
		StringBuilder circles = new StringBuilder();
		StringBuilder labels = new StringBuilder();
		for (Map.Entry<Long, mxCell> vertex : vertices.entrySet()) {
			mxGeometry geometry = vertex.getValue().getGeometry();
			centers.put(vertex.getKey(), new Point2D.Double(geometry.getCenterX(), geometry.getCenterY()));
			left = Math.min(left, geometry.getX());
			top = Math.min(top, geometry.getY() - LOOP_HEIGHT);
			right = Math.max(right, geometry.getX() + geometry.getWidth());
			bottom = Math.max(bottom, geometry.getY() + geometry.getHeight());
		}
		for (mxCell edge : edges) {
			Long from = (Long) ((mxCell) edge.getSource()).getValue();
			Long to = (Long) ((mxCell) edge.getTarget()).getValue();
			ArrayList<Point2D> points = new ArrayList<Point2D>();
			List<mxPoint> bends = edge.getGeometry().getPoints();
			if (bends != null) {
				for (mxPoint bend : bends) {
					points.add(new Point2D.Double(bend.getX(), bend.getY()));
					left = Math.min(left, bend.getX());
					top = Math.min(top, bend.getY());
					right = Math.max(right, bend.getX());
					bottom = Math.max(bottom, bend.getY());
				}
			}
			appendArrow(arrows, centers, from, to, points);
		}
		for (State state : states.values()) {
			Point2D center = centers.get(state.id);
			if (isTransition(state.id, state.id)) {
				appendLoop(arrows, center, getRadius(state.id));
			}
			if (initialStates.contains(state.id)) {
				appendCircle(circles, center, INITIAL_STATE_RADIUS, "white", false);
			}
			String color = state.color != null ? state.color.name().toLowerCase(Locale.ROOT) : "white";
			appendCircle(circles, center, RADIUS, color, isFinal(state.id));
			appendLabel(labels, center, state.name, DARK_COLORS.contains(color) ? "white" : "black");
		}
		double width = right - left + 2.0 * MARGIN;
		double height = bottom - top + 2.0 * MARGIN;
		return String.format(Locale.ROOT, SVG_HEADER, format(width), format(height), format(left - MARGIN), format(top - MARGIN), arrows, circles, labels,
				format(width * SCALE), format(height * SCALE));
	}

	/**
	 * A line, or a curve if there are bends.
	 */
	private void appendArrow(StringBuilder svg, Map<Long, Point2D> centers, Long from, Long to, List<Point2D> bends) {
		Point2D first = bends.isEmpty() ? centers.get(to) : bends.get(0);
		Point2D last = bends.isEmpty() ? centers.get(from) : bends.get(bends.size() - 1);
		Point2D end = moveTowards(centers.get(to), last, getRadius(to));
		svg.append("<path d=\"M").append(format(moveTowards(centers.get(from), first, getRadius(from))));
		if (bends.isEmpty()) {
			svg.append("L").append(format(end));
		}
		for (int i = 0; i < bends.size(); i++) {
			svg.append("Q").append(format(bends.get(i))).append(" ").append(format(i == bends.size() - 1 ? end : getCenter(bends.get(i), bends.get(i + 1))));
		}
		svg.append("\" marker-end=\"url(#arrow)\"");
		if (isTransition(to, from)) {
			svg.append(" marker-start=\"url(#arrow)\"");
		}
		svg.append("/>\n");
	}

	private static void appendLoop(StringBuilder svg, Point2D center, double radius) {
		double x = radius * 0.5; // 60 degrees
		double y = center.getY() - radius * 0.866;
		svg.append("<path d=\"M").append(format(new Point2D.Double(center.getX() - x, y)));
		svg.append("C").append(format(new Point2D.Double(center.getX() - x - 4.0, y - LOOP_HEIGHT)));
		svg.append(" ").append(format(new Point2D.Double(center.getX() + x + 4.0, y - LOOP_HEIGHT)));
		svg.append(" ").append(format(new Point2D.Double(center.getX() + x, y))).append("\" marker-end=\"url(#arrow)\"/>\n");
	}

	private static void appendCircle(StringBuilder svg, Point2D center, double radius, String color, boolean bold) {
		svg.append("<circle cx=\"").append(format(center.getX())).append("\" cy=\"").append(format(center.getY())).append("\" r=\"").append(format(radius));
		svg.append("\" fill=\"").append(color).append("\"").append(bold ? " stroke-width=\"3\"" : "").append("/>\n");
	}

	private static void appendLabel(StringBuilder svg, Point2D center, String name, String color) {
		double fontSize = MAX_FONT_SIZE;
		List<String> lines = Collections.emptyList();
		if (name != null) {
			lines = wrap(name, 2.0 * RADIUS * 0.86 / fontSize);
			while (fontSize > MIN_FONT_SIZE && !fits(lines, fontSize)) {
				fontSize -= 0.5;
				lines = wrap(name, 2.0 * RADIUS * 0.86 / fontSize);
			}
		}
		for (int i = 0; i < lines.size(); i++) {
			svg.append("<text x=\"").append(format(center.getX())).append("\" y=\"");
			svg.append(format(center.getY() + (i - (lines.size() - 1) / 2.0) * fontSize * LINE_HEIGHT + fontSize * 0.35));
			svg.append("\" font-size=\"").append(format(fontSize)).append("\" fill=\"").append(color).append("\">").append(escape(lines.get(i))).append("</text>\n");
		}
	}
}
