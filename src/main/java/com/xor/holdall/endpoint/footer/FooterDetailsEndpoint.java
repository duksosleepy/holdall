package com.xor.holdall.endpoint.footer;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.footer.FooterDetails;
import com.xor.holdall.data.model.settings.ApplicationSettings;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.footer.FooterDetailsRepository;
import com.xor.holdall.data.repository.settings.ApplicationSettingsRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Nullable;
import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class FooterDetailsEndpoint {

    private final FooterDetailsRepository footerDetailsRepository;

    public FooterDetailsEndpoint(FooterDetailsRepository footerDetailsRepository) {
        this.footerDetailsRepository = footerDetailsRepository;
    }

    @Nullable
    @AnonymousAllowed
    public FooterDetails getFooterDetails() {
        var foundData = CommonUtils.iterableToList(footerDetailsRepository.findAll());
        if (CollectionUtils.isNotEmpty(foundData)) {
            return foundData.get(0);
        }

        return null;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
    public OperationResult<Boolean> updateSettings(@Nonnull FooterDetails footerDetails) {
        footerDetailsRepository.save(footerDetails);
        return OperationResult.ok(Boolean.TRUE);
    }
}