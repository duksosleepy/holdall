package com.xor.holdall.ui.views.testimonial;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.carrier.DispatchCarrier;
import com.xor.holdall.data.model.testimonial.ClientTestimonial;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.carrier.DispatchCarrierRepository;
import com.xor.holdall.data.repository.testimonial.ClientTestimonialRepository;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.utils.SecurityUtils;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Tag("client-testimonial-view")
@Route(value = "client-testimonial", layout = MainLayout.class)
@PageTitle("Testimonials")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class ClientTestimonialCrud extends AbstractEntityCrud<ClientTestimonial> {

    public ClientTestimonialCrud(ClientTestimonialRepository repo) {
        super(ClientTestimonial.class, new Grid<>(), ClientTestimonialCrud.buildCrudEditor(),
                FilterableCrudService.createService(repo));
    }

    public static CrudEntityEditor<ClientTestimonial> buildCrudEditor() {
        TextArea testimonialText = new TextArea(EComAppUtils.getTranslatedText("testimonial.testimonial"));
        testimonialText.setPlaceholder("Enter Testimonial");

        TextArea testimonialTextVN = new TextArea(EComAppUtils.getTranslatedText("testimonial.testimonialVN"));
        testimonialTextVN.setPlaceholder("Enter Testimonial VN");

        TextField clientName = new TextField("Client Name");
        clientName.setPlaceholder("Client Name");

        FormLayout form = new FormLayout(testimonialText, testimonialTextVN, clientName);
        BeanValidationBinder<ClientTestimonial> binder = new BeanValidationBinder<>(ClientTestimonial.class);

        binder.bind(testimonialText, "testimonialText");
        binder.bind(testimonialTextVN, "testimonialTextVN");
        binder.bind(clientName, "clientName");
        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<ClientTestimonial>(binder, form) {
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
    protected void setupGrid(Grid<ClientTestimonial> grid) {
        grid.addColumn(ClientTestimonial::getTestimonialText).setHeader(EComAppUtils.getTranslatedText("testimonial.testimonial"));
        grid.addColumn(ClientTestimonial::getClientName).setHeader("Client Name");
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
