package com.xor.holdall.ui.views.product;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.AnchorTarget;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.treegrid.TreeGrid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.renderer.LitRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.service.product.ProductFilters;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Bottom;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Left;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Right;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Top;
import com.xor.vaadinstarter.ui.views.HasConfirmation;
import com.xor.vaadinstarter.ui.views.HasNotifications;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.security.RolesAllowed;
import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

@Tag("course-view")
@Route(value = AppConstants.PAGE_PRODUCT_MANAGEMENT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_PRODUCT_MANAGEMENT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class ProductView extends Div implements HasConfirmation, HasLogger, HasNotifications {
    private final ProductService _service;
    private final ProductCategoryRepository categoryRepository;
    private TreeGrid<Product> grid;
    private Button toggleAllButton;
    private Button newSimpleProductButton;
    private TextField searchField;
    private MultiSelectComboBox<ProductCategory> categoryFilter;
    private boolean outOfStock;
    private boolean showInactive;
    private boolean expanded = false;
    private List<Product> dataProvider;

    public ProductView(ProductService service, ProductCategoryRepository categoryRepository) {
        this._service = service;
        this.categoryRepository = categoryRepository;
        dataProvider = CommonUtils.iterableToCollection(_service.getProductsByFilterList(new ProductFilters())).stream().filter(product -> {
            return !(product instanceof ProductVariation);
        }).collect(Collectors.toList());
        setupLayout();
    }

    private void setupLayout() {
        addClassNames("flex", "flex-col", "w-full", "h-full", "box-border");

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexDirection.COLUMN);
        content.setHeight("100%");
        content.addClassNames("p-l", "pt-0");

        Tabs tabs = new Tabs();
        tabs.add(new Tab(EComAppUtils.getTranslatedText("product.all")), new Tab(EComAppUtils.getTranslatedText("product.lowOnStock")), new Tab(EComAppUtils.getTranslatedText("product.inactive")));

        tabs.addSelectedChangeListener(evt -> {
            outOfStock = StringUtils.equals(evt.getSelectedTab().getLabel(), "Low on stock");
            showInactive = StringUtils.equals(evt.getSelectedTab().getLabel(), "Inactive");
            search();
        });

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexDirection.ROW);

        searchField = new TextField();
        searchField.addValueChangeListener(event -> search());
        searchField.setValueChangeMode(ValueChangeMode.EAGER);
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setPlaceholder("Search By SKU, Name");

        categoryFilter = new MultiSelectComboBox<>();
        categoryFilter.setPlaceholder("Filter by category");
        categoryFilter.setItems(CommonUtils.iterableToList(categoryRepository.findAll()));
        categoryFilter.setItemLabelGenerator(ProductCategory::getCategory);
        categoryFilter.addValueChangeListener(event -> search());

        toggleAllButton = UIUtils.createPrimaryButton("Toggle All", VaadinIcon.TREE_TABLE);
        newSimpleProductButton = UIUtils.createPrimaryButton(EComAppUtils.getTranslatedText("product.newProduct"), VaadinIcon.PLUS);

        toggleAllButton.addClickListener(evt -> this.toggleAll());
        newSimpleProductButton.addClickListener(evt -> UI.getCurrent().navigate(ProductEditor.class));

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(searchField, categoryFilter, toggleAllButton, newSimpleProductButton);
        topBar.setFlexGrow(1, searchField);
        topBar.setFlexGrow(1, categoryFilter);

        content.add(topBar);

        grid = new TreeGrid<>();
        grid.setItems(dataProvider, this::getVariations);
        grid.addColumn(
                        LitRenderer.<Product>of(
                                        "<vaadin-avatar img='${item.image}' class='${item.className}' name='${item.itemName}' alt='Product Image'></vaadin-avatar>")
                                .withProperty("image", (product) -> {

                                    var featuredImage = "/images/no-image.png";
                                    if (Objects.nonNull(product.getFeaturedImage())
                                            && StringUtils.isNotBlank(product.getFeaturedImage().getMediaPath())) {
                                        var file = new File(product.getFeaturedImage().getMediaPath());
                                        featuredImage = "app_uploads/media/" + file.getName();
                                    }
                                    return featuredImage;
                                })
                                .withProperty("itemName", Product::getName).withProperty("className", (product) -> {
                                    var className = "hidden";
                                    if (product instanceof ProductGroup) {
                                        className = "";
                                    }
                                    return className;
                                }))
                .setHeader("").setFlexGrow(0).setAutoWidth(true);

        grid.addHierarchyColumn(Product::getSku).setHeader("SKU").setWidth("200px").setResizable(true);
        grid.addColumn(
                        LitRenderer.<Product>of("<div style='text-align:left; white-space:normal;'>${item.name}</div>")
                                .withProperty("name", Product::getName))
                .setHeader(EComAppUtils.getTranslatedText("product.name")).setFlexGrow(1);
        grid.addColumn(product -> {
                    if (product instanceof ProductGroup
                            && CollectionUtils.isNotEmpty(((ProductGroup) product).getVariations())) {
                        return "";
                    }
                    return Objects.nonNull(product.getAvailableStock()) ? product.getAvailableStock() : "";
                })
                .setHeader(EComAppUtils.getTranslatedText("product.stock")).setAutoWidth(true);
        grid.addColumn(product -> {
                    if (product instanceof ProductGroup
                            && CollectionUtils.isNotEmpty(((ProductGroup) product).getVariations())) {
                        return "";
                    }
                    return Objects.nonNull(product.getCommittedStock()) ? product.getCommittedStock() : "";
                })
                .setHeader(EComAppUtils.getTranslatedText("product.committed")).setAutoWidth(true);

        grid.addColumn(product -> {
                    if (product instanceof ProductGroup
                            && CollectionUtils.isNotEmpty(((ProductGroup) product).getVariations())) {
                        return "";
                    }
                    return Objects.nonNull(product.getSoldTill()) ? product.getSoldTill().intValue() : "";
                })
                .setHeader(EComAppUtils.getTranslatedText("product.sold")).setAutoWidth(true).setSortable(true).setSortProperty("soldTill");

        grid.addColumn(product -> {
            if (product instanceof ProductGroup
                    && CollectionUtils.isNotEmpty(((ProductGroup) product).getVariations())) {
                return "";
            }

            return product.getPrice().getPrice();
        }).setHeader(EComAppUtils.getTranslatedText("product.price")).setAutoWidth(true);
        grid.addColumn(product -> {
            if (product instanceof ProductGroup
                    && CollectionUtils.isNotEmpty(((ProductGroup) product).getVariations())) {
                return "";
            }

            return CommonUtils.formatToCurrency(product.getLastPurchasePrice());
        }).setHeader(EComAppUtils.getTranslatedText("product.lastPurchase")).setAutoWidth(true);
        grid.addColumn(product -> product.getProductCategoriesStr()).setHeader("Category");
        grid.addColumn(product -> {
            if (ApprovalStatus.getActiveCompatibleStatus().contains(product.getApprovalStatus())) {
                return ApprovalStatus.ACTIVE.getDisplayName();
            }

            return product.getApprovalStatus().getDisplayName();
        }).setHeader(EComAppUtils.getTranslatedText("product.status"));

        grid.addColumn(new ComponentRenderer<>(product -> {
            FlexBoxLayout buttonsContainer = new FlexBoxLayout();
            buttonsContainer.setFlexDirection(FlexDirection.ROW);
            if (!(product instanceof ProductVariation)) {
                Checkbox check = new Checkbox();
                check.setValue(product.getFeatured());
                check.setEnabled(SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                        SystemUserDefaultRoles.STR_ROLE_EDITOR));
                check.addValueChangeListener(evt -> {
                    if (evt.isFromClient()) {
                        Boolean value = evt.getValue();
                        product.setFeatured(value);
                        _service.save(product);
                        grid.getDataProvider().refreshAll();
                    }
                });
                buttonsContainer.add(check);
            }
            return buttonsContainer;
        })).setResizable(false).setHeader(EComAppUtils.getTranslatedText("product.featured"));

        grid.addColumn(new ComponentRenderer<>(product -> {
            FlexBoxLayout buttonsContainer = new FlexBoxLayout();
            buttonsContainer.setFlexDirection(FlexDirection.ROW);
            if (!(product instanceof ProductVariation)) {
                Checkbox check = new Checkbox();
                check.setValue(product.getNonExchangeable());
                check.setEnabled(SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                        SystemUserDefaultRoles.STR_ROLE_EDITOR));
                check.addValueChangeListener(evt -> {
                    if (evt.isFromClient()) {
                        Boolean value = evt.getValue();
                        product.setNonExchangeable(value);
                        _service.save(product);
                        grid.getDataProvider().refreshAll();
                    }
                });
                buttonsContainer.add(check);
            }
            return buttonsContainer;
        })).setResizable(false).setHeader(EComAppUtils.getTranslatedText("product.nonExchangeable"));

        grid.addColumn(new ComponentRenderer<>(data -> {
            FlexBoxLayout buttonsContainer = new FlexBoxLayout();
            buttonsContainer.setFlexDirection(FlexDirection.ROW);
            if (!(data instanceof ProductVariation)) {
                Icon menuIcon = VaadinIcon.ELLIPSIS_DOTS_H.create();
                ContextMenu contextMenu = new ContextMenu(menuIcon);
                contextMenu.setOpenOnClick(true);
                Anchor qrLink = new Anchor("/secured/qrcode/" + data.getId(),
                        "View QR Code", AnchorTarget.BLANK);
                contextMenu.addItem(qrLink);
                contextMenu.addItem("Edit Product", e -> this.editProduct(data));
                if (SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                        SystemUserDefaultRoles.STR_ROLE_EDITOR)) {
//                    contextMenu.addItem("Delete Product", e -> this.deleteProduct(data));
                    contextMenu.addItem(
                            ApprovalStatus.getActiveCompatibleStatus().contains(data.getApprovalStatus())
                                    ? "Mark As Inactive"
                                    : "Mark As Active",
                            e -> this.toggleActivationStatus(data));
                }
                buttonsContainer.add(menuIcon);
            }
            return buttonsContainer;
        })).setFlexGrow(0).setWidth("120px").setResizable(false).setHeader(EComAppUtils.getTranslatedText("product.actions"));

        content.add(grid);

        add(tabs, content);
    }

    private void toggleAll() {
        logInfo("Toggle all");
        if (expanded) {
            grid.collapse(dataProvider);
            expanded = false;
        } else {
            grid.expand(dataProvider);
            expanded = true;
        }
    }

    public List<Product> getVariations(Product product) {
        List<Product> result = new ArrayList<>(5);
        if (product instanceof ProductGroup && CollectionUtils.isNotEmpty(((ProductGroup) product).getVariations())) {
            ((ProductGroup) product).getVariations().forEach(variation -> {
                if (outOfStock && variation.getAvailableStock() <= EComAppUtils.getLowStockThresholdFromAppSettings()) {
                    result.add(variation);
                } else {
                    result.add(variation);
                }
            });
        }

        return result;
    }

    private void search() {
        var filters = new ProductFilters();
        filters.setNameOrSKU(searchField.getValue());
        dataProvider = CommonUtils.iterableToCollection(_service.getProductsByFilterList(filters))
                .stream().filter(product -> {
                    boolean filterResult = !(product instanceof ProductVariation);

                    Set<ProductCategory> categoryFilters = categoryFilter.getValue();
                    Set<ProductCategory> childFilters = new HashSet<>();

                    if (filterResult && CollectionUtils.isNotEmpty(categoryFilters)) {
                        for (ProductCategory productCategory : categoryFilters) {
                            if (productCategory.getParentCategory() == null) {
                                childFilters.addAll(categoryRepository.findByParentCategory(productCategory));
                            }
                        }

                        filterResult = product.getProductCategory().stream().anyMatch(categoryFilters::contains)
                                || (CollectionUtils.isNotEmpty(childFilters)
                                && product.getProductCategory().stream().anyMatch(childFilters::contains));
                    }

                    if (filterResult && outOfStock) {
                        filterResult = product.getAvailableStock() <= 0;
                    }

                    if (filterResult && showInactive) {
                        filterResult = Objects.equals(ApprovalStatus.INACTIVE, product.getApprovalStatus());
                    }

                    return filterResult;
                }).collect(Collectors.toList());
        grid.setItems(dataProvider, this::getVariations);
    }

    private void editProduct(Product data) {
        System.out.println("Edit");
        if (data instanceof ProductGroup) {
            UI.getCurrent().navigate(ProductEditor.class, data.getId());
//            if (CollectionUtils.isEmpty(((ProductGroup) data).getVariations())) {
//                UI.getCurrent().navigate(NewSimpleProductView.class, data.getId());
//            } else {
//                UI.getCurrent().navigate(NewVariableProductView.class, data.getId());
//            }
        }
    }

    private void deleteProduct(Product data) {
        toggleActivationStatus(data);
        search();
    }

    private void toggleActivationStatus(Product data) {
        List<Product> variations = getVariations(data);
        if (CollectionUtils.isNotEmpty(variations)) {
            for (Product variation : variations) {
                variation.setApprovalStatus(Objects.equals(ApprovalStatus.ACTIVE, data.getApprovalStatus()) ? ApprovalStatus.INACTIVE
                        : ApprovalStatus.ACTIVE);
                _service.save(data);
            }
        }

        var newStatus =Objects.equals(ApprovalStatus.ACTIVE, data.getApprovalStatus()) ? ApprovalStatus.INACTIVE
                : ApprovalStatus.ACTIVE;
        data.setApprovalStatus(newStatus);
        _service.save(data);
        search();
        showSuccess(newStatus == ApprovalStatus.ACTIVE ? "Product is active now" : "Product is inactive now");
    }
}