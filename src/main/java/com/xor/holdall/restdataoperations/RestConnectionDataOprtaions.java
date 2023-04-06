package com.xor.holdall.restdataoperations;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.holdall.data.model.restapiconnection.RestConnection;
import com.xor.holdall.data.repository.restapiconnection.RestConnectionRepository;
import org.apache.commons.lang3.StringUtils;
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
import java.time.LocalDateTime;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public interface RestConnectionDataOprtaions extends HasLogger {
        public default String fetchFile(String uri, RestConnection connection,
                        MediaType mediaType, String filePath) {
                Flux<DataBuffer> bodyToMono = getWebClient(connection).get().uri(uri).accept(mediaType).retrieve()
                                .bodyToFlux(DataBuffer.class);

                final Path path = FileSystems.getDefault().getPath(filePath);
                DataBufferUtils.write(bodyToMono, path, StandardOpenOption.CREATE_NEW).block();
                return filePath;
        }

        public default <T> T fetchData(String uri, Class<? extends T> returnType, RestConnection connection) {
                return getWebClient(connection).get().uri(uri).retrieve().bodyToMono(returnType).block();
        }

        public default <DATA_TYPE, RETURN_TYPE> RETURN_TYPE postData(String uri, DATA_TYPE data,
                        RestConnection connection,
                        Class<? extends DATA_TYPE> bodyClass, Class<? extends RETURN_TYPE> returnType) {
                WebClient webClient = getWebClient(connection);
                if (data != null) {
                        try {
                                return webClient.post().uri(uri).body(Mono.just(data), bodyClass).retrieve()
                                                .bodyToMono(returnType).block();
                                // String resp = webClient.post().uri(uri).body(Mono.just(data),
                                // bodyClass).retrieve()
                                // .bodyToMono(String.class).block();

                                // ObjectMapper mapper = new ObjectMapper();
                                // mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
                                // return mapper.readValue(resp, returnType);
                        } catch (WebClientResponseException ex) {
                                if (ex.getStatusCode().is2xxSuccessful()) {
                                        return null;
                                }
                                System.out.println("Response failed >> " + ex.getStatusCode());
                                System.out.println("Response failed >> " + ex.getResponseBodyAsString());
                        }
                        // catch (JsonMappingException e) {
                        // e.printStackTrace();
                        // } catch (JsonProcessingException e) {
                        // e.printStackTrace();
                        // }
                } else {
                        return webClient.post().uri(uri).retrieve()
                                        .bodyToMono(returnType).block();
                }

                throw new IllegalArgumentException("Body can not be null");
        }

        public default <T> void postData(String uri, T data, RestConnection connection, Class<? extends T> bodyClass) {
                if (data != null) {
                        try {
                                ObjectMapper mapper = new ObjectMapper();
                                String stringData = mapper.writeValueAsString(data);
                                System.out.println(stringData);
                                String result = getWebClient(connection).post().uri(uri)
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

        public default String postData(String uri, RestConnection connection) {
                return this.postData(uri, null, connection, null, String.class);
        }

        public default <DATA_TYPE, RETURN_TYPE> RETURN_TYPE putData(String uri, DATA_TYPE data,
                        RestConnection connection, Class<? extends DATA_TYPE> bodyClass,
                        Class<? extends RETURN_TYPE> returnType) {
                WebClient webClient = getWebClient(connection);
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

        public default String putData(String uri, RestConnection connection) {
                return this.putData(uri, null, connection, null, String.class);
        }

        public default <RETURN_TYPE> RETURN_TYPE deleteData(String uri, RestConnection connection,
                        Class<? extends RETURN_TYPE> returnType) {
                WebClient webClient = getWebClient(connection);
                try {
                        return webClient.delete().uri(uri).retrieve()
                                        .bodyToMono(returnType).block();
                } catch (WebClientResponseException ex) {
                        if (ex.getStatusCode().is2xxSuccessful()) {
                                return null;
                        }
                        System.out.println("Response failed >> " + ex.getStatusCode());
                        System.out.println("Response failed >> " + ex.getResponseBodyAsString());
                }

                return null;
        }

        public default String deleteData(String uri, RestConnection connection) {
                return this.deleteData(uri, connection, String.class);
        }

        public String requestRefreshToken(RestConnection connection);

        public RestConnectionRepository getRestConnectionRepo();

        public default WebClient getWebClient(RestConnection connection) {
                var restConnection = getRestConnectionRepo().findById(connection.getId()).orElse(null);
                LocalDateTime tokenUpdateDate = restConnection.getTokenUpdateDate();
                if (Objects.isNull(tokenUpdateDate)) {
                        tokenUpdateDate = LocalDateTime.of(2022, Month.JANUARY, 1, 12, 0, 0);
                }
                logInfo("Last token updated >> " + tokenUpdateDate);
                logInfo("Date time now >> " + LocalDateTime.now());
                long differenceSec = ChronoUnit.SECONDS.between(tokenUpdateDate,
                                LocalDateTime.now());
                String token = connection.getAccessToken();
                if (differenceSec >= Long.parseLong(connection.getTokenExpiry())
                                && StringUtils.isNotBlank(connection.getRefreshToken())) {
                        logInfo("Requesting new token > difference = " + differenceSec);
                        token = requestRefreshToken(connection);
                }

                final String finalToken = token;

                return WebClient.builder()
                                .defaultHeaders(headers -> {
                                        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                                        headers.add(HttpHeaders.AUTHORIZATION, getTokenPrefix() + finalToken);
                                }).build();
        }

        public String getTokenPrefix();
}
