package com.xor.holdall.endpoint.settings;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.settings.ApplicationSettings;
import com.xor.holdall.data.repository.settings.ApplicationSettingsRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Nullable;
import javax.annotation.security.PermitAll;

@Endpoint
@PermitAll
public class ApplicationSettingsEndpoint {

    private final ApplicationSettingsRepository settingsRepository;

    public ApplicationSettingsEndpoint(ApplicationSettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    @Nullable
    @AnonymousAllowed
    public ApplicationSettings getApplicationSettings() {
        var foundData = CommonUtils.iterableToList(settingsRepository.findAll());
        if (CollectionUtils.isNotEmpty(foundData)) {
            return foundData.get(0);
        }

        return null;
    }

    @Nonnull
    public OperationResult<Boolean> updateSettings(@Nonnull ApplicationSettings settings) {
        settingsRepository.save(settings);
        return OperationResult.ok(Boolean.TRUE);
    }
}