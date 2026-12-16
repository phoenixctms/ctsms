package org.phoenixctms.ctsms.web.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.model.TreeNode;

public final class TreeNodeMarkers {

	public static void appendMoreNodes(TreeNode node, Function<Object, Long> childrenCount) {
		long shown = 0l;
		boolean marked = false;
		Iterator<TreeNode> it = new ArrayList<TreeNode>(node.getChildren()).iterator();
		while (it.hasNext()) {
			TreeNode child = it.next();
			if (child instanceof IDVOTreeNode) {
				shown++;
				appendMoreNodes(child, childrenCount);
			} else if (WebUtil.MORE_NODE_TYPE.equals(child.getType())) {
				marked = true;
			} else {
				appendMoreNodes(child, childrenCount);
			}
		}
		if (!marked && node instanceof IDVOTreeNode) {
			Object vo = node.getData();
			Long count = childrenCount.apply(vo);
			if (count != null && count > shown) {
				DefaultTreeNode more = new DefaultTreeNode(WebUtil.MORE_NODE_TYPE,
						new TreeNodeMarker(CommonUtil.getVOId(vo), Messages.getMessage(MessageCodes.TREE_MORE_NODES_LABEL, count - shown)), node);
				more.setSelectable(false);
			}
		}
	}

	public static final int EXPAND_DEPTH = 1;

	public static Integer getExpandMaxInstances(Integer maxInstances, long childrenCount) {
		// the services take no limit as the limit of one instance
		return (int) Math.min(Integer.MAX_VALUE, childrenCount + 1l + (maxInstances != null ? maxInstances : 0));
	}

	/**
	 * Each click loads at least the next ancestor, also if the settings show none.
	 */
	public static Integer getExpandParentDepth(Integer maxParentDepth) {
		return maxParentDepth != null ? Math.max(1, maxParentDepth) : null;
	}

	public static DefaultTreeNode createAncestorsNode(TreeNode parent, Long id) {
		DefaultTreeNode ancestors = new DefaultTreeNode(WebUtil.ANCESTORS_NODE_TYPE, new TreeNodeMarker(id, Messages.getString(MessageCodes.TREE_ANCESTORS_LABEL)), parent);
		ancestors.setSelectable(false);
		ancestors.setExpanded(true);
		return ancestors;
	}

	public static IDVOTreeNode findNode(TreeNode root, Long id) {
		if (id != null) {
			if (root instanceof IDVOTreeNode && id.equals(CommonUtil.getVOId(root.getData()))) {
				return (IDVOTreeNode) root;
			}
			Iterator<TreeNode> it = root.getChildren().iterator();
			while (it.hasNext()) {
				IDVOTreeNode node = findNode(it.next(), id);
				if (node != null) {
					return node;
				}
			}
		}
		return null;
	}

	/**
	 * The node whose "more" marker was clicked.
	 */
	public static IDVOTreeNode findMarkedNode(TreeNode root, Long markerId) {
		Iterator<TreeNode> it = root.getChildren().iterator();
		while (markerId != null && it.hasNext()) {
			TreeNode child = it.next();
			if (WebUtil.MORE_NODE_TYPE.equals(child.getType()) && root instanceof IDVOTreeNode
					&& markerId.equals(((TreeNodeMarker) child.getData()).getMarkerId())) {
				return (IDVOTreeNode) root;
			}
			IDVOTreeNode node = findMarkedNode(child, markerId);
			if (node != null) {
				return node;
			}
		}
		return null;
	}

	/**
	 * Adds the node of an entity below the node of its parent, if it is not in the tree.
	 */
	public static <VO> void ensureNode(TreeNode root, VO vo, Function<VO, VO> getParent, BiConsumer<VO, TreeNode> addNode) {
		VO parent = getParent.apply(vo);
		if (parent != null && findNode(root, CommonUtil.getVOId(vo)) == null) {
			ensureNode(root, parent, getParent, addNode);
			TreeNode parentNode = findNode(root, CommonUtil.getVOId(parent));
			// adding a missing parent adds its loaded children, too
			if (parentNode != null && findNode(parentNode, CommonUtil.getVOId(vo)) == null) {
				addNode.accept(vo, parentNode);
			}
		}
	}

	/**
	 * Takes over the child nodes of the replaced node with everything loaded below them, and the selection.
	 */
	public static void keepNodes(IDVOTreeNode replaced, IDVOTreeNode node, long childrenCount) {
		LinkedHashMap<Long, TreeNode> loaded = new LinkedHashMap<Long, TreeNode>();
		Iterator<TreeNode> it = replaced.getChildren().iterator();
		while (it.hasNext()) {
			TreeNode child = it.next();
			if (child instanceof IDVOTreeNode) {
				loaded.put(CommonUtil.getVOId(child.getData()), child);
			}
		}
		List<TreeNode> children = node.getChildren();
		for (int i = 0; i < children.size(); i++) {
			TreeNode child = loaded.remove(CommonUtil.getVOId(children.get(i).getData()));
			if (child != null) {
				child.setParent(node);
				children.set(i, child);
			}
		}
		// children that are not found again were removed meanwhile, unless the instance limit left them out
		it = loaded.values().iterator();
		while (it.hasNext() && children.size() < childrenCount) {
			node.addChild(it.next());
		}
		node.setSelected(replaced.isSelected());
	}

	public static int detach(TreeNode node) {
		TreeNode parent = node.getParent();
		int index = -1;
		if (parent != null) {
			List<TreeNode> siblings = parent.getChildren();
			for (int i = 0; i < siblings.size(); i++) {
				if (siblings.get(i) == node) {
					index = i;
					break;
				}
			}
			if (index >= 0) {
				siblings.remove(index);
			}
		}
		node.setParent(null);
		return index;
	}

	public static void attach(TreeNode node, TreeNode parent, int index) {
		List<TreeNode> siblings = parent.getChildren();
		if (index < 0 || index > siblings.size()) {
			siblings.add(node);
		} else {
			siblings.add(index, node);
		}
		node.setParent(parent);
	}

	private TreeNodeMarkers() {
	}
}
