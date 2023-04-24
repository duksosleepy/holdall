package com.xor.holdall.ui.views.homepage;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.homepage.CheckoutPageConditions;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.homepage.CheckoutPageConditionsRepository;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.utils.SecurityUtils;

import javax.annotation.security.RolesAllowed;

@Tag("checkout-page-conditions-crud-view")
@Route(value = AppConstants.PAGE_CHECKOUT_PAGE_CONDITIONS, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_CHECKOUT_PAGE_CONDITIONS)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class CheckoutPageConditionsCrud extends AbstractEntityCrud<CheckoutPageConditions> {
    public CheckoutPageConditionsCrud(CheckoutPageConditionsRepository repository) {
        super(CheckoutPageConditions.class, new Grid<>(), CrudFormBuilder.buildCheckoutPageConditionsCrudEditor(),
                FilterableCrudService.createService(repository));
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_CHECKOUT_PAGE_CONDITIONS;
    }

    @Override
    protected void setupGrid(Grid<CheckoutPageConditions> grid) {
        grid.addColumn(CheckoutPageConditions::getCheckoutCondition).setHeader("Condition").setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(question -> {
            return (ApprovalStatus.getActiveCompatibleStatus().contains(question.getApprovalStatus())) ? "Active"
                    : "Inactive";
        }).setHeader("Status").setFlexGrow(1).setAutoWidth(true);
    }

    @Override
    public boolean haveEditAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public boolean haveDeleteAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }
}
