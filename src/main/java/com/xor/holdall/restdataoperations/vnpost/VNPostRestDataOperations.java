package com.xor.holdall.restdataoperations.vnpost;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xor.groundwork.springboot.rest.RestDataOperationsHelper;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.restdataoperations.vnpost.model.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

public class VNPostRestDataOperations implements RestDataOperationsHelper {
    private static final String BASE_URL = "https://my-uat.vnpost.vn/MYVNP_API/customer-partner/";
    private static final String ACCESS_TOKEN_URL = BASE_URL + "GetAccessToken";
    private static final String CHARGES_URL = BASE_URL + "ServicesCharge";
    private static final String PROVINCE_DATA_URL = BASE_URL + "getAllProvince";
    private static final String DISTRICT_DATA_URL = BASE_URL + "getAllDistrict";
    private static final String WARDS_DATA_URL = BASE_URL + "getAllCommune";

    private static final String TRACKING_URL = BASE_URL + "getTrackDetails";
    private final String username;
    private final String password;
    private final String customerCode;
    private String accessToken = "";

    public VNPostRestDataOperations(String username, String password, String customerCode) {
        this.username = username;
        this.password = password;
        this.customerCode = customerCode;
    }

    @Override
    public WebClient getWebClient() {
        if (StringUtils.isBlank(accessToken)) {
            this.createAccessToken();
        }

        final int size = 16 * 1024 * 1024;
        final ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(size))
                .build();

        return WebClient.builder()
                .exchangeStrategies(strategies)
                .defaultHeaders(headers -> {
                    headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                    headers.add("token", accessToken);
                }).build();
    }

    public void createAccessToken() {

        var webclient = WebClient.builder()
                .defaultHeaders(headers -> {
                    headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                }).build();

        VNPostTokenRequest data = new VNPostTokenRequest();
        data.setUsername(this.username);
        data.setPassword(this.password);
        data.setCustomerCode(this.customerCode);

        if (data != null) {
            try {
                VNPostTokenResponse tokenResponse = webclient.post().uri(ACCESS_TOKEN_URL).body(Mono.just(data), VNPostTokenRequest.class).retrieve()
                        .bodyToMono(VNPostTokenResponse.class).block();
                this.accessToken = tokenResponse.getToken();
            } catch (WebClientResponseException ex) {
                logError("Exception while calling URI:" + ACCESS_TOKEN_URL);
                System.out.println("Response failed >> " + ex.getStatusCode());
                System.out.println("Response failed >> " + ex.getResponseBodyAsString());
                String response = ex.getResponseBodyAsString();
                throw new IllegalArgumentException(response);
            }
        }
    }

    public VNPostChargesResponse[] calculateChargesRequest(Warehouse fromWarehouse,
                                                           PostalWard ward,
                                                           Product product) {
        VNPostChargesRequest request = new VNPostChargesRequest();
        request.setCustomerCode(this.customerCode);

        VNPostChargesRequestData data = new VNPostChargesRequestData();

        if (!validateAddressForVnPostCode(fromWarehouse.getAddress(), true)) {
            throw new IllegalArgumentException("Warehouse Address not serviceable");
        }

        if (!validateWardForVnPostCode(ward, true)) {
            throw new IllegalArgumentException("Address not serviceable");
        }

        data.setSenderProvinceCode(fromWarehouse.getAddress().getWard().getDistrict().getProvince().getVnPostCode());
        data.setSenderProvinceName(fromWarehouse.getAddress().getWard().getDistrict().getProvince().getName());
        data.setSenderDistrictCode(fromWarehouse.getAddress().getWard().getDistrict().getVnPostCode());
        data.setSenderDistrictName(fromWarehouse.getAddress().getWard().getDistrict().getName());
        data.setSenderCommuneCode(fromWarehouse.getAddress().getWard().getVnPostCode());
        data.setSenderCommuneName(fromWarehouse.getAddress().getWard().getWardName());

        data.setReceiverProvinceCode(ward.getDistrict().getProvince().getVnPostCode());
        data.setReceiverProvinceName(ward.getDistrict().getProvince().getName());
        data.setReceiverDistrictCode(ward.getDistrict().getVnPostCode());
        data.setReceiverDistrictName(ward.getDistrict().getName());
        data.setReceiverCommuneCode(ward.getVnPostCode());
        data.setReceiverCommuneName(ward.getWardName());
        data.setReceiverNational("VN");
        data.setReceiverCity(null);
        data.setOrgCodeAccept(null);
        data.setReceiverPostCode("");
        data.setAddonService(new VNPostChargesRequestAddon[]{});
        data.setAdditionRequest(new VNPostChargesRequestAddon[]{});

        data.setWeight(product.getShippingDetails().getWeight());
        data.setWidth(product.getShippingDetails().getWidth());
        data.setLength(product.getShippingDetails().getLength());
        data.setHeight(product.getShippingDetails().getHeight());

        data.setServiceCode("");

        request.setData(data);

        ObjectMapper mapper = new ObjectMapper();
        try {
            String stringData = mapper.writeValueAsString(request);
            System.out.println(stringData);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        VNPostChargesResponse[] result = new VNPostChargesResponse[0];
        try {
             result = postData(CHARGES_URL, request, VNPostChargesRequest.class, VNPostChargesResponse[].class);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }


    public boolean validateAddressForVnPostCode(PostalAddress address, boolean throwException) throws IllegalArgumentException {
        if (StringUtils.isBlank(address.getWard().getVnPostCode())) {
            if (throwException) {
                throw new IllegalArgumentException("Ward is not serviceable");
            }
            return false;
        }

        if (StringUtils.isBlank(address.getWard().getDistrict().getVnPostCode())) {
            if (throwException) {
                throw new IllegalArgumentException("District is not serviceable");
            }
            return false;
        }

        if (StringUtils.isBlank(address.getWard().getDistrict().getProvince().getVnPostCode())) {
            if (throwException) {
                throw new IllegalArgumentException("Province is not serviceable");
            }
            return false;
        }

        return true;
    }

    public boolean validateWardForVnPostCode(PostalWard ward, boolean throwException) throws IllegalArgumentException {
        if (StringUtils.isBlank(ward.getVnPostCode())) {
            if (throwException) {
                throw new IllegalArgumentException("Ward is not serviceable");
            }
            return false;
        }

        if (StringUtils.isBlank(ward.getDistrict().getVnPostCode())) {
            if (throwException) {
                throw new IllegalArgumentException("District is not serviceable");
            }
            return false;
        }

        if (StringUtils.isBlank(ward.getDistrict().getProvince().getVnPostCode())) {
            if (throwException) {
                throw new IllegalArgumentException("Province is not serviceable");
            }
            return false;
        }

        return true;
    }


    public VNPostProvince[] getProvinceDetails() {
        try {
            return this.getData(PROVINCE_DATA_URL, VNPostProvince[].class);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public VNPostDistrict[] getDistrictDetails() {
        try {
            return this.getData(DISTRICT_DATA_URL, VNPostDistrict[].class);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public VNPostWard[] getWardsDetails() {
        try {
            return this.getData(WARDS_DATA_URL, VNPostWard[].class);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
}
