package org.phoenixctms.ctsms.web.model;

import org.primefaces.model.TreeNode;

public class DefaultTreeNode extends org.primefaces.model.DefaultTreeNode<Object> {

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
