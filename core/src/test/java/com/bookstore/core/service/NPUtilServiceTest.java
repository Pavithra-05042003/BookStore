package com.bookstore.core.service;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NPUtilServiceTest {

    private NPUtilService npUtilService;
    private ResourceResolverFactory resolverFactory;

    @BeforeEach
    void setUp() {
        resolverFactory = mock(ResourceResolverFactory.class);
        npUtilService = new NPUtilService();

        // Inject mock into service (since @Reference is normally handled by OSGi)
        // Using reflection here for simplicity in unit tests
        try {
            var field = NPUtilService.class.getDeclaredField("resolverFactory");
            field.setAccessible(true);
            field.set(npUtilService, resolverFactory);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject mock", e);
        }
    }

    @Test
    void testGetResourceResolverSuccess() throws Exception {
        ResourceResolver mockResolver = mock(ResourceResolver.class);
        when(resolverFactory.getServiceResourceResolver(anyMap())).thenReturn(mockResolver);

        ResourceResolver result = npUtilService.getResourceResolver();

        assertNotNull(result, "ResourceResolver should not be null");
        assertEquals(mockResolver, result, "Returned resolver should match mock");
        verify(resolverFactory, times(1)).getServiceResourceResolver(anyMap());
    }

    @Test
    void testGetResourceResolverThrowsLoginException() throws Exception {
        when(resolverFactory.getServiceResourceResolver(anyMap()))
                .thenThrow(new LoginException("Login failed"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> npUtilService.getResourceResolver(),
                "Expected RuntimeException when LoginException occurs");

        assertTrue(ex.getCause() instanceof LoginException);
        verify(resolverFactory, times(1)).getServiceResourceResolver(anyMap());
    }
}