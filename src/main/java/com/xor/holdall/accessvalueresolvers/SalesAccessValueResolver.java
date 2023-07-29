package com.xor.holdall.accessvalueresolvers;

import com.xor.groundwork.annotations.gwsearch.GWAccessValuesResolver;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.ApplicationContextProvider;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

@Component
public class SalesAccessValueResolver implements GWAccessValuesResolver {
    @Override
    public Collection<?> accessValuesForType(Class<?> entityType, String accessValidationProperty) {
        if (SalesInvoice.class.isAssignableFrom(entityType)) {
            if (accessValidationProperty.equals("warehouse") &&
                    GWSecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER)) {
                var warehouseRepo = ApplicationContextProvider.getApplicationContext().getBean(WarehouseRepository.class);
                var currentWarehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepo);
                if (Objects.nonNull(currentWarehouse)) {
                    return Collections.singletonList(currentWarehouse);
                }
            } else if (accessValidationProperty.equals("createdBy") &&
                    GWSecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE)) {
                AppUser currentAppUser = GWSecurityUtils.getCurrentAppUser();
                if (Objects.nonNull(currentAppUser)) {
                    return Collections.singletonList(currentAppUser);
                }
            }
        } else if (SalesOrder.class.isAssignableFrom(entityType)) {
            if (accessValidationProperty.equals("warehouse")) {
                var warehouseRepo = ApplicationContextProvider.getApplicationContext().getBean(WarehouseRepository.class);
                return EComAppUtils.getCurrentUserWarehouses(warehouseRepo);
            }
        }
        
        return null;
    }
}
