package com.bookstore.core.listeners;

import com.bookstore.core.service.NPUtilService;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ModifiableValueMap;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

@Component(
        service = EventHandler.class,
        immediate = true,
        property = {
                EventConstants.EVENT_TOPIC + "=org/apache/sling/api/resource/Resource/ADDED",
                EventConstants.EVENT_FILTER+"=(path=/content/dam/bookstore/*.pdf)"
        }
)
public class PdfUploadEventHandler implements  EventHandler{


    private static final Logger log= LoggerFactory.getLogger(PdfUploadEventHandler.class);
    @Reference
    private NPUtilService npUtilService;

    @Override
    public void handleEvent(Event event) {
        String path = (String) event.getProperty("path");

        if (path == null || !path.endsWith(".pdf")) {
            return;
        }

        ResourceResolver resolver = null;
        try {
            resolver = npUtilService.getResourceResolver();
            Resource resource = resolver.getResource(path);
            if (resource == null) {
                return;
            }

            Resource metadata = resolver.getResource(path + "/jcr:content/metadata");
            if (metadata != null) {
                ModifiableValueMap mv = metadata.adaptTo(ModifiableValueMap.class);
                mv.put("MyId", UUID.randomUUID().toString());
                resolver.commit();
            }
        } catch (Exception e) {
           log.info("exception");
        } finally {
            if (resolver != null && resolver.isLive()) {
                resolver.close();
            }
        }
    }

}