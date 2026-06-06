package com.bookstore.core.listeners;

import com.bookstore.core.service.NPUtilService;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.osgi.service.event.Event;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

class PdfUploadEventHandlerTest {

    private PdfUploadEventHandler handler;
    private NPUtilService npUtilService;
    private ResourceResolver resolver;

    @BeforeEach
    void setUp() throws Exception {
        handler = new PdfUploadEventHandler();
        npUtilService = mock(NPUtilService.class);
        resolver = mock(ResourceResolver.class);

        // Inject mock NPUtilService
        var field = PdfUploadEventHandler.class.getDeclaredField("npUtilService");
        field.setAccessible(true);
        field.set(handler, npUtilService);

        when(npUtilService.getResourceResolver()).thenReturn(resolver);
    }

    @Test
    void testHandleEventWithValidPdfPath() throws Exception {
        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED",
                java.util.Map.of("path", "/content/dam/bookstore/sample.pdf"));

        Resource resource = mock(Resource.class);
        Resource metadata = mock(Resource.class);
        ModifiableValueMap mv = mock(ModifiableValueMap.class);

        when(resolver.getResource("/content/dam/bookstore/sample.pdf")).thenReturn(resource);
        when(resolver.getResource("/content/dam/bookstore/sample.pdf/jcr:content/metadata")).thenReturn(metadata);
        when(metadata.adaptTo(ModifiableValueMap.class)).thenReturn(mv);
        when(resolver.isLive()).thenReturn(true);

        handler.handleEvent(event);

        verify(mv, times(1)).put(eq("MyId"), anyString());
        verify(resolver, times(1)).commit();
        verify(resolver, times(1)).close();
    }

    @Test
    void testHandleEventWithNonPdfPath() {
        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED",
                java.util.Map.of("path", "/content/dam/bookstore/sample.txt"));

        handler.handleEvent(event);

        verify(npUtilService, never()).getResourceResolver();
    }

    @Test
    void testHandleEventWithNullPath() {
        Map<String, Object> props = new HashMap<>();
        props.put("path", null);

        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED", props);

        handler.handleEvent(event);

        verify(npUtilService, never()).getResourceResolver();
    }

    @Test
    void testHandleEventWithMissingResource() throws PersistenceException {
        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED",
                java.util.Map.of("path", "/content/dam/bookstore/missing.pdf"));

        when(resolver.getResource("/content/dam/bookstore/missing.pdf")).thenReturn(null);
        when(resolver.isLive()).thenReturn(true);

        handler.handleEvent(event);

        verify(resolver, never()).commit();
        verify(resolver, times(1)).close();
    }

    @Test
    void testHandleEventWithMissingMetadata() throws PersistenceException {
        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED",
                java.util.Map.of("path", "/content/dam/bookstore/sample.pdf"));

        Resource resource = mock(Resource.class);
        when(resolver.getResource("/content/dam/bookstore/sample.pdf")).thenReturn(resource);
        when(resolver.getResource("/content/dam/bookstore/sample.pdf/jcr:content/metadata")).thenReturn(null);
        when(resolver.isLive()).thenReturn(true);

        handler.handleEvent(event);

        verify(resolver, never()).commit();
        verify(resolver, times(1)).close();
    }

    @Test
    void testHandleEventWithMetadataAdaptToNull() throws Exception {
        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED",
                java.util.Map.of("path", "/content/dam/bookstore/sample.pdf"));

        Resource resource = mock(Resource.class);
        Resource metadata = mock(Resource.class);

        when(resolver.getResource("/content/dam/bookstore/sample.pdf")).thenReturn(resource);
        when(resolver.getResource("/content/dam/bookstore/sample.pdf/jcr:content/metadata")).thenReturn(metadata);
        when(metadata.adaptTo(ModifiableValueMap.class)).thenReturn(null);
        when(resolver.isLive()).thenReturn(true);

        handler.handleEvent(event);

        verify(resolver, never()).commit();
        verify(resolver, times(1)).close();
    }

    @Test
    void testHandleEventWithResolverNotLive() throws Exception {
        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED",
                java.util.Map.of("path", "/content/dam/bookstore/sample.pdf"));

        Resource resource = mock(Resource.class);
        Resource metadata = mock(Resource.class);
        ModifiableValueMap mv = mock(ModifiableValueMap.class);

        when(resolver.getResource("/content/dam/bookstore/sample.pdf")).thenReturn(resource);
        when(resolver.getResource("/content/dam/bookstore/sample.pdf/jcr:content/metadata")).thenReturn(metadata);
        when(metadata.adaptTo(ModifiableValueMap.class)).thenReturn(mv);
        when(resolver.isLive()).thenReturn(false);

        handler.handleEvent(event);

        verify(mv, times(1)).put(eq("MyId"), anyString());
        verify(resolver, times(1)).commit();
        verify(resolver, never()).close();
    }

    @Test
    void testHandleEventThrowsException() throws Exception {
        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED",
                java.util.Map.of("path", "/content/dam/bookstore/sample.pdf"));

        when(npUtilService.getResourceResolver()).thenThrow(new RuntimeException("forced"));

        handler.handleEvent(event);

        verify(resolver, never()).getResource(anyString());
    }

    @Test
    void testHandleEventWithMetadataAdaptThrowsException() throws Exception {
        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED",
                java.util.Map.of("path", "/content/dam/bookstore/sample.pdf"));

        Resource resource = mock(Resource.class);
        Resource metadata = mock(Resource.class);

        when(resolver.getResource("/content/dam/bookstore/sample.pdf")).thenReturn(resource);
        when(resolver.getResource("/content/dam/bookstore/sample.pdf/jcr:content/metadata")).thenReturn(metadata);
        when(metadata.adaptTo(ModifiableValueMap.class)).thenThrow(new RuntimeException("adapt failure"));
        when(resolver.isLive()).thenReturn(true);

        handler.handleEvent(event);

        verify(resolver, never()).commit();
        verify(resolver, times(1)).close();
    }

    @Test
    void testHandleEventGetResourceThrowsException() throws Exception {
        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED",
                java.util.Map.of("path", "/content/dam/bookstore/sample.pdf"));

        when(resolver.getResource("/content/dam/bookstore/sample.pdf"))
                .thenThrow(new RuntimeException("forced getResource error"));
        when(resolver.isLive()).thenReturn(true);

        handler.handleEvent(event);

        verify(resolver, never()).commit();
        verify(resolver, times(1)).close();
    }

    @Test
    void testHandleEventResolverIsNull() throws Exception {
        Event event = new Event("org/apache/sling/api/resource/Resource/ADDED",
                java.util.Map.of("path", "/content/dam/bookstore/sample.pdf"));

        when(npUtilService.getResourceResolver()).thenReturn(null);

        handler.handleEvent(event);

        verify(resolver, never()).getResource(anyString());
    }
}