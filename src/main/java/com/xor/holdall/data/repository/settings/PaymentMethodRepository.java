package com.xor.holdall.data.repository.settings;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.settings.PaymentMethod;

public interface PaymentMethodRepository extends GWPagingSortingAndSearchRepo<PaymentMethod, Long> {
    public PaymentMethod findByIsCash(boolean isCash);
    public PaymentMethod findByIsCashOnDelivery(boolean isCOD);

    public PaymentMethod findByPaymentMethod(String paymentMethod);
}
