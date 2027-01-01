package org.phoenixctms.ctsms.web.model;

import org.primefaces.model.TreeNode;

/**
 * A node whose ancestors are expanded and collapsed with it. Of the raw type, as the nodes of a tree have different kinds of data.
 */
public class DefaultTreeNode extends org.primefaces.model.DefaultTreeNode {

	public static final String DEFAULT_TYPE = "default";

	public DefaultTreeNode(Object data) {
		super(data);
	}

	public DefaultTreeNode(Object data, TreeNode parent) {
		super(data, parent);
	}

	public DefaultTreeNode(String type, Object data, TreeNode parent) {
		super(type, data, parent);
	}

	@SuppressWarnings("unchecked")
	public void addChild(TreeNode node) {
		getChildren().add(node);
	}

	@Override
	public void setExpanded(boolean expanded) {
		super.setExpanded(expanded);
		if (getParent() != null) {
			getParent().setExpanded(expanded);
		}
	}
}
