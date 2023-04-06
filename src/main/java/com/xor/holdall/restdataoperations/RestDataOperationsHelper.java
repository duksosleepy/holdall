package com.xor.holdall.restdataoperations;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public interface RestDataOperationsHelper {
    public default String getFile(String uri, MediaType mediaType, String filePath) {
        Flux<DataBuffer> bodyToMono = getWebClient().get().uri(uri).accept(mediaType).retrieve()
                .bodyToFlux(DataBuffer.class);

        final Path path = FileSystems.getDefault().getPath(filePath);
        DataBufferUtils.write(bodyToMono, path, StandardOpenOption.CREATE_NEW).block();
        return filePath;
    }

    public default <T> T getData(String uri, Class<? extends T> returnType) {
        return getWebClient().get().uri(uri).retrieve().bodyToMono(returnType).block();
    }

    public default <DATA_TYPE, RETURN_TYPE> RETURN_TYPE postData(String uri, DATA_TYPE data,
            Class<? extends DATA_TYPE> bodyClass, Class<? extends RETURN_TYPE> returnType) {
        WebClient webClient = getWebClient();
        if (data != null) {
            try {
                return webClient.post().uri(uri).body(Mono.just(data), bodyClass).retrieve()
                        .bodyToMono(returnType).block();
            } catch (WebClientResponseException ex) {
                if (ex.getStatusCode().is2xxSuccessful()) {
                    return null;
                }
                System.out.println("Response failed >> " + ex.getStatusCode());
                System.out.println("Response failed >> " + ex.getResponseBodyAsString());
                String response = ex.getResponseBodyAsString();
                throw new IllegalArgumentException(response);
            }
        } else {
            return webClient.post().uri(uri).retrieve()
                    .bodyToMono(returnType).block();
        }

    }

    public default <T> void postData(String uri, T data, Class<? extends T> bodyClass) {
        if (data != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                String stringData = mapper.writeValueAsString(data);
                System.out.println(stringData);
                String result = getWebClient().post().uri(uri)
                        .body(Mono.just(stringData), String.class)
                        .retrieve()
                        .bodyToMono(String.class).block();
                System.out.println(result);
            } catch (WebClientResponseException ex) {
                System.out.println("Response failed >> " + ex.getStatusCode());
                System.out.println("Response failed >> " + ex.getResponseBodyAsString());
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        }
    }

    public default <RETURN_TYPE> RETURN_TYPE postData(String uri, Class<? extends RETURN_TYPE> returnType) {
        return postData(uri, null, null, returnType);
    }

    public default String postData(String uri) {
        return postData(uri, null, null, String.class);
    }

    public default <DATA_TYPE, RETURN_TYPE> RETURN_TYPE putData(String uri, DATA_TYPE data,
            Class<? extends DATA_TYPE> bodyClass,
            Class<? extends RETURN_TYPE> returnType) {
        WebClient webClient = getWebClient();
        if (data != null) {
            try {
                return webClient.put().uri(uri).body(Mono.just(data), bodyClass).retrieve()
                        .bodyToMono(returnType).block();
            } catch (WebClientResponseException ex) {
                if (ex.getStatusCode().is2xxSuccessful()) {
                    return null;
                }
                System.out.println("Response failed >> " + ex.getStatusCode());
                System.out.println("Response failed >> " + ex.getResponseBodyAsString());
            }
        } else {
            return webClient.post().uri(uri).retrieve()
                    .bodyToMono(returnType).block();
        }

        throw new IllegalArgumentException("Body can not be null");
    }

    public default String putData(String uri) {
        return putData(uri, null, null, String.class);
    }

    public default WebClient getWebClient() {
        return WebClient.builder()
                .defaultHeaders(headers -> {
                    headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                }).build();
    }

    public static RestDataOperationsHelper createDefault() {
        return new RestDataOperationsHelper() {
        };
    }
}
