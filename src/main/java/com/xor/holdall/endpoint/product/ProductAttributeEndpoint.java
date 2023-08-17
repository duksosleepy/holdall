package com.xor.holdall.endpoint.product;

import com.google.common.collect.Lists;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.ProductGroupAttributeInformation;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.security.PermitAll;
import java.util.ArrayList;
import java.util.List;

@Endpoint
@AnonymousAllowed
public class ProductAttributeEndpoint extends AbstractEntityFilterableCrudEndpoint<ProductAttribute, String> {

    private final ProductAttributeRepository repo;

    public ProductAttributeEndpoint(ProductAttributeRepository repo) {
        this.repo = repo;
    }

    @Override
    protected FilterableCrudService<ProductAttribute, String> getService() {
        return FilterableCrudService.createService(repo);
    }

    @Nonnull
    public List<@Nonnull ProductAttribute> findAllUIProductAttributes() {
        return repo.findAllByShowOnUIOrderByUiOrderAsc(true);
    }

    @PermitAll
    public List<List<ProductAttributeItem>> createCartesianProduct(List<ProductGroupAttributeInformation> attributeInformations) {
        List<List<ProductAttributeItem>> allSelectedAttrItemsList = new ArrayList<>();
        for (var selectedGI : attributeInformations) {
            if (CollectionUtils.isNotEmpty(selectedGI.getSelectedAttributeItems())) {
                allSelectedAttrItemsList.add(new ArrayList<>(selectedGI.getSelectedAttributeItems()));
            }
        }

        return Lists.cartesianProduct(allSelectedAttrItemsList);
    }
}