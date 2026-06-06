package com.bookstore.core.listeners;


import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name="page Activation Config")
public @interface PageActivationConfig {

    @AttributeDefinition(name = "Pages paths")
    String pagesUrl();
}
