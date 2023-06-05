package com.xor.holdall.config;

import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.config.PostLoginUIConfig;
import com.xor.vaadinstarter.ui.components.navigation.bar.AppBar;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.TextColor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.util.Objects;

@Configuration
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PostLoginUIConfigImpl implements PostLoginUIConfig {

    private final ProductCategoryRepository categoryRepo;

    private final WarehouseRepository warehouseRepository;

    public PostLoginUIConfigImpl(ProductCategoryRepository categoryRepo, WarehouseRepository warehouseRepository) {
        this.categoryRepo = categoryRepo;
        this.warehouseRepository = warehouseRepository;
    }

    @Override
    public void setupPostLoginComponentsForAppbar(AppBar appBar) {
        ProductCategory category = categoryRepo.findByCategory(AppConstants.UNCATEGORIZED_CAT_NAME);
        if (category == null) {
            category = new ProductCategory();
            category.setCategory(AppConstants.UNCATEGORIZED_CAT_NAME);
            category.setShowInMenu(false);
            category.setFeatured(false);
            categoryRepo.save(category);
        }

        var warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.nonNull(warehouse)) {
            appBar.addActionItem(UIUtils.createPrimaryButton(warehouse.getName()));
        }

    }

}
