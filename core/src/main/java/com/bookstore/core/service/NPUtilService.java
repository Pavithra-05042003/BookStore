package com.bookstore.core.service;

import com.bookstore.core.schedulers.WeeklyJobConsumer;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

@Component(service = NPUtilService.class)
public class NPUtilService {

    private static String SERVICE="bookstore-service-user";
    @Reference
    private ResourceResolverFactory resolverFactory;
    private static final Logger log = LoggerFactory.getLogger(NPUtilService.class);
    public ResourceResolver getResourceResolver()
    {
      Map<String,Object> map=new  HashMap<>();
      map.put(ResourceResolverFactory.SUBSERVICE,SERVICE);
        try {
            log.info("nputil working");
          return  resolverFactory.getServiceResourceResolver(map);
        } catch (LoginException e) {
            throw new RuntimeException(e);
        }
    }
}