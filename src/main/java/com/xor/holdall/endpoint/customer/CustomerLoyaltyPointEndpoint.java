package com.xor.holdall.endpoint.customer;

import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.loyaltypoint.LoyaltyPointTransactionType;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.customer.loyaltypoints.LoyaltyPointsTransactionRepository;
import dev.hilla.Endpoint;

import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import java.time.LocalDateTime;
import java.util.Objects;

@Endpoint
@PermitAll
public class CustomerLoyaltyPointEndpoint {

    private final LoyaltyPointsTransactionRepository loyaltyPointsTransactionRepository;

    private final CustomerRepository customerRepository;

    public CustomerLoyaltyPointEndpoint(LoyaltyPointsTransactionRepository loyaltyPointsTransactionRepository,
                                        CustomerRepository customerRepository) {
        this.loyaltyPointsTransactionRepository = loyaltyPointsTransactionRepository;
        this.customerRepository = customerRepository;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_CUSTOMER})
    public double getLoyaltyPoints() {
        AppUser currentAppUser = GWSecurityUtils.getCurrentAppUser();
        if (Objects.isNull(currentAppUser)) {
            return -1;
        }

        Customer customer = customerRepository.findByUserAccountId(currentAppUser.getId());
        if (Objects.isNull(customer)) {
            return -1;
        }

        Double totalCredit = loyaltyPointsTransactionRepository.findSumByTransactionTypeForCustomer(LoyaltyPointTransactionType.CREDIT,
                customer.getId());
        Double totalDebit = loyaltyPointsTransactionRepository.findSumByTransactionTypeForCustomer(LoyaltyPointTransactionType.DEBIT,
                customer.getId());

        return totalCredit - totalDebit;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
            SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public double getLoyaltyPointsForCustomer(long customerId) {
        double totalCredit = loyaltyPointsTransactionRepository.findSumByTransactionTypeForCustomer(LoyaltyPointTransactionType.CREDIT,
                customerId);
        double totalDebit = loyaltyPointsTransactionRepository.findSumByTransactionTypeForCustomer(LoyaltyPointTransactionType.DEBIT,
                customerId);

        return totalCredit - totalDebit;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
            SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public double getLoyaltyPointsConsumedBetweenDate(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        return loyaltyPointsTransactionRepository.findSumByTransactionTypeForDate(LoyaltyPointTransactionType.DEBIT,
                startDateTime, endDateTime);
    }
}
