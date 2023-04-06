package com.xor.holdall.endpoint.product;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.holdall.data.model.postal.PostalState;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import java.util.Arrays;
import java.util.List;

@Endpoint
public class PostalEndpoint {

    @Nonnull
    @AnonymousAllowed
    public List<@Nonnull PostalState> getStates() {
        return Arrays.asList(PostalState.values());
    }

}
