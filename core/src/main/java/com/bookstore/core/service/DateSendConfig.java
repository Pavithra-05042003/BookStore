package com.bookstore.core.service;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name="Url config")
public @interface DateSendConfig {

    @AttributeDefinition(name= "external API Uril")
    String apiPath() default "https://webhook.site/21dbef1b-a9ef-4827-a8b7-eb5dc0b11d20";

}
