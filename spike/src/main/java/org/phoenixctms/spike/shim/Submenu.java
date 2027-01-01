package org.phoenixctms.spike.shim;

import java.util.List;

import org.primefaces.model.menu.DefaultSubMenu;
import org.primefaces.model.menu.MenuElement;

public class Submenu extends DefaultSubMenu {

	public List<MenuElement> getChildren() {
		return getElements();
	}
}
