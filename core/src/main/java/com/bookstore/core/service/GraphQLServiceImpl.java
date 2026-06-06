package com.bookstore.core.service.impl;

import com.bookstore.core.config.GraphQLConfig;
import com.bookstore.core.models.GenericCF;
import com.bookstore.core.service.GraphQLService;

import lombok.extern.slf4j.Slf4j;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;

@Slf4j
@Component(service = GraphQLService.class)
@Designate(ocd = GraphQLConfig.class)
public class GraphQLServiceImpl implements GraphQLService {

    private String endpoint;

    @Activate
    @Modified
    protected void activate(GraphQLConfig config) {

        endpoint = config.graphQLEndpoint();

        log.info("Configured GraphQL Endpoint : {}", endpoint);
    }

    @Override
    public GenericCF getContentFragment(String cfPath) {

        log.info("Fetching Content Fragment : {}", cfPath);

        GenericCF cf = new GenericCF();

        return cf;
    }
}