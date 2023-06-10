package com.xor.holdall.endpoint.customer;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.ledger.CustomerLedger;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.postal.PostalAddressRepository;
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
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class AdminCustomerEndpoint extends AbstractEntityFilterableCrudEndpoint<Customer, CustomerFilters> {

    private final PostalAddressRepository postalAddressRepository;
    private CustomerService service;

    public AdminCustomerEndpoint(CustomerService service,
                                 PostalAddressRepository postalAddressRepository) {
        this.service = service;
        this.postalAddressRepository = postalAddressRepository;
    }

    @Override
    protected FilterableCrudService<Customer, CustomerFilters> getService() {
        return service;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public boolean updateCustomerData(@Nonnull Customer customer) {
        Customer toUpdate = service.findById(customer.getId()).orElse(null);
        Objects.requireNonNull(toUpdate);

        toUpdate.setFirstName(customer.getFirstName());
        toUpdate.setLastName(customer.getLastName());
        toUpdate.setEmail(customer.getEmail());
        if (Objects.nonNull(toUpdate.getUserAccount())) {
            toUpdate.getUserAccount().setUsername(toUpdate.getEmail());
        }
        toUpdate.setMobileNo(customer.getMobileNo());
        toUpdate.setGender(customer.getGender());
        toUpdate.setBirthDate(customer.getBirthDate());

        Customer saved = service.save(toUpdate);
        return saved != null;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public boolean updateCustomerBillingAddress(@Nonnull PostalAddress billingAddress, @Nonnull Long customerId) {
        Customer toUpdate = service.findById(customerId).orElse(null);
        Objects.requireNonNull(toUpdate);
        if (toUpdate.getParentBusiness() == null) {
            toUpdate.getBillingAddress().setCustomerName(billingAddress.getCustomerName());
            toUpdate.getBillingAddress().setAddressPhoneNo(billingAddress.getAddressPhoneNo());
            toUpdate.getBillingAddress().setAddressLine1(billingAddress.getAddressLine1());
            toUpdate.getBillingAddress().setAddressLine2(billingAddress.getAddressLine2());
            toUpdate.getBillingAddress().setWard(billingAddress.getWard());
        }

        Customer saved = service.save(toUpdate);
        return saved != null;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public boolean addNewShippingAddress(@Nonnull PostalAddress address, Long customerId) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return false;
        }

        Customer toAdd = service.findById(customerId).orElse(null);
        Objects.requireNonNull(toAdd);
        if (CollectionUtils.isEmpty(toAdd.getShippingAddresses())) {
            toAdd.setShippingAddresses(new HashSet<>());
        }

        PostalAddress shippingAddress = new PostalAddress(address);
        if (StringUtils.isBlank(shippingAddress.getCustomerName())) {
            shippingAddress.setCustomerName(toAdd.getName());
        }

        if (StringUtils.isBlank(shippingAddress.getAddressPhoneNo())) {
            shippingAddress.setAddressPhoneNo(toAdd.getMobileNo());
        }

        toAdd.getShippingAddresses().add(shippingAddress);
        Customer save = service.save(toAdd);

        return save != null;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public boolean updateShippingAddress(@Nonnull PostalAddress shippingAddress, Long customerId) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return false;
        }

        Customer toEdit = service.findById(customerId).orElse(null);
        Objects.requireNonNull(toEdit);
        if (StringUtils.isBlank(shippingAddress.getCustomerName())) {
            shippingAddress.setCustomerName(toEdit.getName());
        }

        if (StringUtils.isBlank(shippingAddress.getAddressPhoneNo())) {
            shippingAddress.setAddressPhoneNo(toEdit.getMobileNo());
        }

        PostalAddress save = postalAddressRepository.save(shippingAddress);
        return save != null;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public boolean deleteShippingAddress(@Nonnull PostalAddress shippingAddress, @Nonnull Long customerId) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return false;
        }

        Customer toDelete = service.findById(customerId).orElse(null);
        Objects.requireNonNull(toDelete);
        toDelete.getShippingAddresses().remove(shippingAddress);
        service.save(toDelete);

        postalAddressRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        postalAddressRepository.delete(shippingAddress);
        return true;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER})
    public CustomerLedger getCustomerLedger(@Nonnull Long customerId, LocalDate starDate, LocalDate endDate) {
        if (Objects.isNull(customerId)) {
            return null;
        }

        return service.getCustomerLedger(customerId, starDate, endDate);
    }

    @Nonnull
    @AnonymousAllowed
    public boolean isContactNoUnique(String contactNo, Long id) {
        var user = service.findByMobileNo(contactNo);
        return user == null || user.getId().equals(id);
    }

    @Nonnull
    @AnonymousAllowed
    public boolean isUserNameUnique(String username, Long id) {
        var user = service.findByUsername(username);
        return user == null || user.getId().equals(id);
    }

}
