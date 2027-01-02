package org.phoenixctms.ctsms.web.component.menubar;

import java.io.IOException;
import java.util.Map;

import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UINamingContainer;
import jakarta.faces.context.FacesContext;

import org.primefaces.component.menu.AbstractMenu;
import org.primefaces.model.menu.DefaultMenuItem;
import org.primefaces.model.menu.MenuElement;
import org.primefaces.model.menu.MenuItem;

/**
 * The items of our menu models have an id in the page, within the form like the ids of components, e.g. "menubar_form:logoutMenuItem".
 * PrimeFaces only renders the ids of items that are components.
 */
public class MenubarRenderer extends org.primefaces.component.menubar.MenubarRenderer {

	@Override
	protected void encodeMenuItem(FacesContext context, AbstractMenu menu, MenuItem menuItem, String tabindex, Map.Entry<String, String> aria) throws IOException {
		if (menuItem instanceof DefaultMenuItem && menuItem.getId() != null) {
			UIComponent container = menu.getNamingContainer();
			String prefix = container.getContainerClientId(context) + UINamingContainer.getSeparatorChar(context);
			if (!menuItem.getId().startsWith(prefix)) {
				((DefaultMenuItem) menuItem).setId(prefix + menuItem.getId());
			}
		}
		super.encodeMenuItem(context, menu, menuItem, tabindex, aria);
	}

	@Override
	protected boolean shouldRenderId(MenuElement element) {
		return element instanceof DefaultMenuItem ? element.getId() != null : super.shouldRenderId(element);
	}
}
