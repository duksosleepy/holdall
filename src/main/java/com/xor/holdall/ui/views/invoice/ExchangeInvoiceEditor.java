package com.xor.holdall.ui.views.invoice;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.*;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Tag("sales-invoice-exchange-editor")
@Route(value = "exchange-invoice", layout = MainLayout.class)
@PageTitle("Exchange Invoice")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
@JsModule("./views/admin/invoice/exchange/sales-invoice-exchange-editor.ts")
public class ExchangeInvoiceEditor extends LitTemplate implements HasUrlParameter<Long> {
    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Long invoiceId) {
        if (Objects.nonNull(invoiceId)) {
            getElement().setAttribute("invoiceId", invoiceId.toString());
        }
    }
}
