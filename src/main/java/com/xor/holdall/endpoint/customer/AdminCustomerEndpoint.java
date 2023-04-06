package com.xor.holdall.endpoint.customer;

import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.CustomerShippingAddress;
import com.xor.holdall.data.model.user.customer.ledger.CustomerLedger;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.customer.CustomerShippingAddressRepository;
import com.xor.holdall.data.service.user.customer.CustomerFilters;
import com.xor.holdall.data.service.user.customer.CustomerService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;

@Endpoint
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR })
public class AdminCustomerEndpoint extends AbstractEntityFilterableCrudEndpoint<Customer, CustomerFilters> {

    private CustomerService service;
    private final CustomerShippingAddressRepository shippingAddressRepo;

    public AdminCustomerEndpoint(CustomerService service,
            CustomerShippingAddressRepository shippingAddressRepo) {
        this.service = service;
        this.shippingAddressRepo = shippingAddressRepo;
    }

    @Override
    protected FilterableCrudService<Customer, CustomerFilters> getService() {
        return service;
    }

    @Nonnull
    @RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
    public boolean updateCustomerData(@Nonnull Customer customer) {
        Customer toUpdate = service.findById(customer.getId()).orElse(null);
        Objects.requireNonNull(toUpdate);

        toUpdate.setFirstName(customer.getFirstName());
        toUpdate.setLastName(customer.getLastName());
        toUpdate.setUsername(customer.getUsername());
        toUpdate.setMobileNo(customer.getMobileNo());
        toUpdate.setGender(customer.getGender());
        toUpdate.setBirthDate(customer.getBirthDate());

        Customer saved = service.save(toUpdate);
        return saved != null;
    }

    @Nonnull
    @RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
    public boolean updateCustomerBillingAddress(@Nonnull PostalAddress billingAddress, @Nonnull Long customerId) {
        Customer toUpdate = service.findById(customerId).orElse(null);
        Objects.requireNonNull(toUpdate);
        if (toUpdate.getParentBusiness() == null) {
            toUpdate.getBillingAddress().setAddressAttention(billingAddress.getAddressAttention());
            toUpdate.getBillingAddress().setAddressPhoneNo(billingAddress.getAddressPhoneNo());
            toUpdate.getBillingAddress().setAddressLine1(billingAddress.getAddressLine1());
            toUpdate.getBillingAddress().setAddressLine2(billingAddress.getAddressLine2());
            toUpdate.getBillingAddress().setCity(billingAddress.getCity());
            toUpdate.getBillingAddress().setState(billingAddress.getState());
            toUpdate.getBillingAddress().setPin(billingAddress.getPin());
        }

        Customer saved = service.save(toUpdate);
        return saved != null;
    }

    @Nonnull
    @RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
    public boolean addNewShippingAddress(@Nonnull PostalAddress address, Long customerId) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return false;
        }

        Customer toAdd = service.findById(customerId).orElse(null);
        Objects.requireNonNull(toAdd);
        if (CollectionUtils.isEmpty(toAdd.getShippingAddresses())) {
            toAdd.setShippingAddresses(new HashSet<>());
        }

        CustomerShippingAddress shippingAddress = new CustomerShippingAddress(address);
        if (StringUtils.isBlank(shippingAddress.getAddress().getAddressAttention())) {
            shippingAddress.getAddress().setAddressAttention(toAdd.getName());
        }

        if (StringUtils.isBlank(shippingAddress.getAddress().getAddressPhoneNo())) {
            shippingAddress.getAddress().setAddressAttention(toAdd.getMobileNo());
        }

        toAdd.getShippingAddresses().add(shippingAddress);
        Customer save = service.save(toAdd);

        return save != null;
    }

    @Nonnull
    @RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
    public boolean updateShippingAddress(@Nonnull CustomerShippingAddress shippingAddress, Long customerId) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return false;
        }

        Customer toEdit = service.findById(customerId).orElse(null);
        Objects.requireNonNull(toEdit);
        if (StringUtils.isBlank(shippingAddress.getAddress().getAddressAttention())) {
            shippingAddress.getAddress().setAddressAttention(toEdit.getName());
        }

        if (StringUtils.isBlank(shippingAddress.getAddress().getAddressPhoneNo())) {
            shippingAddress.getAddress().setAddressAttention(toEdit.getMobileNo());
        }
        CustomerShippingAddress save = shippingAddressRepo.save(shippingAddress);
        return save != null;
    }

    @Nonnull
    @RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
    public boolean deleteShippingAddress(@Nonnull CustomerShippingAddress shippingAddress, @Nonnull Long customerId) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return false;
        }

        Customer toDelete = service.findById(customerId).orElse(null);
        Objects.requireNonNull(toDelete);
        toDelete.getShippingAddresses().remove(shippingAddress);
        service.save(toDelete);

        shippingAddressRepo.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        shippingAddressRepo.delete(shippingAddress);
        return true;
    }

    @Nonnull
    @RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
    public boolean isCompanyUser(Customer customer) {
        return Objects.nonNull(customer) && customer.hasRole(SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN);
    }

    @Nonnull
    @RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER })
    public CustomerLedger getCustomerLedger(@Nonnull Long customerId, LocalDate starDate, LocalDate endDate) {
        if (Objects.isNull(customerId)) {
            return null;
        }

        return service.getCustomerLedger(customerId, starDate, endDate);
    }
}
