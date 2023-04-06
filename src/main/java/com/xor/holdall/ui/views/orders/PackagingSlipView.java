package com.xor.holdall.ui.views.orders;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.PermitAll;

@Tag("new-simple-product-view")
@Route(value = AppConstants.PAGE_PACKAGING_SLIP_VIEW, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_PACKAGING_SLIP_VIEW)
@PermitAll
public class PackagingSlipView extends Div implements HasUrlParameter<Long> {

    private final SalesOrderService service;
    private SalesOrder order;

    @Autowired
    public PackagingSlipView(SalesOrderService service) {
        this.service = service;
        setupLayout();
    }

    private void setupLayout() {

    }

    @Override
    public void setParameter(BeforeEvent event, Long parameter) {
        if (parameter != null) {
            order = service.findById(parameter).orElse(null);

            if (order == null) {
                event.forwardTo(SalesOrdersView.class);
            }
        }
    }
}
