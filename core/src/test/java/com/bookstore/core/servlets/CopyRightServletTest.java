package com.bookstore.core.servlets;

import static org.junit.jupiter.api.Assertions.*;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class CopyRightServletTest {

    @InjectMocks
    private CopyRightServlet servlet;
    @Mock
    private SlingHttpServletRequest request;
    @Mock
    private SlingHttpServletResponse response;
    @Mock
    private ResourceResolver resourceResolver;
    @Mock
    private Resource resource;
    @Mock
    private ValueMap valueMap;
    private StringWriter stringWriter;
    private PrintWriter writer;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        stringWriter = new StringWriter();
        writer = new PrintWriter(stringWriter);

        when(response.getWriter()).thenReturn(writer);
        when(request.getResourceResolver()).thenReturn(resourceResolver);
    }

    @Test
    void testDoGet_Success() throws Exception {

        when(request.getParameter("path")).thenReturn("/content/test");
        when(resourceResolver.getResource("/content/test")).thenReturn(resource);
        when(resource.getValueMap()).thenReturn(valueMap);

        when(valueMap.get("componentText", String.class)).thenReturn("Hello");
        when(valueMap.get("copyrightText", String.class)).thenReturn("2026");

        servlet.doGet(request, response);

        writer.flush();
        String result = stringWriter.toString();

        assertTrue(result.contains("Hello"));
        assertTrue(result.contains("2026"));
    }

    @Test
    void testDoGet_ResourceNotFound() throws Exception {

        when(request.getParameter("path")).thenReturn("/invalid");
        when(resourceResolver.getResource("/invalid")).thenReturn(null);

        servlet.doGet(request, response);

        writer.flush();
        String result = stringWriter.toString();

        assertTrue(result.contains("resource not found"));
    }

    @Test
    void testDoGet_NullProperties() throws Exception {

        when(request.getParameter("path")).thenReturn("/content/test");
        when(resourceResolver.getResource("/content/test")).thenReturn(resource);
        when(resource.getValueMap()).thenReturn(valueMap);

        when(valueMap.get("componentText", String.class)).thenReturn(null);
        when(valueMap.get("copyrightText", String.class)).thenReturn(null);

        servlet.doGet(request, response);

        writer.flush();
        String result = stringWriter.toString();

        // will be empty JSON values
        assertTrue(result.contains("componentText"));
        assertTrue(result.contains("copyrightText"));
    }
}