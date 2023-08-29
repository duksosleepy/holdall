package com.xor.holdall.data.repository.settings;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.settings.FundiinPaymentGateway;
import com.xor.holdall.data.model.settings.VNPayPaymentGateway;

public interface FundiinPaymentMethodRepository extends GWPagingSortingAndSearchRepo<FundiinPaymentGateway, Long> {
}
