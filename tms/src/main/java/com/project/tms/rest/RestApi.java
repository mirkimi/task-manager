package com.project.tms.rest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class RestApi {

    @Value("${api.bnm.url.exchange-rate}")
    private String bnmUrl;

    private final RestClient restClient;

    public RestApi(RestClient restClient) {
        this.restClient = restClient;
    }

    public <T> T callApi(String url, Class<T> object){
        return restClient.get()
                .uri(url)
                .header(HttpHeaders.ACCEPT, "application/vnd.BNM.API.v1+json")
                .retrieve()
                .body(object);
    }

}
