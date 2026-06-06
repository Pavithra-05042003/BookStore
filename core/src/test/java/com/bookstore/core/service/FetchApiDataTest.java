package com.bookstore.core.service;

import org.json.JSONArray;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FetchApiDataTest {

    @Test
    void testGetPostsSuccess() throws Exception {
        String fakeJson = "[{\"id\":1,\"title\":\"Test Product\"}]";

        CloseableHttpClient mockClient = mock(CloseableHttpClient.class);
        CloseableHttpResponse mockResponse = mock(CloseableHttpResponse.class);
        HttpEntity entity = new StringEntity(fakeJson, StandardCharsets.UTF_8);

        when(mockResponse.getEntity()).thenReturn(entity);
        when(mockClient.execute(any())).thenReturn(mockResponse);

        FetchApiData fetchApiData = new FetchApiData(mockClient);
        JSONArray result = fetchApiData.getPosts();

        assertEquals(1, result.length());
        assertEquals("Test Product", result.getJSONObject(0).getString("title"));
    }

    @Test
    void testGetPostsFailure() throws Exception {
        CloseableHttpClient mockClient = mock(CloseableHttpClient.class);
        when(mockClient.execute(any())).thenThrow(new RuntimeException("API down"));

        FetchApiData fetchApiData = new FetchApiData(mockClient);
        JSONArray result = fetchApiData.getPosts();

        assertEquals(0, result.length()); // empty array on failure
    }
}