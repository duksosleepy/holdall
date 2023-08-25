package com.xor.holdall.data.repository.settings;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.settings.PaymentMethod;

import java.util.List;

public interface PaymentMethodRepository extends GWPagingSortingAndSearchRepo<PaymentMethod, Long> {
    public PaymentMethod findByIsCash(boolean isCash);

    public PaymentMethod findByIsCashOnDelivery(boolean isCOD);

    public List<PaymentMethod> findByShowOnCheckoutOrderByUiOrder(boolean showOnCheckout);

    public PaymentMethod findByPaymentMethod(String paymentMethod);
}
