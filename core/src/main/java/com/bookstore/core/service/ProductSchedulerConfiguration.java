package com.bookstore.core.service;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition
public @interface ProductSchedulerConfiguration {
    
    @AttributeDefinition(name = "Cron Expression")
    String scheduler_expression() default "0 0/5 * * * ?";

    @AttributeDefinition(name = "Parent Path", description = "Parent path under which pages will be created/updated")
    String parent_path() default  "/content/bookstore/us/en/posts";

    @AttributeDefinition(name = "Template Path", description = "Template path used for creating pages")
    String template_path() default "/conf/bookstore/settings/wcm/templates/page-content";

    @AttributeDefinition
    public boolean enable() default  true;

    @AttributeDefinition
    public String apiURL() default "";
}
