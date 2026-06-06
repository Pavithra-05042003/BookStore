package com.bookstore.core.service;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "Old Packages Purge Schedular")

public @interface PackageCleanerConfig {
    String DEFAULT_SCHEDULER_EXPRESSION = "0 0 16 ? * SUN *";

    boolean DEFAULT_SCHEDULER_CONCURRENT = false;

    @AttributeDefinition(name = "Enabled", type = AttributeType.BOOLEAN)
    boolean enabled() default true;

    @AttributeDefinition(name = "Cron expression ",  type = AttributeType.STRING)
    String schedulerExpression() default DEFAULT_SCHEDULER_EXPRESSION;

    @AttributeDefinition(name = "package paths",  type = AttributeType.STRING)
    String[] packagesPaths() default {"my_packages"};

    @AttributeDefinition(
            name = "Delete Packages Older Than Days")
    int deletePackagesOlderThanDays() default 0;

    @AttributeDefinition(
            name = "Delete Packages Older Than Hours")
    int deletePackagesOlderThanHours() default 0;
}