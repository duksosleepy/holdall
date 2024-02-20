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
import com.xor.holdall.data.model.carrier.VNPostDispatchCarrier;
import com.xor.holdall.data.model.footer.FooterDetails;
import com.xor.holdall.data.model.postal.PostalDistrict;
import com.xor.holdall.data.model.postal.PostalProvince;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.product.ProductDescription;
import com.xor.holdall.data.model.salesorder.SalesOrderShippingMethod;
import com.xor.holdall.data.model.seodetails.SEODetails;
import com.xor.holdall.data.model.settings.ApplicationSettings;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.roles.SystemAdministrator;
import com.xor.holdall.data.repository.carrier.DispatchCarrierRepository;
import com.xor.holdall.data.repository.carrier.VNPostDispatchCarrierRepository;
import com.xor.holdall.data.repository.footer.FooterDetailsRepository;
import com.xor.holdall.data.repository.postal.PostalDistrictRepository;
import com.xor.holdall.data.repository.postal.PostalProvinceRepository;
import com.xor.holdall.data.repository.postal.PostalWardRepository;
import com.xor.holdall.data.repository.settings.ApplicationSettingsRepository;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import com.xor.holdall.data.service.product.ProductGroupService;
import com.xor.holdall.restdataoperations.vnpost.VNPostRestDataOperations;
import com.xor.holdall.restdataoperations.vnpost.model.VNPostDistrict;
import com.xor.holdall.restdataoperations.vnpost.model.VNPostProvince;
import com.xor.holdall.restdataoperations.vnpost.model.VNPostWard;
import com.xor.holdall.utils.EComAppUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Nonnull;
import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AppDataInitializer implements HasLogger {
    private final AppUserDataRepository userRepo;
    private final ProductGroupService groupService;
    private final OrganizationRepo organizationRepo;
    private final ApplicationSettingsRepository settingsRepository;
    private final FooterDetailsRepository footerDetailsRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final DispatchCarrierRepository carrierRepository;
    private final VNPostDispatchCarrierRepository vnPostDispatchCarrierRepository;

    private final PostalProvinceRepository provinceRepository;
    private final PostalDistrictRepository postalDistrictRepository;
    private final PostalWardRepository postalWardRepository;


    private boolean updateProducts = false;
    private boolean updateDescriptions = true;
    private boolean updatePermaLinks = true;
    private boolean updateVNPostCodes = false;

    public AppDataInitializer(AppUserDataRepository userRepo, ProductGroupService groupService,
                              OrganizationRepo organizationRepo, ApplicationSettingsRepository settingsRepository,
                              FooterDetailsRepository footerDetailsRepository,
                              PaymentMethodRepository paymentMethodRepository,
                              DispatchCarrierRepository carrierRepository,
                              VNPostDispatchCarrierRepository vnPostDispatchCarrierRepository,
                              PostalProvinceRepository provinceRepository,
                              PostalDistrictRepository postalDistrictRepository,
                              PostalWardRepository postalWardRepository) {
        this.userRepo = userRepo;
        this.groupService = groupService;
        this.organizationRepo = organizationRepo;
        this.settingsRepository = settingsRepository;
        this.footerDetailsRepository = footerDetailsRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.carrierRepository = carrierRepository;
        this.vnPostDispatchCarrierRepository = vnPostDispatchCarrierRepository;

        this.provinceRepository = provinceRepository;
        this.postalDistrictRepository = postalDistrictRepository;
        this.postalWardRepository = postalWardRepository;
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

        if (this.footerDetailsRepository.count() <= 0) {
            FooterDetails footerDetails = getDefaultFooterDetails();
            footerDetailsRepository.save(footerDetails);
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

        if (updateVNPostCodes) {
            logInfo("Updating vn post codes");

            VNPostDispatchCarrier vnPostDispatchCarrier = EComAppUtils.getVnPostDispatchCarrier(this.vnPostDispatchCarrierRepository);
            if (Objects.nonNull(vnPostDispatchCarrier)) {
                VNPostRestDataOperations restDataOperations = vnPostDispatchCarrier.createRestDataOperations();
                VNPostProvince[] provinceDetails = restDataOperations.getProvinceDetails();
                for (VNPostProvince provinceDetail : provinceDetails) {
                    PostalProvince byName = provinceRepository.findByName(provinceDetail.getProvinceName());
                    if (Objects.nonNull(byName)) {
                        byName.setVnPostCode(provinceDetail.getProvinceCode());
                        provinceRepository.save(byName);
                    }
                }

                VNPostDistrict[] vnPostDistricts = restDataOperations.getDistrictDetails();
                for (VNPostDistrict vnPostDistrict : vnPostDistricts) {
                    try {
                        String districtName = vnPostDistrict.getDistrictName();
                        if (districtName.indexOf(".") > 0) {
                            districtName = vnPostDistrict.getDistrictName().substring((vnPostDistrict.getDistrictName().indexOf(".") + 1)).trim();
                        }
                        List<PostalDistrict> foundDistricts = postalDistrictRepository.gwFindByFilter(GWFilter.like(districtName, "name"));
                        if (CollectionUtils.isNotEmpty(foundDistricts)) {
                            var byName = foundDistricts.stream().findFirst().orElse(null);
                            if (Objects.nonNull(byName)) {
                                byName.setVnPostCode(vnPostDistrict.getDistrictCode());
                                postalDistrictRepository.save(byName);
                            }
                        }
                    } catch (UnsupportedFilterTypeException e) {
                        throw new RuntimeException(e);
                    }
                }

                int totalUpdates = 0;
                VNPostWard[] vnPostWards = restDataOperations.getWardsDetails();
                for (VNPostWard vnPostWard : vnPostWards) {
                    try {
                        String wardName = vnPostWard.getCommuneName();
                        if (wardName.indexOf(".") > 0) {
                            wardName = vnPostWard.getCommuneName().substring((vnPostWard.getCommuneName().indexOf(".") + 1)).trim();
                        }
                        List<PostalWard> foundWards = postalWardRepository.gwFindByFilter(GWFilter.like(wardName, "wardName"));
                        if (CollectionUtils.isNotEmpty(foundWards)) {
                            var byName = foundWards.stream().findFirst().orElse(null);
                            if (Objects.nonNull(byName)) {
                                byName.setVnPostCode(vnPostWard.getDistrictCode());
                                postalWardRepository.save(byName);
                                logInfo("Updated " + totalUpdates++);
                            }
                        }
                    } catch (UnsupportedFilterTypeException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            logInfo("Done updating vn post codes");

        }
    }

    @Nonnull
    private static FooterDetails getDefaultFooterDetails() {
        FooterDetails footerDetails = new FooterDetails();
        footerDetails.setDescriptionText("Holdall is a fashion brand providing high-quality products made from superior materials.");
        footerDetails.setDescriptionTextVn("Holdall is a fashion brand providing high-quality products made from superior materials.");
        footerDetails.setAddress("268 4395 Benedum Drive, New York, NY, 90025");
        footerDetails.setAddressVn("268 4395 Benedum Drive, New York, NY, 90025");
        footerDetails.setEmail("support@holdall.com");
        footerDetails.setTel("+84 1335 334 635");
        footerDetails.setWorkingHours("Mon - Sat 8:00 AM - 5:00 PM");
        footerDetails.setWorkingHoursVn("Mon - Sat 8:00 AM - 5:00 PM");
        footerDetails.setCopyrightNotice("© Copyright 2024. All Rights Reserved.");
        return footerDetails;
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