package com.xor.holdall.endpoint.productrequest;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.productrequest.ProductRequest;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.productrequest.ProductRequestRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.vaadinstarter.utils.StarterConstants;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;

@Endpoint
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER })
public class ProductRequestEndpoint extends AbstractEntityFilterableCrudEndpoint<ProductRequest, String> {
    private final FilterableCrudService<ProductRequest, String> service;

    @Autowired
    private ProductRequestEndpoint(ProductRequestRepository productRequestRepository) {
        this.service = FilterableCrudService.createService(productRequestRepository);
    }

    @Nonnull
    @PermitAll
    public OperationResult<@Nonnull Boolean> createProductRequest(ProductRequest request) {
        try {
            if (StringUtils.isNotBlank(request.getImagePath())) {
                request.setImagePath(StarterConstants.UPLOAD_FILES_DIRECTORY + "app_uploads/product-request/"
                        + request.getImagePath());
            }

            ProductRequest saved = service.save(request);
            if (saved != null) {
                return OperationResult.ok(true);
            } else {
                return OperationResult.error("Failed to create new request, Please try again!");
            }
        } catch (Exception ex) {
            return OperationResult.error(ex.getMessage());
        }
    }

    @Override
    protected FilterableCrudService<ProductRequest, String> getService() {
        return service;
    }
}
