package com.bookstore.core.servlets;

import static org.junit.jupiter.api.Assertions.*;

import com.bookstore.core.service.NPUtilService;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;

import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.testing.mock.sling.servlet.MockSlingHttpServletRequest;
import org.apache.sling.testing.mock.sling.servlet.MockSlingHttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.ServletException;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
@ExtendWith({AemContextExtension.class, MockitoExtension.class})
class RecentArticleTest {

    private final AemContext context = new AemContext();

    @InjectMocks
    RecentArticle recentArticle;

    MockSlingHttpServletRequest request;
    MockSlingHttpServletResponse response;

    @Mock
    NPUtilService npUtilService;

    @Mock
    ResourceResolver resourceResolver;

    @BeforeEach
    void init(){
        request = context.request();
        response = context.response();
    }

    @Test
    void testDoGetMethod() throws ServletException, IOException {

        when(npUtilService.getResourceResolver()).thenReturn(resourceResolver);
        when(resourceResolver.getUserID()).thenReturn("admin");

        recentArticle.doGet(request,response);

        String output = response.getOutputAsString();

        assertEquals("Message from do get method", output);
    }

    @Test
    void testDoPostMethod() throws ServletException, IOException {

        recentArticle.doPost(request,response);

        String output = response.getOutputAsString();

        assertEquals("Message from doPost method", output);
    }
}