package com.xor.holdall.endpoint.carrier;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.carrier.VNPostDispatchCarrier;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.SalesOrderDeliveryType;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.carrier.VNPostDispatchCarrierRepository;
import com.xor.holdall.data.repository.postal.PostalAddressRepository;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.restdataoperations.vnpost.model.VNPostChargesResponse;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Nullable;
import javax.annotation.security.RolesAllowed;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class VNPostDispatchCarrierEndpoint {
    private static final List<String> SERVICE_CODES_STANDARD = Arrays.asList("CTN007", "CTN009", "CTN001");
    private static final List<String> SERVICE_CODES_EXPRESS = Arrays.asList("ETN013", "ETN037", "ETN011");

    private final VNPostDispatchCarrierRepository vnPostDispatchCarrierRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final PostalAddressRepository postalAddressRepository;


    @Autowired
    public VNPostDispatchCarrierEndpoint(VNPostDispatchCarrierRepository vnPostDispatchCarrierRepository,
                                         WarehouseRepository warehouseRepository, ProductRepository productRepository,
                                         PostalAddressRepository postalAddressRepository) {
        this.vnPostDispatchCarrierRepository = vnPostDispatchCarrierRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
        this.postalAddressRepository = postalAddressRepository;
    }

    @Nullable
    public VNPostDispatchCarrier getVNPostCarrier() {
        return EComAppUtils.getVnPostDispatchCarrier(vnPostDispatchCarrierRepository);
    }

    public OperationResult<VNPostDispatchCarrier> save(VNPostDispatchCarrier dispatchCarrier) {
        dispatchCarrier.setName("VNPost");
        dispatchCarrier.setHasAPI(true);
        dispatchCarrier.setSelfPickup(false);
        dispatchCarrier.setShowOnPOSInvoice(true);
        VNPostDispatchCarrier save = vnPostDispatchCarrierRepository.save(dispatchCarrier);
        return OperationResult.ok(save);
    }

    @AnonymousAllowed
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_CUSTOMER})
    public OperationResult<List<DeliveryTypeCharges>> calculateShippingChargesForAddressID(Long warehouseId,
                                                                               long addressId,
                                                                               List<Long> productIds) {

        PostalAddress shippingAddress = null;
        shippingAddress = postalAddressRepository.findById(addressId)
                .orElse(null);

        if (Objects.isNull(shippingAddress)) {
            return OperationResult.error("Selected address not found");
        }

        return calculateShippingCharges(warehouseId, shippingAddress.getWard(), productIds);
    }

    @AnonymousAllowed
    public OperationResult<List<DeliveryTypeCharges>> calculateShippingCharges(Long warehouseId,
                                                                               PostalWard ward,
                                                                               List<Long> productIds) {
        VNPostDispatchCarrier vnPostDispatchCarrier = EComAppUtils.getVnPostDispatchCarrier(vnPostDispatchCarrierRepository);
        if (Objects.isNull(vnPostDispatchCarrier)) {
            return OperationResult.error("Your address is not serviceable");
        }

        if (!vnPostDispatchCarrier.createRestDataOperations().
                validateWardForVnPostCode(ward, false)) {
            return OperationResult.error("Your address is not serviceable");
        }

        Warehouse warehouse = EComAppUtils.getWarehouseByIdSafe(warehouseRepository, warehouseId);

        List<DeliveryTypeCharges> deliveryTypeCharges = new ArrayList<>();

        double standardTotal = 0d;
        boolean standardAvailableForAll = true;

        double expressTotal = 0d;
        boolean expressAvailableForAll = true;

        for (Long productId : productIds) {
            Product product = productRepository.findById(productId).orElse(null);
            if (Objects.nonNull(product)) {
                double maxForProductStandard = 0d;
                double maxForProductExpress = 0d;

                VNPostChargesResponse[] vnPostChargesResponses = vnPostDispatchCarrier.createRestDataOperations().calculateChargesRequest(warehouse, ward, product);
                for (VNPostChargesResponse vnPostChargesResponse : vnPostChargesResponses) {
                    if (SERVICE_CODES_STANDARD.contains(vnPostChargesResponse.getServiceCode())) {
                        maxForProductStandard = maxForProductStandard < vnPostChargesResponse.getTotalFee() ?
                                vnPostChargesResponse.getTotalFee() : maxForProductStandard;
                    }

                    if (SERVICE_CODES_EXPRESS.contains(vnPostChargesResponse.getServiceCode())) {
                        maxForProductExpress = maxForProductExpress < vnPostChargesResponse.getTotalFee() ?
                                vnPostChargesResponse.getTotalFee() : maxForProductExpress;
                        expressTotal += vnPostChargesResponse.getTotalFee();
                    }
                }

                standardTotal += maxForProductStandard;
                expressTotal += maxForProductExpress;

                if (maxForProductStandard <= 0) {
                    standardAvailableForAll = false;
                }

                if (maxForProductExpress <= 0) {
                    expressAvailableForAll = false;
                }
            }
        }

        if (standardTotal > 0 && standardAvailableForAll) {
            var standard = new DeliveryTypeCharges();
            standard.setDeliveryType(SalesOrderDeliveryType.STANDARD_DELIVERY);
            standard.setCharges(standardTotal);
            deliveryTypeCharges.add(standard);
        }

        if (expressTotal > 0 && expressAvailableForAll) {
            var express = new DeliveryTypeCharges();
            express.setDeliveryType(SalesOrderDeliveryType.EXPRESS_DELIVERY);
            express.setCharges(expressTotal);
            deliveryTypeCharges.add(express);
        }

        return OperationResult.ok(deliveryTypeCharges);
    }

    @Nullable
    @AnonymousAllowed
    public DeliveryTypeCharges typeDefinationForDeliveryTypeCharges() {
        return null;
    }
}
