package com.xor.holdall.restdataoperations.instamojo;

import com.xor.groundwork.config.AppTimeZoneConfig;
import com.xor.holdall.restdataoperations.RestDataOperationsHelper;
import com.xor.holdall.restdataoperations.instamojo.model.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class InstamojoRestDataOperations implements RestDataOperationsHelper {
    public static final String INSTAMOJO_BILLING_INSTRUMENT_BANK_TRANSFER = "Bank Transfer";

    // TODO check production mode before deployment
    private static final String BASE_URL = "https://test.instamojo.com/";
//    private static final String BASE_URL = "https://api.instamojo.com/";

    private static final String ACCESS_TOKEN_URL = BASE_URL + "oauth2/token/";
    private static final String PAYMENT_REQUEST_URL = BASE_URL + "v2/payment_requests/";
    private static final String PAYMENTS_URL = BASE_URL + "v2/payments/";

    private static final String clientId =
            "test_xxGuTn7ThBm3M4yzwbTIOLgWyNrPaGsej0z";
    private static final String clientSecret =
            "test_feu1ccnJMbWh8JBuGE3D3mMcsPdfApYL6hM6J84ZD2QMlf3eJ4W5rYV7KL654k5N02LftKbvIhvN60twbe5kKdEZmpOi9srCOH5JlecKKmaoZTuTrjwjqDM8TY2";

    private InstamojoToken accessToken = new InstamojoToken();

    @Override
    public WebClient getWebClient() {
        if (accessToken == null) {
            accessToken = requestAccessToken();
        } else {
            long differenceSec = ChronoUnit.SECONDS.between(accessToken.getLastUpdated(),
                    LocalDateTime.now(AppTimeZoneConfig.DEFAULT_TIME_ZONE_ID));
            if (differenceSec >= accessToken.getExpiresIn()) {
                accessToken = requestAccessToken();
            }
        }

        final String finalToken = accessToken.getAccessToken();

        return WebClient.builder()
                .defaultHeaders(headers -> {
                    headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                    headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + finalToken);
                }).build();
    }

    private InstamojoToken requestAccessToken() {
        InstamojoTokenRequest tokenRequest = new InstamojoTokenRequest();
        tokenRequest.setGrantType("client_credentials");
        tokenRequest.setClientID(clientId);
        tokenRequest.setClientSecret(clientSecret);

        WebClient webClient = RestDataOperationsHelper.super.getWebClient();
        try {
            return webClient.post().uri(ACCESS_TOKEN_URL)
                    .body(Mono.just(tokenRequest), InstamojoTokenRequest.class)
                    .retrieve()
                    .bodyToMono(InstamojoToken.class).block();
        } catch (WebClientResponseException ex) {
            if (ex.getStatusCode().is2xxSuccessful()) {
                return null;
            }
            System.out.println("Response failed >> " + ex.getStatusCode());
            System.out.println("Response failed >> " + ex.getResponseBodyAsString());
        }

        return null;
    }

    public InstamojoPaymentRequest createPaymentRequest(InstamojoPaymentRequest request) {
        return postData(PAYMENT_REQUEST_URL, request, InstamojoPaymentRequest.class, InstamojoPaymentRequest.class);
    }

    public InstamojoRefundResponse createRefundRequest(InstamojoRefundRequest request, String paymentId) {
        return postData(PAYMENTS_URL + paymentId + "/refund/", request, InstamojoRefundRequest.class,
                InstamojoRefundResponse.class);
    }

    public InstamojoRefundResponse createCompleteRefundRequest(InstamojoCompleteRefundRequest request,
                                                               String paymentId) {
        return postData(PAYMENTS_URL + paymentId + "/refund/", request, InstamojoCompleteRefundRequest.class,
                InstamojoRefundResponse.class);
    }

    public InstamojoPaymentResponse getPaymentDetails(String paymentId) {
        return getData(PAYMENTS_URL + paymentId + "/", InstamojoPaymentResponse.class);
    }

}
