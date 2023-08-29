package com.xor.holdall.restdataoperations.fundiin;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xor.groundwork.springboot.rest.RestDataOperationsHelper;
import com.xor.holdall.restdataoperations.fundiin.model.FundiinPaymentReqResponse;
import com.xor.holdall.restdataoperations.fundiin.model.FundiinPaymentRequest;
import com.xor.holdall.utils.PaymentGatewayUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

public class FundiinRestDataOperations implements RestDataOperationsHelper {
    public static final String INSTAMOJO_BILLING_INSTRUMENT_BANK_TRANSFER = "Bank Transfer";
    private static final String PAYMENTS_URL = "v2/payments";

    private final String baseUrl;
    private final String clientId;
    private final String merchantId;
    private final String secretKey;
    private String signatureData;

    public FundiinRestDataOperations(String baseUrl, String clientId, String merchantId, String secretKey) {
        this.baseUrl = baseUrl;
        this.clientId = clientId;
        this.merchantId = merchantId;
        this.secretKey = secretKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getClientId() {
        return clientId;
    }

    @Override
    public WebClient getWebClient() {
        String signature = PaymentGatewayUtils.generateHmacSHA256Signature(this.secretKey, signatureData);
        return WebClient.builder()
                .defaultHeaders(headers -> {
                    headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                    headers.add("client-Id", clientId);
                    headers.add("signature", signature);
                }).build();
    }

    public FundiinPaymentReqResponse createPaymentRequest(FundiinPaymentRequest request) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            this.signatureData = mapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        System.out.println(this.signatureData);

        return postData(getBaseUrl() + PAYMENTS_URL, request, FundiinPaymentRequest.class, FundiinPaymentReqResponse.class);
    }

//    public InstamojoPaymentResponse getPaymentDetails(String paymentId) {
//        return getData(getBaseUrl() + PAYMENTS_URL + paymentId + "/", InstamojoPaymentResponse.class);
//    }
}
