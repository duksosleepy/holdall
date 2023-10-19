package com.xor.holdall.ui.views.promotions;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.commons.utils.CalendarConverter;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.promotions.PromotionalCoupon;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.promotions.PromotionalCouponRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.components.navigation.menu.NavigationMenu;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.vaadin.tinymce.TinyMce;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.util.Objects;

@Tag("promotions-crud-view")
@Route(value = AppConstants.PAGE_PROMOTIONS_CRUD, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_PROMOTIONS_CRUD)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class PromotionsCrudView extends AbstractEntityCrud<PromotionalCoupon> {
    private static String COL_SPAN = "colspan";

    public PromotionsCrudView(PromotionalCouponRepository repository, CustomerRepository customerRepository,
                              ProductService productService, AppMediaService mediaService) {
        super(PromotionalCoupon.class, new Grid<>(), buildPromotionsCrudEditor(customerRepository, productService, mediaService),
                FilterableCrudService.createService(repository));
    }

    public static CrudEntityEditor<PromotionalCoupon> buildPromotionsCrudEditor(CustomerRepository customerRepository, ProductService productService, AppMediaService mediaService) {
        TextField promotionName = new TextField(EComAppUtils.getTranslatedText("promotion.promotionName"));
        promotionName.setPlaceholder("Enter Promotion Name");
        promotionName.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        TextField couponCode = new TextField(EComAppUtils.getTranslatedText("promotion.couponCode"));
        couponCode.setPlaceholder("Enter Coupon Code");
        couponCode.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        NumberField discount = new NumberField(EComAppUtils.getTranslatedText("promotion.discount"));
        discount.setPlaceholder("Enter Discount (min 1, max 100)");
        discount.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        NumberField maxDiscountAmount = new NumberField(EComAppUtils.getTranslatedText("promotion.maximumDiscountAmount"));
        maxDiscountAmount.getElement().setAttribute(AppConstants.COL_SPAN, "2");
        maxDiscountAmount.setPlaceholder("Enter Max Discount Amount");
        maxDiscountAmount.setHelperText(EComAppUtils.getTranslatedText("promotion.enterValueLess"));

        IntegerField maxUsage = new IntegerField(EComAppUtils.getTranslatedText("promotion.maxCouponUsage"));
        maxUsage.getElement().setAttribute(AppConstants.COL_SPAN, "2");
        maxUsage.setPlaceholder("e.g 10 then coupon will be valid for first 10 users only");
        maxUsage.setHelperText("enter value less than zero to unlimited on usage");

        Checkbox newCustomerOnly = new Checkbox(EComAppUtils.getTranslatedText("promotion.newCustomerOnly"));
        newCustomerOnly.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        Checkbox allCustomers = new Checkbox(EComAppUtils.getTranslatedText("promotion.allCustomer"));
        allCustomers.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        AppMediaSingleSelectorField promotionImage = new AppMediaSingleSelectorField(mediaService);
        promotionImage.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        Checkbox showOverlayText = new Checkbox("Show overlay");
        showOverlayText.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        MultiSelectComboBox<Customer> customers = new MultiSelectComboBox<>("Select Customers");
        customers.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(customerRepository));
        customers.setItemLabelGenerator(customer -> {
            return customer.getName() + " (" + customer.getEmail() + ")";
        });
        customers.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        Checkbox allProducts = new Checkbox("Applicable on all products?");
        allProducts.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        MultiSelectComboBox<Product> products = new MultiSelectComboBox<>("Select Products");
        products.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(productService));
        products.setItemLabelGenerator(product -> {
            return product.getName() + " (" + product.getSku() + ")";
        });
        products.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        DatePicker startDate = new DatePicker(EComAppUtils.getTranslatedText("promotion.startDate"));
        startDate.setMin(LocalDate.now());
        startDate.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        DatePicker endDate = new DatePicker(EComAppUtils.getTranslatedText("promotion.endDate"));
        endDate.setMin(LocalDate.now().plusDays(1));
        endDate.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        startDate
                .addValueChangeListener(e -> endDate.setMin(e.getValue()));
        endDate.addValueChangeListener(
                e -> startDate.setMax(e.getValue()));

        customers.setVisible(false);
        products.setVisible(false);

        newCustomerOnly.addValueChangeListener(evt -> {
            allCustomers.setVisible(Objects.isNull(evt.getValue()) || !evt.getValue());
            boolean visible = (Objects.isNull(evt.getValue()) || !evt.getValue()) && !allCustomers.getValue();
            customers.setVisible(visible);
        });

        allCustomers.addValueChangeListener(evt -> {
            customers.setVisible(Objects.isNull(evt.getValue()) || !evt.getValue());
        });

        allProducts.addValueChangeListener(evt -> {
            products.setVisible(Objects.isNull(evt.getValue()) || !evt.getValue());
        });

        var promotionImageLabel = new Div(UIUtils.createH3Label(EComAppUtils.getTranslatedText("promotion.promotionImage")));
        promotionImageLabel.addClassNames("mt-l", "mb-m");
        promotionImageLabel.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        TinyMce promotionContent = new TinyMce();
        promotionContent.configure("menubar", "view format");
        promotionContent.configure("plugins", "print preview importcss searchreplace autolink autosave save directionality visualblocks visualchars fullscreen image link media template codesample table charmap hr pagebreak nonbreaking anchor insertdatetime advlist lists wordcount textpattern noneditable help charmap quickbars emoticons");
        promotionContent.configure("toolbar", "undo redo | bold italic underline strikethrough | fontfamily fontsize blocks | alignleft aligncenter alignright alignjustify | outdent indent |  numlist bullist | forecolor backcolor removeformat | pagebreak | charmap emoticons | fullscreen  preview | quickimage media link table");
        promotionContent.setMaxHeight("250px");
        promotionContent.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        var contentLabel = new Div(UIUtils.createH3Label(EComAppUtils.getTranslatedText("promotion.promotionContent")));
        contentLabel.addClassNames("mt-l", "mb-m");
        contentLabel.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        FormLayout form = new FormLayout(promotionName, couponCode, discount, maxDiscountAmount, maxUsage, newCustomerOnly, allCustomers, customers, allProducts, products, startDate, endDate, showOverlayText, promotionImageLabel, promotionImage, contentLabel, promotionContent);

        BeanValidationBinder<PromotionalCoupon> binder = new BeanValidationBinder<>(PromotionalCoupon.class);

        binder.bind(promotionName, "promotionName");
        binder.bind(couponCode, "couponCode");
        binder.bind(discount, "discount");
        binder.bind(maxDiscountAmount, "maxDiscountAmount");
        binder.bind(maxUsage, "maxUsage");
        binder.bind(newCustomerOnly, "newCustomerOnly");
        binder.bind(allCustomers, "allCustomers");
        binder.bind(customers, "customers");
        binder.bind(allProducts, "allProducts");
        binder.bind(products, "products");
        binder.bind(startDate, "startDate");
        binder.bind(endDate, "endDate");
        binder.bind(promotionImage, "promotionImage");
        binder.bind(showOverlayText, "showOverlayText");
        binder.bind(promotionContent, "promotionContent");


        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<PromotionalCoupon>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }


    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_PROMOTIONS_CRUD;
    }

    @Override
    protected void setupGrid(Grid<PromotionalCoupon> grid) {
        grid.addColumn(PromotionalCoupon::getCouponCode).setHeader(EComAppUtils.getTranslatedText("promotion.couponCode")).setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(PromotionalCoupon::getDiscount).setHeader(EComAppUtils.getTranslatedText("promotion.discount")).setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(coupon -> {
            return coupon.isNewCustomerOnly() ? "Yes"
                    : "No";
        }).setHeader(EComAppUtils.getTranslatedText("promotion.newCustomerOnly")).setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(coupon -> {
            return coupon.isAllCustomers() ? "Yes"
                    : "For specific customers only";
        }).setHeader(EComAppUtils.getTranslatedText("promotion.allCustomer")).setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(coupon -> {
            return coupon.isAllProducts() ? "Yes"
                    : "For specific products only";
        }).setHeader(EComAppUtils.getTranslatedText("promotion.allProducts")).setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(coupon -> {
            return Objects.nonNull(coupon.getStartDate()) ? CalendarConverter.localDateInString(coupon.getStartDate())
                    : "NA";
        }).setHeader(EComAppUtils.getTranslatedText("promotion.startDate")).setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(coupon -> {
            return Objects.nonNull(coupon.getEndDate()) ? CalendarConverter.localDateInString(coupon.getEndDate())
                    : "NA";
        }).setHeader(EComAppUtils.getTranslatedText("promotion.endDate")).setFlexGrow(1).setAutoWidth(true);
    }

    @Override
    public boolean haveEditAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public boolean haveDeleteAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public boolean showEditorInDialog() {
        return false;
    }

    @Override
    public String getEntityName() {
        return EComAppUtils.getTranslatedText("promotion.newPromotionalCoupon");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("promotion.editPromotionalCoupon");
    }

}
