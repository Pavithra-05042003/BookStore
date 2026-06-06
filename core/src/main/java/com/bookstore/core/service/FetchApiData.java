package com.bookstore.core.service;

import org.json.JSONArray;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = FetchApiData.class)
public class FetchApiData {

    private static final Logger LOG = LoggerFactory.getLogger(FetchApiData.class);
    private static final String API_URL = "https://fakestoreapi.com/products";

    private final CloseableHttpClient client;

    // Default constructor for OSGi
    public FetchApiData() {
        this(HttpClients.createDefault());
    }

    // Constructor injection for testing
    FetchApiData(CloseableHttpClient client) {
        this.client = client;
    }

    public JSONArray getPosts() {
        try {
            HttpGet request = new HttpGet(API_URL);
            try (CloseableHttpResponse response = client.execute(request)) {
                String json = EntityUtils.toString(response.getEntity());
                return new JSONArray(json);
            }
        } catch (Exception e) {
            LOG.error("Error fetching API data", e);
            return new JSONArray();
        }
    }
}