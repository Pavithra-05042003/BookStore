package com.bookstore.core.service;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "Page Creator Configuration")
public @interface PageCreatorConfiguration {

    @AttributeDefinition(name = "Parent Page Path")
    String parentPath() default "/content/bookstore/us/en/products";

    @AttributeDefinition(name = "Template Path")
    String templatePath() default "/conf/bookstore/settings/wcm/templates/page-content";

    @AttributeDefinition(name = "DAM Excel File Path")
    String damPath() default "/content/dam/bookstore/excel/Book1.xlsx";
}