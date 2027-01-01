package org.phoenixctms.spike.shim;

import org.primefaces.model.menu.DefaultMenuItem;

public class MenuItem extends DefaultMenuItem {

	public MenuItem() {
		super();
	}

	@Override
	public void setUrl(String url) {
		// "#" only was the way to get a link without an address
		if (!"#".equals(url)) {
			super.setUrl(url);
		}
	}
}
