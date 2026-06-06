package com.bookstore.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

    @Model(
            adaptables = Resource.class,
            defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
    )
    public class ProductDetailsAddPath  {
        @ValueMapValue
        private String path;

        @ValueMapValue
        private String enableFeature;

        public String getPath() {
            return path;
        }

        public boolean isFeatureEnabled() {
            return "true".equalsIgnoreCase(enableFeature);
        }
    }

