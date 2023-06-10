package com.xor.holdall.ui.views.settings;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.utils.SecurityUtils;

import javax.annotation.security.RolesAllowed;

@Tag("dispatch-carrier-view")
@Route(value = "payment-method-management", layout = MainLayout.class)
@PageTitle("Payment Methods")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class PaymentMethodCrudView extends AbstractEntityCrud<PaymentMethod> {
    public PaymentMethodCrudView(PaymentMethodRepository repository) {
        super(PaymentMethod.class, new Grid<>(), buildCrudEditor(), FilterableCrudService.createService(repository));
    }

    public static CrudEntityEditor<PaymentMethod> buildCrudEditor() {
        TextField paymentMethod = new TextField("Payment Method");
        paymentMethod.setPlaceholder("Enter payment method name");

        IntegerField uiOrder = new IntegerField("UI Order");
        uiOrder.setPlaceholder("Enter UI Order");

        FormLayout form = new FormLayout(paymentMethod, uiOrder);
        BeanValidationBinder<PaymentMethod> binder = new BeanValidationBinder<>(PaymentMethod.class);

        binder.bind(paymentMethod, "paymentMethod");
        binder.forField(uiOrder).bind("uiOrder");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<PaymentMethod>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }


    @Override
    protected void setupGrid(Grid<PaymentMethod> grid) {
        grid.addColumn(PaymentMethod::getPaymentMethod).setHeader("Payment Method");
        grid.addColumn(PaymentMethod::getUiOrder).setHeader("UI Order");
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
