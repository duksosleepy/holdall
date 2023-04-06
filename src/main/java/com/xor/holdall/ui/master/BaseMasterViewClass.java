package com.xor.holdall.ui.master;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.router.BeforeLeaveEvent;
import com.vaadin.flow.router.BeforeLeaveObserver;
import com.vaadin.flow.shared.Registration;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.components.ViewFrame;
import com.xor.vaadinstarter.ui.components.navigation.bar.AppBar;

public abstract class BaseMasterViewClass extends ViewFrame implements BeforeLeaveObserver {

	private static final long serialVersionUID = 7855888839446846064L;
	private Registration tabSelectionListnerRegistration;

	@Override
	protected void onAttach(AttachEvent attachEvent) {
		AppBar appBar = MainLayout.get().getAppBar();
		addTabs(appBar);

		tabSelectionListnerRegistration = appBar.addTabSelectionListener(event -> {
			filter();
		});
		filter();
	}

	@Override
	protected void onDetach(DetachEvent detachEvent) {
		MainLayout mainLayout = MainLayout.get();
		if (mainLayout != null) {
			AppBar appBar = mainLayout.getAppBar();
			appBar.removeAllTabs();
		}
	}

	private void filter() {
		Tab selectedTab = MainLayout.get().getAppBar().getSelectedTab();
		if (selectedTab != null) {
			tabChanged(selectedTab);
		}
	}

	@Override
	public void beforeLeave(BeforeLeaveEvent event) {
		if (tabSelectionListnerRegistration != null) {
			try {
				tabSelectionListnerRegistration.remove();
			} catch (Exception e) {
				// Ignore all exceptions
			}
		}
	}

	protected abstract void addTabs(AppBar appBar);

	protected abstract void tabChanged(Tab selectedTab);
}
