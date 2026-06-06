package com.bookstore.core.config;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
        name = "Article List Configuration"
)
public @interface ArticleListConfig {

    @AttributeDefinition(
            name = "CF Root Path"
    )

    String cfRootPath()
            default "/content/dam/bookstore/cfpages";
}