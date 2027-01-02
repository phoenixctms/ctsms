package org.phoenixctms.ctsms.web.model;

import org.primefaces.model.TreeNode;

public class IDVOTreeNode extends DefaultTreeNode {

	public static <T> IDVOTreeNode findNode(TreeNode root, T search) {
		if (search == null) {
			return null;
		}
		if (root instanceof IDVOTreeNode && new IDVO(root.getData()).equals(new IDVO(search))) {
			return (IDVOTreeNode) root;
		}
		for (Object child : root.getChildren()) {
			IDVOTreeNode found = findNode((TreeNode) child, search);
			if (found != null) {
				return found;
			}
		}
		return null;
	}

	public IDVOTreeNode() {
		super(null);
	}

	public IDVOTreeNode(Object vo, TreeNode parent) {
		super(vo, parent);
	}

	public IDVOTreeNode(String type, Object vo, TreeNode parent) {
		super(type, vo, parent);
	}
}
