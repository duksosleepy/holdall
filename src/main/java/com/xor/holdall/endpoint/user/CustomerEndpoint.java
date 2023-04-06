package com.xor.holdall.endpoint.user;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.model.user.service.AppUserService;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.CustomerShippingAddress;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.data.repository.customer.CustomerShippingAddressRepository;
import com.xor.holdall.data.service.user.customer.CustomerFilters;
import com.xor.holdall.data.service.user.customer.CustomerService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.annotation.security.PermitAll;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Endpoint
public class CustomerEndpoint extends AbstractEntityFilterableCrudEndpoint<Customer, CustomerFilters> {
    private final CustomerService service;
    private final AppUserService appUserService;
    private final CustomerShippingAddressRepository shippingAddressRepo;
    private final transient PasswordEncoder passwordEncoder;

    @Autowired
    public CustomerEndpoint(CustomerService service, CustomerShippingAddressRepository shippingAddressRepo,
                            AppUserService appUserService, PasswordEncoder passwordEncoder) {
        this.service = service;
        this.shippingAddressRepo = shippingAddressRepo;
        this.appUserService = appUserService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    protected CustomerService getService() {
        return service;
    }

    @Nonnull
    @AnonymousAllowed
    public OperationResult<@Nonnull Customer> registerAsCustomer(@Nonnull Customer customer) {
        return OperationResult.ok(this.service.save(customer));
    }

    @Nonnull
    @AnonymousAllowed
    public OperationResult<Boolean> updateCustomerData(@Nonnull Customer customer) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return OperationResult.error("Not logged in");
        }

        Customer toUpdate = service.findById(SecurityUtils.getCurrentAppUser().getId()).orElse(null);
        Objects.requireNonNull(toUpdate);

        toUpdate.setFirstName(customer.getFirstName());
        toUpdate.setLastName(customer.getLastName());
        toUpdate.setUsername(customer.getUsername());
        toUpdate.setMobileNo(customer.getMobileNo());
        toUpdate.setGender(customer.getGender());
        toUpdate.setBirthDate(customer.getBirthDate());

        Customer saved = service.save(toUpdate);
        if (saved != null) {
            return OperationResult.ok(saved != null);
        }

        return OperationResult.error("Unknown error occured");
    }

    @Nonnull
    @AnonymousAllowed
    public OperationResult<Boolean> updateCustomerBillingAddress(@Nonnull PostalAddress billingAddress) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return OperationResult.error("Not logged in");
        }

        Customer toUpdate = service.findById(SecurityUtils.getCurrentAppUser().getId()).orElse(null);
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
        if (saved != null) {
            return OperationResult.ok(saved != null);
        }

        return OperationResult.error("Unknown error occured");
    }

    @NonNull
    @PermitAll
    public OperationResult<@Nonnull String> updatePassword(@Nonnull String oldPassword, @Nonnull String newPassword) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return OperationResult.error("Not logged in");
        }

        Customer toUpdate = service.findById(SecurityUtils.getCurrentAppUser().getId()).orElse(null);
        if (passwordEncoder.matches(oldPassword, toUpdate.getPassword())) {
            toUpdate.setPassword(newPassword);
            AppUser updated = appUserService.updatePassword(toUpdate);
            if (updated != null) {
                return OperationResult.ok("Password updated");
            }
        } else {
            return OperationResult.error("Invalid old password");
        }

        return OperationResult.error("Failed to update the password, please try again after some time");
    }

    @NonNull
    @PermitAll
    public OperationResult<@Nonnull String> verifyPassword(@Nonnull String password) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return OperationResult.error("Not logged in");
        }

        Customer toAdd = service.findById(SecurityUtils.getCurrentAppUser().getId()).orElse(null);
        if (passwordEncoder.matches(password, toAdd.getPassword())) {
            return OperationResult.ok("Matches");
        }

        return OperationResult.error("Invalid old password");
    }


    @Nonnull
    @PermitAll
    public Long addNewShippingAddress(@Nonnull PostalAddress address) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return -1l;
        }

        Customer toAdd = service.findById(SecurityUtils.getCurrentAppUser().getId()).orElse(null);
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
        Long newlyAddedId = -1l;
        if (Objects.nonNull(save)) {
            Set<CustomerShippingAddress> updatedAddresses = save.getShippingAddresses();
            for (CustomerShippingAddress customerShippingAddress : updatedAddresses) {
                if (customerShippingAddress.getAddress().compareTo(address) == 0) {
                    newlyAddedId = customerShippingAddress.getId();
                }

            }
        }

        return save != null ? newlyAddedId : -1l;
    }

    @Nonnull
    @PermitAll
    public boolean updateShippingAddress(@Nonnull CustomerShippingAddress shippingAddress) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return false;
        }

        Customer toEdit = service.findById(SecurityUtils.getCurrentAppUser().getId()).orElse(null);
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
    @PermitAll
    public boolean deleteShippingAddress(@Nonnull CustomerShippingAddress shippingAddress, @Nonnull Long toEditId) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return false;
        }

        Customer toDelete = service.findById(SecurityUtils.getCurrentAppUser().getId()).orElse(null);
        Objects.requireNonNull(toDelete);
        toDelete.getShippingAddresses().remove(shippingAddress);
        service.save(toDelete);

        shippingAddressRepo.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        shippingAddressRepo.delete(shippingAddress);
        return true;
    }

    @Nonnull
    @AnonymousAllowed
    public boolean isGstOrPanUnique(String gstNo, Long id) {
        if (StringUtils.isBlank(gstNo)) {
            return true;
        }
        var user = service.findByGstNo(gstNo);
        return user == null || user.getId().equals(id);
    }

    @Nonnull
    @AnonymousAllowed
    public OperationResult<@Nonnull Business> findBusinessByGSTNo(@Nonnull String gstNo) {
        Business business = this.service.findByGstNo(gstNo);
        if (business == null) {
            business = this.service.createBusiness(gstNo);
        }

        return business != null ? OperationResult.ok(business) : OperationResult.error("GST not found");
    }

    @Nonnull
    @AnonymousAllowed
    public OperationResult<String> affiliateBusiness(@Nonnull Long customerId, @Nonnull String gstNo) {
        Customer foundCustomer = service.findById(customerId).orElse(null);
        Business business = this.service.findByGstNo(gstNo);

        if (foundCustomer != null && business != null) {
            foundCustomer.setParentBusiness(business);
            Customer data = service.save(foundCustomer);
            return OperationResult.ok("OK");
        }

        return OperationResult.error("Failed to update customer record");
    }

    @Nonnull
    @AnonymousAllowed
    public OperationResult<String> removeAffiliatedBusiness(@Nonnull Long customerId) {
        Customer foundCustomer = service.findById(customerId).orElse(null);

        if (foundCustomer != null) {
            foundCustomer.setParentBusiness(null);
            Customer data = service.save(foundCustomer);
            return OperationResult.ok("OK");
        }

        return OperationResult.error("Failed to update customer record");
    }

    public OperationResult<String> affiliateBusinessImport(Long customerId, String gstNo) {
        Customer foundCustomer = service.findById(customerId).orElse(null);
        Business business = this.service.findByGstNo(gstNo);

        if (foundCustomer != null && business != null) {
            foundCustomer.setParentBusiness(business);
            Customer data = service.save(foundCustomer);
            if (data != null) {
                return OperationResult.ok("OK");
            }
        }

        return OperationResult.error("Failed to update customer record");
    }

}
