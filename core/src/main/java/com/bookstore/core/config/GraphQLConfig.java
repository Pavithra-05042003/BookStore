package com.bookstore.core.config;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
        name = "GraphQL Configuration")
public @interface GraphQLConfig {

    @AttributeDefinition(
            name = "GraphQL Endpoint",
            description = "AEM GraphQL Endpoint URL")
    String graphQLEndpoint();
}