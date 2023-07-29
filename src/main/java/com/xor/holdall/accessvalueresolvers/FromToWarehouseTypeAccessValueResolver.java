package com.xor.holdall.accessvalueresolvers;

import com.xor.groundwork.annotations.gwsearch.GWAccessValuesResolver;
import com.xor.groundwork.springboot.ApplicationContextProvider;
import com.xor.holdall.data.model.inventory.damagedtransfer.DamagedTransferRequest;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequest;
import com.xor.holdall.data.model.inventory.inventoryrequestshipment.InventoryRequestShipment;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

@Component
public class FromToWarehouseTypeAccessValueResolver implements GWAccessValuesResolver {

    @Override
    public Collection<?> accessValuesForType(Class<?> entityType, String accessValidationProperty) {
        if (InventoryRequest.class.isAssignableFrom(entityType) ||
                InventoryRequestShipment.class.isAssignableFrom(entityType) ||
                DamagedTransferRequest.class.isAssignableFrom(entityType)) {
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
