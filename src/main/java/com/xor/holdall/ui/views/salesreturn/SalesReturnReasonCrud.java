package com.xor.holdall.ui.views.salesreturn;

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
import com.xor.holdall.data.model.salesreturn.SalesReturnReason;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.salesreturn.SalesReturnReasonRepository;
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

@Tag("sales-return-reason-crud-view")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Route(value = AppConstants.PAGE_SALES_RETURN_REASON_MASTER, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_SALES_RETURN_REASON_MASTER)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN})
public class SalesReturnReasonCrud extends AbstractEntityCrud<SalesReturnReason> {

    private final SalesReturnReasonRepository _repo;

    public SalesReturnReasonCrud(SalesReturnReasonRepository repo) {
        super(SalesReturnReason.class, new Grid<>(), buildCrudEditor(), FilterableCrudService.createService(repo));
        this._repo = repo;
    }

    public static CrudEntityEditor<SalesReturnReason> buildCrudEditor() {
        TextField reason = new TextField(EComAppUtils.getTranslatedText("salesReturnReason.reason"));
        reason.setPlaceholder("Enter reason to create");
        reason.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        Checkbox damagedInventoryReason = new Checkbox();
        damagedInventoryReason.setLabel("Move inventory to damaged stock if this reason is selected for return?");
        damagedInventoryReason.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        FormLayout form = new FormLayout(reason, damagedInventoryReason);
        BeanValidationBinder<SalesReturnReason> binder = new BeanValidationBinder<>(SalesReturnReason.class);

        binder.bind(reason, "reason");
        binder.forField(damagedInventoryReason).bind("damagedInventoryReason");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<SalesReturnReason>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    @Override
    protected void setupGrid(Grid<SalesReturnReason> grid) {
        grid.addColumn(SalesReturnReason::getReason).setHeader(EComAppUtils.getTranslatedText("salesReturnReason.reason"));
        grid.addColumn(new ComponentRenderer<>(salesReturnReason -> {
            FlexBoxLayout buttonsContainer = new FlexBoxLayout();
            buttonsContainer.setFlexDirection(FlexLayout.FlexDirection.ROW);
            Checkbox check = new Checkbox();
            check.setValue(salesReturnReason.isDamagedInventoryReason());
            check.setEnabled(SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                    SystemUserDefaultRoles.STR_ROLE_EDITOR));
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    salesReturnReason.setDamagedInventoryReason(value);
                    _repo.save(salesReturnReason);
                    grid.getDataProvider().refreshAll();
                }
            });
            buttonsContainer.add(check);
            return buttonsContainer;
        })).setResizable(false).setHeader(EComAppUtils.getTranslatedText("salesRefundReason.moveStockDamaged"));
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
        return EComAppUtils.getTranslatedText("salesReturnReason.newSaleReturnReason");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("salesReturnReason.editSaleReturnReason");
    }
}