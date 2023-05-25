package com.xor.holdall.data.model.inventory;

import com.xor.groundwork.annotations.gwsearch.GWAccessValuesResolver;
import com.xor.groundwork.springboot.ApplicationContextProvider;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequest;
import com.xor.holdall.data.model.inventory.inventoryrequestshipment.InventoryRequestShipment;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

@Component
public class InventoryTypeAccessValueResolver implements GWAccessValuesResolver {

    @Override
    public Collection<?> getAccessValuesForType(Class<?> entityType, String accessValidationProperty) {
        if (StringUtils.isBlank(accessValidationProperty)) {
            return null;
        }

        if (InventoryRequest.class.isAssignableFrom(entityType) || InventoryRequestShipment.class.isAssignableFrom(entityType)) {
            if (accessValidationProperty.equals("fromWarehouse") || accessValidationProperty.equals("toWarehouse")) {
                var warehouseRepo = ApplicationContextProvider.getApplicationContext().getBean(WarehouseRepository.class);
                var currentWarehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepo);
                if (Objects.nonNull(currentWarehouse)) {
                    return Collections.singletonList(currentWarehouse);
                }
            }
        }

        return null;
    }
}
