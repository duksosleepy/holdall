package com.xor.holdall.ui.views.settings;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;

import javax.annotation.security.RolesAllowed;

@Tag("dispatch-carrier-view")
@Route(value = "payment-method-management", layout = MainLayout.class)
@PageTitle("Payment Methods")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class PaymentMethodCrudView extends AbstractEntityCrud<PaymentMethod> {
    private final PaymentMethodRepository _repo;

    public PaymentMethodCrudView(PaymentMethodRepository repository, AppMediaService mediaService) {
        super(PaymentMethod.class, new Grid<>(), buildCrudEditor(mediaService), FilterableCrudService.createService(repository));
        _repo = repository;
    }

    public static CrudEntityEditor<PaymentMethod> buildCrudEditor(AppMediaService mediaService) {
        TextField paymentMethod = new TextField("Payment Method");
        paymentMethod.setPlaceholder("Enter payment method name");

        TextField paymentMethodVN = new TextField("Payment Method VN");
        paymentMethodVN.setPlaceholder("Enter payment method name VN");

        IntegerField uiOrder = new IntegerField("UI Order");
        uiOrder.setPlaceholder("Enter UI Order");

        Checkbox bankTransfer = new Checkbox("Is Bank Transfer");
        bankTransfer.addClassNames("mt-m");

        TextArea bankTransferDetails = new TextArea("Bank Transfer Details");
        bankTransferDetails.setPlaceholder("Bank Transfer Details");
        bankTransferDetails.setVisible(false);

        bankTransfer.addValueChangeListener(evt -> {
            bankTransferDetails.setVisible(Boolean.TRUE.equals(evt.getValue()));
        });

        AppMediaSingleSelectorField gatewayIcon = new AppMediaSingleSelectorField(mediaService);
        var gatewayIconLabel = UIUtils.createH3Label("Icon");
        gatewayIconLabel.addClassNames("mt-m", "mb-m");


        FormLayout form = new FormLayout(paymentMethod, paymentMethodVN, uiOrder, bankTransfer, bankTransferDetails, new Div(gatewayIconLabel, gatewayIcon));
        BeanValidationBinder<PaymentMethod> binder = new BeanValidationBinder<>(PaymentMethod.class);

        binder.bind(paymentMethod, "paymentMethod");
        binder.bind(paymentMethodVN, "paymentMethodVN");
        binder.forField(uiOrder).bind("uiOrder");
        binder.forField(bankTransfer).bind("bankTransfer");
        binder.forField(bankTransferDetails).bind("bankTransferDetails");
        binder.forField(gatewayIcon).bind("gatewayIcon");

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
        grid.addColumn(PaymentMethod::getPaymentMethod).setHeader(EComAppUtils.getTranslatedText("paymentMethod.method"));
        grid.addColumn(PaymentMethod::getUiOrder).setHeader(EComAppUtils.getTranslatedText("paymentMethod.uiOrder"));
        grid.addColumn(createForShowCheckoutRenderer()).setHeader(EComAppUtils.getTranslatedText("paymentMethod.showOnCheckout"));
    }

    private ComponentRenderer<Checkbox, PaymentMethod> createForShowCheckoutRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       paymentMethod) -> {


            check.setValue(paymentMethod.isShowOnCheckout());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    paymentMethod.setShowOnCheckout(value);
                    _repo.save(paymentMethod);
                    getGrid().getDataProvider().refreshAll();
                }
            });
        });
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

    @Override
    public String getEntityName() {
        return EComAppUtils.getTranslatedText("paymentMethod.newPayment");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("paymentMethod.editPaymentMethod");
    }
}
