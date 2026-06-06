package com.bookstore.core.config;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "Product Cards")
public @interface ProductCardConfig {

    @AttributeDefinition(name="Products url")
    String url();
}
