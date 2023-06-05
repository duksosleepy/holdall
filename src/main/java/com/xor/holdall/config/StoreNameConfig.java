package com.xor.holdall.config;

import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.config.security.AppAuthenticationSuccessHandler;
import org.springframework.context.annotation.Configuration;

import java.util.Objects;

@Configuration
public class StoreNameConfig {

    public StoreNameConfig(AppAuthenticationSuccessHandler authenticationSuccessHandler, WarehouseRepository warehouseRepository) {
        authenticationSuccessHandler.addLoginSuccessListener(login -> {
            var warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
            if (Objects.nonNull(warehouse)) {

            }
        });
    }
}
