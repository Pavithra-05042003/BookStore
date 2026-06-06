package com.bookstore.core.servlets;

import static org.junit.jupiter.api.Assertions.*;

import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.servlet.MockSlingHttpServletRequest;
import org.apache.sling.testing.mock.sling.servlet.MockSlingHttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import javax.servlet.ServletException;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(AemContextExtension.class)
class CopyRightServletResourceTypeTest {

    private final AemContext context = new AemContext();

    private CopyRightServletResourceType servlet;

    private MockSlingHttpServletRequest request;
    private MockSlingHttpServletResponse response;

    @BeforeEach
    void setUp() {

        servlet = new CopyRightServletResourceType();

        request = context.request();
        response = context.response();

        Resource resource = context.create().resource(
                "/content/test",
                "componentText", "Demo Component",
                "copyrightText", "© 2026 Demo Company"
        );

        request.setResource(resource);
    }


    @Test
    void testDoGetMethod() throws ServletException, IOException {

        servlet.doGet(request, response);

        String jsonResponse = response.getOutputAsString();

        assertNotNull(jsonResponse);

        assertTrue(jsonResponse.contains("Demo Component"));
        assertTrue(jsonResponse.contains("© 2026 Demo Company"));
    }
}