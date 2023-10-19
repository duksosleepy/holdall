package com.xor.holdall.ui.views.carrier;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.carrier.DispatchCarrier;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.carrier.DispatchCarrierRepository;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.utils.SecurityUtils;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Tag("dispatch-carrier-view")
@Route(value = AppConstants.PAGE_DISPATCH_CARRIER, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_DISPATCH_CARRIER)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class DispatchCarrierCrud extends AbstractEntityCrud<DispatchCarrier> {

    public DispatchCarrierCrud(DispatchCarrierRepository repo) {
        super(DispatchCarrier.class, new Grid<>(), DispatchCarrierCrud.buildCrudEditor(),
                FilterableCrudService.createService(repo));
    }

    public static CrudEntityEditor<DispatchCarrier> buildCrudEditor() {
        TextField carrierName = new TextField("Name");
        carrierName.setPlaceholder("Enter Carrier Name");
        carrierName.getElement().setAttribute("colspan", "2");

        Checkbox hasTracking = new Checkbox();
        hasTracking.setLabel("Has tracking?");

        TextField trackingPageURL = new TextField("Tracking Page URL");
        trackingPageURL.setPlaceholder("Tracking Page URL");
        trackingPageURL.getElement().setAttribute("colspan", "2");

        hasTracking.addValueChangeListener(evt -> {
           trackingPageURL.setVisible(Objects.nonNull(evt) && evt.getValue());
        });

        NumberField defaultShippingAmount = new NumberField("Flat shipping charges");
        defaultShippingAmount.setPlaceholder("Flat shipping charges");
        defaultShippingAmount.getElement().setAttribute("colspan", "2");

        Checkbox showOnCheckout = new Checkbox();
        showOnCheckout.setLabel("Show on checkout?");

        Checkbox showOnPOSInvoice = new Checkbox();
        showOnPOSInvoice.setLabel("Show on POS Invoice?");

        FormLayout form = new FormLayout(carrierName, hasTracking, trackingPageURL, defaultShippingAmount, showOnCheckout, showOnPOSInvoice);
        BeanValidationBinder<DispatchCarrier> binder = new BeanValidationBinder<>(DispatchCarrier.class);

        binder.bind(carrierName, "name");
        binder.bind(hasTracking, "hasTracking");
        binder.bind(trackingPageURL, "trackingPageURL");
        binder.bind(defaultShippingAmount, "defaultShippingAmount");
        binder.bind(showOnCheckout, "showOnCheckout");
        binder.bind(showOnPOSInvoice, "showOnPOSInvoice");
        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<DispatchCarrier>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_PRODUCT_MASTERS;
    }

    @Override
    protected void setupGrid(Grid<DispatchCarrier> grid) {
        grid.addColumn(DispatchCarrier::getName).setHeader("Name");
        grid.addColumn(DispatchCarrier::getTrackingPageURL).setHeader("Tracking URL");
    }

    @Override
    public boolean haveEditAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public boolean haveDeleteAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public String getEntityName() {
        return EComAppUtils.getTranslatedText("dispatchCarrier.dispatchCarrierNew");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("dispatchCarrier.dispatchCarrierEdit");
    }
}
