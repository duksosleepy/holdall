package com.xor.holdall.endpoint.user;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.model.user.service.AppUserService;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.data.repository.postal.PostalAddressRepository;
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
    private final PostalAddressRepository postalAddressRepository;
    private final transient PasswordEncoder passwordEncoder;

    @Autowired
    public CustomerEndpoint(CustomerService service, PostalAddressRepository shippingAddressRepo,
                            AppUserService appUserService, PasswordEncoder passwordEncoder) {
        this.service = service;
        this.postalAddressRepository = shippingAddressRepo;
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

        Customer toUpdate = service.findById(Objects.requireNonNull(SecurityUtils.getCurrentAppUser()).getId()).orElse(null);
        Objects.requireNonNull(toUpdate);

        toUpdate.setFirstName(customer.getFirstName());
        toUpdate.setLastName(customer.getLastName());
        toUpdate.setEmail(customer.getEmail());
        toUpdate.setMobileNo(customer.getMobileNo());
        toUpdate.setGender(customer.getGender());
        toUpdate.setBirthDate(customer.getBirthDate());

        if (Objects.nonNull(toUpdate.getUserAccount())) {
            toUpdate.getUserAccount().setFirstName(customer.getFirstName());
            toUpdate.getUserAccount().setLastName(customer.getLastName());
            toUpdate.getUserAccount().setUsername(customer.getEmail());
            toUpdate.getUserAccount().setMobileNo(customer.getMobileNo());
        }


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
            toUpdate.getBillingAddress().setCustomerName(billingAddress.getCustomerName());
            toUpdate.getBillingAddress().setAddressPhoneNo(billingAddress.getAddressPhoneNo());
            toUpdate.getBillingAddress().setAddressLine1(billingAddress.getAddressLine1());
            toUpdate.getBillingAddress().setAddressLine2(billingAddress.getAddressLine2());
            toUpdate.getBillingAddress().setWard(billingAddress.getWard());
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
        if (Objects.nonNull(toUpdate) && Objects.nonNull(toUpdate.getUserAccount())) {
            if (passwordEncoder.matches(oldPassword, toUpdate.getUserAccount().getPassword())) {
                toUpdate.getUserAccount().setPassword(newPassword);
                AppUser updated = appUserService.updatePassword(toUpdate.getUserAccount());
                if (updated != null) {
                    return OperationResult.ok("Password updated");
                }
            } else {
                return OperationResult.error("Invalid old password");
            }
        } else if (Objects.nonNull(toUpdate) && Objects.isNull(toUpdate.getUserAccount())) {
            return OperationResult.error("Unable to perform this action Customer dosen't have user account");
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

        if (Objects.nonNull(toAdd) && Objects.nonNull(toAdd.getUserAccount())) {
            if (passwordEncoder.matches(password, toAdd.getUserAccount().getPassword())) {
                return OperationResult.ok("Matches");
            }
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

        toAdd.getShippingAddresses().add(address);
        Customer save = service.save(toAdd);
        Long newlyAddedId = -1l;
        if (Objects.nonNull(save)) {
            Set<PostalAddress> updatedAddresses = save.getShippingAddresses();
            for (PostalAddress customerShippingAddress : updatedAddresses) {
                if (customerShippingAddress.compareTo(address) == 0) {
                    newlyAddedId = customerShippingAddress.getId();
                }

            }
        }

        return save != null ? newlyAddedId : -1l;
    }

    @Nonnull
    @PermitAll
    public boolean updateShippingAddress(@Nonnull PostalAddress shippingAddress) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return false;
        }

        Customer toEdit = service.findById(SecurityUtils.getCurrentAppUser().getId()).orElse(null);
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
    @PermitAll
    public boolean deleteShippingAddress(@Nonnull PostalAddress shippingAddress, @Nonnull Long toEditId) {
        if (!SecurityUtils.isUserLoggedIn()) {
            return false;
        }

        Customer toDelete = service.findById(SecurityUtils.getCurrentAppUser().getId()).orElse(null);
        Objects.requireNonNull(toDelete);
        toDelete.getShippingAddresses().remove(shippingAddress);
        service.save(toDelete);

        postalAddressRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        postalAddressRepository.delete(shippingAddress);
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
