package com.xor.holdall.config;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.i18n.I18NProvider;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.holdall.config.i18n.LanguageSelectionComponent;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.config.PostLoginUIConfig;
import com.xor.vaadinstarter.ui.components.navigation.bar.AppBar;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.util.Objects;

@Configuration
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PostLoginUIConfigImpl implements PostLoginUIConfig {

    private final ProductCategoryRepository categoryRepo;

    private final WarehouseRepository warehouseRepository;

    private final I18NProvider i18NProvider;

    private final AppUserDataRepository userDataRepository;

    public PostLoginUIConfigImpl(ProductCategoryRepository categoryRepo,
                                 WarehouseRepository warehouseRepository,
                                 I18NProvider i18NProvider, AppUserDataRepository userDataRepository) {
        this.categoryRepo = categoryRepo;
        this.warehouseRepository = warehouseRepository;
        this.i18NProvider = i18NProvider;
        this.userDataRepository = userDataRepository;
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

        Div actionItems = new Div();
        actionItems.addClassNames("flex", "gap-m");

        var warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.nonNull(warehouse)) {
            actionItems.add(UIUtils.createPrimaryButton(warehouse.getName()));
        }

        var languageSelectionComponent = new LanguageSelectionComponent();
        languageSelectionComponent.setupComponent(i18NProvider, userDataRepository);
        actionItems.add(languageSelectionComponent);

        appBar.addActionItem(actionItems);
    }

}
