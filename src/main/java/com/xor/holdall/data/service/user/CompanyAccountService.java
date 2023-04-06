package com.xor.holdall.data.service.user;

import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.groundwork.domain.repositories.AppUserRoleRepository;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.user.customer.CustomerShippingAddress;
import com.xor.holdall.data.model.user.customer.company.CompanyAccount;
import com.xor.holdall.data.repository.customer.companyaccount.CompanyAccountRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
public class CompanyAccountService extends AbstractEntityFilterableCrudService<CompanyAccount, String> {

    private final transient CompanyAccountRepository _repo;
    private final transient PasswordEncoder passwordEncoder;
    private final AppUserRoleRepository roleRepository;

    @Autowired
    public CompanyAccountService(CompanyAccountRepository repo, PasswordEncoder passwordEncoder,
            AppUserRoleRepository roleRepository) {
        super(repo);
        this._repo = repo;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        addBeforeSaveNewCallback(this::beforeCreateNew);
        addBeforeSaveCallback(this::beforeSave);
    }

    public CompanyAccount updatePassword(CompanyAccount user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return save(user);
    }

    public CompanyAccount changeActivationStatus(CompanyAccount user, boolean activation) {
        user.setAccountNonExpired(activation);
        return save(user);
    }

    private void beforeSave(CompanyAccount user) {
        if (CollectionUtils.isEmpty(user.getRole())) {
            Set<AppUserRole<?>> userRoles = roleRepository.findAllByUserId(user.getId());
            user.setRole(userRoles);
        }
    }

    private void beforeCreateNew(CompanyAccount data) {
        data.setPassword(passwordEncoder.encode(data.getPassword()));
        data.setAccountNonExpired(true);
        data.setCredentialsNonExpired(true);

        if (data.getParentBusiness() != null && data.getParentBusiness().getDateOfIncorporation() == null) {
            data.getParentBusiness().setDateOfIncorporation(LocalDate.now());
        }

        if (data.getCreationDate() == null) {
            data.setCreationDate(LocalDateTime.now());
        }

        data.setBillingAddress(data.getParentBusiness().getBillingAddress());
        if (CollectionUtils.isEmpty(data.getShippingAddresses())) {
            Set<CustomerShippingAddress> shippingAddresses = new HashSet<>();
            shippingAddresses.add(new CustomerShippingAddress(data.getParentBusiness().getBillingAddress()));
            data.setShippingAddresses(shippingAddresses);
        }

        Set<AppUserRole<?>> roles = new HashSet<>();
        // roles.add(new RegionalManagerRole());
        data.setRole(roles);
    }

    public CompanyAccount findByGstNo(String gstNo) {
        return _repo.findByParentBusinessGstNo(gstNo);
    }
}
