package com.xor.holdall.config;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.groundwork.config.AppTimeZoneConfig;
import com.xor.groundwork.domain.model.organization.Organization;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.groundwork.domain.repositories.OrganizationRepo;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.groundwork.springboot.data.repository.UnsupportedFilterTypeException;
import com.xor.holdall.data.model.carrier.DispatchCarrier;
import com.xor.holdall.data.model.product.ProductDescription;
import com.xor.holdall.data.model.salesorder.SalesOrderShippingMethod;
import com.xor.holdall.data.model.seodetails.SEODetails;
import com.xor.holdall.data.model.settings.ApplicationSettings;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.roles.SystemAdministrator;
import com.xor.holdall.data.repository.carrier.DispatchCarrierRepository;
import com.xor.holdall.data.repository.settings.ApplicationSettingsRepository;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import com.xor.holdall.data.service.product.ProductGroupService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AppDataInitializer implements HasLogger {
    private final AppUserDataRepository userRepo;
    private final ProductGroupService groupService;
    private final OrganizationRepo organizationRepo;
    private final ApplicationSettingsRepository settingsRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final DispatchCarrierRepository carrierRepository;
    private boolean updateProducts = false;
    private boolean updateDescriptions = true;
    private boolean updatePermaLinks = true;

    public AppDataInitializer(AppUserDataRepository userRepo, ProductGroupService groupService,
                              OrganizationRepo organizationRepo, ApplicationSettingsRepository settingsRepository,
                              PaymentMethodRepository paymentMethodRepository,
                              DispatchCarrierRepository carrierRepository) {
        this.userRepo = userRepo;
        this.groupService = groupService;
        this.organizationRepo = organizationRepo;
        this.settingsRepository = settingsRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.carrierRepository = carrierRepository;
    }

    @PostConstruct
    public void postConstruct() {
        if (userRepo.count() <= 0) {
            createDefaultAdminUser();
        }

        if (updateProducts) {
            groupService.findAll().forEach(group -> {

                if (updateDescriptions) {
                    if (CollectionUtils.isEmpty(group.getDescriptions())) {
                        List<ProductDescription> descriptions = new ArrayList<>();
                        ProductDescription defaultDescription = new ProductDescription();
                        defaultDescription.setTitle("Product Description");
                        defaultDescription.setDescription(group.getDescription());
                        descriptions.add(defaultDescription);

                        group.setDescriptions(descriptions);
                        logInfo("Updated description for " + group.getName());
                    }
                }

                if (updatePermaLinks) {
                    if (Objects.isNull(group.getSeoDetails())) {
                        group.setSeoDetails(new SEODetails());
                    }

                    if (StringUtils.isEmpty(group.getSeoDetails().getPermanentLink())) {
                        group.getSeoDetails().setPermanentLink(CommonUtils.replaceWhitespaceAndHyphens(group.getName()));
                        logInfo("Updated link >> " + group.getSku());
                    }
                }

                groupService.save(group);
            });
        }

        if (this.settingsRepository.count() <= 0) {
            ApplicationSettings settings = new ApplicationSettings();
            settings.setDefaultDescriptionTitle("Product Description");
            settingsRepository.save(settings);
        }

        List<DispatchCarrier> dispatchCarriers = new ArrayList<>();
        try {
            dispatchCarriers = carrierRepository.gwFindByFilter(GWFilter.equals("Self Pickup", "name"));
        } catch (UnsupportedFilterTypeException e) {
            throw new RuntimeException(e);
        }

        DispatchCarrier selfPickup = new DispatchCarrier();
        if (CollectionUtils.isEmpty((dispatchCarriers))) {
            selfPickup.setHasTracking(false);
            selfPickup.setSelfPickup(true);
            selfPickup.setShowOnCheckout(true);
            selfPickup.setShowOnPOSInvoice(true);
            selfPickup.setDefaultShippingAmount(0d);
            selfPickup.setName(CommonUtils.upperCaseUnderscoreToHumanFriendly(SalesOrderShippingMethod.SELF_PICKUP.name()));
            selfPickup.setTrackingPageURL("");
            carrierRepository.save(selfPickup);
        } else {
            selfPickup = dispatchCarriers.get(0);
        }

        List<ApplicationSettings> applicationSettings = CommonUtils.iterableToList(settingsRepository.findAll());
        for (ApplicationSettings applicationSetting : applicationSettings) {
            boolean saveSettings = false;
            if (applicationSetting.getLowStockThreshold() <= 0) {
                applicationSetting.setLowStockThreshold(20);
                saveSettings = true;
            }

            if (Objects.isNull(applicationSetting.getDefaultDispatchCarrier())) {
                applicationSetting.setDefaultDispatchCarrier(selfPickup);
                saveSettings = true;
            }

            if (saveSettings) {
                settingsRepository.save(applicationSetting);
            }
        }

        List<PaymentMethod> cahsMethods = new ArrayList<>();
        try {
            cahsMethods = paymentMethodRepository.gwFindByFilter(GWFilter.equals(true, "isCash"));
        } catch (UnsupportedFilterTypeException e) {
            throw new RuntimeException(e);
        }

        if (CollectionUtils.isEmpty((cahsMethods))) {
            PaymentMethod defaultCash = new PaymentMethod();
            defaultCash.setCash(true);
            defaultCash.setCashOnDelivery(false);
            defaultCash.setPaymentMethod("Cash");
            paymentMethodRepository.save(defaultCash);
        }

        List<PaymentMethod> codMethods = new ArrayList<>();
        try {
            codMethods = paymentMethodRepository.gwFindByFilter(GWFilter.equals(true, "isCashOnDelivery"));
        } catch (UnsupportedFilterTypeException e) {
            throw new RuntimeException(e);
        }

        if (CollectionUtils.isEmpty((codMethods))) {
            PaymentMethod defaultCOD = new PaymentMethod();
            defaultCOD.setCash(false);
            defaultCOD.setCashOnDelivery(true);
            defaultCOD.setPaymentMethod("Cash On Delivery");
            paymentMethodRepository.save(defaultCOD);
        }
    }

    private void createDefaultAdminUser() {
        AppUser admin = new AppUser();
        admin.setCreationDate(LocalDateTime.now(AppTimeZoneConfig.DEFAULT_TIME_ZONE_ID));
        admin.setFirstName("System");
        admin.setLastName("Admin");
        admin.setUsername("admin@holdall.com");
        admin.setPassword("$2a$10$caFgHPIFGmOv8MY42dwy8ughQhiRorhLxutjb58hEIMAxH1p7tY2W");
        admin.setRepeatPassword("$2a$10$caFgHPIFGmOv8MY42dwy8ughQhiRorhLxutjb58hEIMAxH1p7tY2W");
        admin.setMobileNo("7768005773");

        Set<AppUserRole<?>> roles = new HashSet<>();
        SystemAdministrator adminRole = new SystemAdministrator();
        adminRole.setUser(admin);
        roles.add(adminRole);

        Organization org = new Organization();
        org.setOrganizationName("Holdall");
        org.setOrderPrefix("HA-");
        Organization saved = organizationRepo.save(org);

        admin.setRole(roles);
        admin.setOrganization(saved);

        Set<Organization> userOrganizations = new HashSet<>();
        userOrganizations.add(saved);
        admin.setUserOrganizations(userOrganizations);

        userRepo.save(admin);
    }
}