package com.xor.holdall.data.service.user;

import com.vaadin.flow.component.UI;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class VMAppUserService extends AbstractEntityFilterableCrudService<AppUser, String> {
    private final transient AppUserDataRepository _repo;
    private transient PasswordEncoder passwordEncoder;

    @Autowired
    protected VMAppUserService(AppUserDataRepository repo, PasswordEncoder passwordEncoder) {
        super(repo);
        this._repo = repo;
        this.passwordEncoder = passwordEncoder;
        addBeforeSaveNewCallback(this::beforeCreateNew);
        addAfterSaveCallback(this::afterSave);
    }

    public AppUser updatePassword(AppUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return save(user);
    }

    public AppUser changeActivationStatus(AppUser user, boolean activation) {
        user.setAccountNonExpired(activation);
        return save(user);
    }

    private void beforeCreateNew(AppUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setOrganization(GWSecurityUtils.getCurrentSelectedOrganization());
    }

    private void afterSave(AppUser user) {
        UI.getCurrent().getPage().reload();
    }

    @Override
    public Page<AppUser> findAnyMatching(Optional<String> filter, Pageable pageable) {
        if (Objects.isNull(filter)) {
            filter = Optional.empty();
        }

        if (filter.isPresent() && !isEmptyFilter(filter)) {
            return _repo.findByUsernameNameAndRoles(filter.get(),
                    SystemUserDefaultRoles.backendRolesAsString(),
                    GWSecurityUtils.getCurrentSelectedOrganization(),
                    ApprovalStatus.getActiveCompatibleStatus(),
                    pageable);
        }

        return _repo.findRoleIn(SystemUserDefaultRoles.backendRolesAsString(),
                GWSecurityUtils.getCurrentSelectedOrganization(), ApprovalStatus.getActiveCompatibleStatus(), pageable);
    }

    public long countAnyMatching(Optional<String> filter) {
        if (Objects.isNull(filter)) {
            filter = Optional.empty();
        }
        if (filter.isPresent() && !isEmptyFilter(filter)) {
            return _repo.countByUsernameNameAndRoles(filter.get(),
                    SystemUserDefaultRoles.backendRolesAsString(), GWSecurityUtils.getCurrentSelectedOrganization(),
                    ApprovalStatus.getActiveCompatibleStatus());
        }

        return _repo.countByRoleRoleIn(SystemUserDefaultRoles.backendRolesAsString(),
                GWSecurityUtils.getCurrentSelectedOrganization(), ApprovalStatus.getActiveCompatibleStatus());
    }

}
