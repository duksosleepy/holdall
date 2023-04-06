package com.xor.holdall.restdataoperations.DTDC;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xor.groundwork.springboot.rest.RestDataOperationsHelper;
import com.xor.holdall.restdataoperations.DTDC.model.DTDCTrackingRequest;
import com.xor.holdall.restdataoperations.DTDC.model.DTDCTrackingResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class DTDCRestDataOperations implements RestDataOperationsHelper {
    private static final String BASE_URL = "https://blktracksvc.dtdc.com/dtdc-api/rest/JSONCnTrk/";

//    private static final String API_KEY = "86f58ecb79b9939c6a2e4758f33f5b";
    private static final String ACCESS_TOKEN = "PL2649_trk:95cce41da41677e1df6af1097d2c4bbc";

    private static final String TRACKING_URL = BASE_URL + "getTrackDetails";

    @Override
    public WebClient getWebClient() {
        return WebClient.builder()
                .defaultHeaders(headers -> {
                    headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                    headers.add("X-Access-Token", ACCESS_TOKEN);
                }).build();
    }

    public DTDCTrackingResponse getTrackingDetails(DTDCTrackingRequest trackingRequest) {
        try {
            return postData(TRACKING_URL, trackingRequest, DTDCTrackingRequest.class, DTDCTrackingResponse.class);
        } catch (Exception ex) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                return mapper.readValue(ex.getMessage(), DTDCTrackingResponse.class);
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        }
        return null;
    }
}
