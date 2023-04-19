package com.xor.holdall.data.service.user;

import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.user.warehouse.WarehouseUser;
import com.xor.holdall.data.repository.warehouse.WarehouseUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class WarehouseBaseUserService extends AbstractEntityFilterableCrudService<WarehouseUser, String> {
    private final transient WarehouseUserRepository _repo;
    private transient PasswordEncoder passwordEncoder;

    @Autowired
    protected WarehouseBaseUserService(WarehouseUserRepository repo, PasswordEncoder passwordEncoder) {
        super(repo);
        this._repo = repo;
        this.passwordEncoder = passwordEncoder;
        addBeforeSaveNewCallback(this::beforeCreateNew);
    }

    public WarehouseUser updatePassword(WarehouseUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return save(user);
    }

    public WarehouseUser changeActivationStatus(WarehouseUser user, boolean activation) {
        user.setAccountNonExpired(activation);
        return save(user);
    }

    private void beforeCreateNew(WarehouseUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setOrganization(GWSecurityUtils.getCurrentSelectedOrganization());
    }
}