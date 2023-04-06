package com.xor.holdall.restdataoperations.mjml;

import com.xor.groundwork.springboot.rest.RestDataOperationsHelper;
import com.xor.holdall.restdataoperations.mjml.model.MJMLRequest;
import com.xor.holdall.restdataoperations.mjml.model.MJMLResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class MjmlOperations implements RestDataOperationsHelper {
    private static final String appId = "bb96a81f-a914-4fc8-a5ad-97cbbfeffe80";
    private static final String publicKey = "4d9c7a8e-983b-4f0a-8a10-74009b7c321c";
    private static final String secretKey = "5fcc42ea-4497-4af4-bebd-bf8f70b09493";

    private static final String RENDER_ENDPOINT = "https://api.mjml.io/v1/render";

    @Override
    public WebClient getWebClient() {
        return WebClient.builder()
                .defaultHeaders(headers -> {
                    headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                    headers.setBasicAuth(appId, secretKey);
                }).build();
    }

    public MJMLResponse convertToHtml(String mjml) {
        return postData(RENDER_ENDPOINT, new MJMLRequest(mjml), MJMLRequest.class, MJMLResponse.class);
    }
}
