package com.xor.holdall.ui.views.salesrefund;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.salesrefund.SalesRefundReason;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.salesrefund.SalesRefundReasonRepository;
import com.xor.holdall.data.repository.salesrefund.SalesRefundRepository;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;

import javax.annotation.security.RolesAllowed;

@Tag("sales-refund-reason-crud-view")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Route(value = "sales-refund-reason-master", layout = MainLayout.class)
@PageTitle("Sales Refund Reason Management")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN})
public class SalesRefundReasonCrud extends AbstractEntityCrud<SalesRefundReason> {

    private final SalesRefundReasonRepository _repo;

    public SalesRefundReasonCrud(SalesRefundReasonRepository repo) {
        super(SalesRefundReason.class, new Grid<>(), buildCrudEditor(), FilterableCrudService.createService(repo));
        this._repo = repo;
    }

    public static CrudEntityEditor<SalesRefundReason> buildCrudEditor() {
        TextField reason = new TextField("Reason");
        reason.setPlaceholder("Enter reason to create");

        Checkbox damagedInventoryReason = new Checkbox();
        damagedInventoryReason.setLabel(EComAppUtils.getTranslatedText("salesRefundReason.moveDamagedStock"));
        damagedInventoryReason.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        Checkbox missingInventoryReason = new Checkbox();
        missingInventoryReason.setLabel("Move inventory to missing stock if this reason is selected for refund?");
        missingInventoryReason.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        FormLayout form = new FormLayout(reason, damagedInventoryReason, missingInventoryReason);
        BeanValidationBinder<SalesRefundReason> binder = new BeanValidationBinder<>(SalesRefundReason.class);

        binder.bind(reason, "reason");
        binder.bind(damagedInventoryReason, "damagedInventoryReason");
        binder.bind(missingInventoryReason, "missingInventoryReason");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<SalesRefundReason>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    @Override
    protected void setupGrid(Grid<SalesRefundReason> grid) {
        grid.addColumn(SalesRefundReason::getReason).setHeader(EComAppUtils.getTranslatedText("salesRefundReason.reason"));
        grid.addColumn(new ComponentRenderer<>(salesRefundReason -> {
            FlexBoxLayout buttonsContainer = new FlexBoxLayout();
            buttonsContainer.setFlexDirection(FlexLayout.FlexDirection.ROW);
            Checkbox check = new Checkbox();
            check.setValue(salesRefundReason.isDamagedInventoryReason());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    salesRefundReason.setDamagedInventoryReason(value);
                    _repo.save(salesRefundReason);
                    grid.getDataProvider().refreshAll();
                }
            });
            buttonsContainer.add(check);
            return buttonsContainer;
        })).setResizable(false).setHeader(EComAppUtils.getTranslatedText("salesRefundReason.moveStockDamaged"));

        grid.addColumn(new ComponentRenderer<>(salesRefundReason -> {
            FlexBoxLayout buttonsContainer = new FlexBoxLayout();
            buttonsContainer.setFlexDirection(FlexLayout.FlexDirection.ROW);
            Checkbox check = new Checkbox();
            check.setValue(salesRefundReason.isMissingInventoryReason());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    salesRefundReason.setMissingInventoryReason(value);
                    _repo.save(salesRefundReason);
                    grid.getDataProvider().refreshAll();
                }
            });
            buttonsContainer.add(check);
            return buttonsContainer;
        })).setResizable(false).setHeader(EComAppUtils.getTranslatedText("salesRefundReason.moveStockMissing"));
    }

    @Override
    public boolean haveEditAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN);
    }

    @Override
    public boolean haveDeleteAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN);
    }

    @Override
    public String getEntityName() {
        return EComAppUtils.getTranslatedText("salesRefundReason.newSaleRefundReason");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("salesRefundReason.editSaleRefundReason");
    }
}