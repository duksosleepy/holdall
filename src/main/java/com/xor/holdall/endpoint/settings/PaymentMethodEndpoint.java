package com.xor.holdall.endpoint.settings;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import java.util.List;

@Endpoint
@AnonymousAllowed
public class PaymentMethodEndpoint {

    private final PaymentMethodRepository paymentMethodRepository;

    public PaymentMethodEndpoint(PaymentMethodRepository paymentMethodRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
    }

    @Nonnull
    public List<@Nonnull PaymentMethod> getAllPaymentMethods() {
        return CommonUtils.iterableToList(paymentMethodRepository.findAll());
    }

    @Nonnull
    public List<@Nonnull PaymentMethod> getAllCheckoutPaymentMethods() {
        return paymentMethodRepository.findByShowOnCheckoutOrderByUiOrder(true);
    }
}
