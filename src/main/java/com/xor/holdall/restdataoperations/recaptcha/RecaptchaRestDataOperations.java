package com.xor.holdall.restdataoperations.recaptcha;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xor.holdall.restdataoperations.RestDataOperationsHelper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class RecaptchaRestDataOperations implements RestDataOperationsHelper {
    private static final String BASE_URL = "https://www.google.com/recaptcha/api/siteverify";

    private static final String SITE_KEY = "6LcGNegfAAAAAJxsNT52iT0EQT5hn-EnGUdPfTuq";
    private static final String SITE_SECRET = "6LcGNegfAAAAAGaQI7oRXxrCoWeD_ZNBiFDjydIi";

    @Override
    public WebClient getWebClient() {
        return WebClient.builder()
                .defaultHeaders(headers -> {
                    headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                }).build();
    }

    public RecaptchaResponse verifyToken(String token) {
        try {
            return postData(BASE_URL + "?secret=" + RecaptchaRestDataOperations.SITE_SECRET + "&response=" + token,
                    RecaptchaResponse.class);
        } catch (Exception ex) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                return mapper.readValue(ex.getMessage(), RecaptchaResponse.class);
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public String getCaptchaSiteKey() {
        return RecaptchaRestDataOperations.SITE_KEY;
    }

}
