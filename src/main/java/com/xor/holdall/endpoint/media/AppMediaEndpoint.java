package com.xor.holdall.endpoint.media;

import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.media.AppMediaRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;

import javax.annotation.security.RolesAllowed;

@Endpoint
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
public class AppMediaEndpoint extends AbstractEntityFilterableCrudEndpoint<AppMedia, String> {
    private final FilterableCrudService<AppMedia, String> service;

    public AppMediaEndpoint(AppMediaRepository repo) {
        this.service = FilterableCrudService.createService(repo);

    }

    @Override
    protected FilterableCrudService<AppMedia, String> getService() {
        return this.service;
    }
}
