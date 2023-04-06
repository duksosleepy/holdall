package com.xor.holdall.navigation;

import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import com.xor.vaadinstarter.ui.components.navigation.menu.AppMenuProvider;
import com.xor.vaadinstarter.ui.components.navigation.menu.NavigationMenu;

import java.util.LinkedList;
import java.util.List;

@UIScope
@SpringComponent
public class AppMenuProviderImpl implements AppMenuProvider {

	private static final long serialVersionUID = 7487886822750927136L;

	@Override
	public NavigationMenu[] getMenus() {
		List<NavigationMenu> menus = new LinkedList<>();
		for (AppNavigationMenus menu : AppNavigationMenus.values()) {
			menus.add(menu.getMenu());
		}
		return menus.toArray(new NavigationMenu[menus.size()]);
	}
}
