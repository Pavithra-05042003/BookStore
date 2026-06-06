package com.bookstore.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.*;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.List;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class CarouselV1Model {

    @ChildResource(name = "items")
    private List<CarouselItem> items;

    public List<CarouselItem> getItems() {
        return items;
    }

    @Model(adaptables = Resource.class)
    public static class CarouselItem {

        @ValueMapValue
        private String title;

        @ValueMapValue
        private String image;

        @ValueMapValue
        private String buttonText;

        @ValueMapValue
        private String buttonLink;

        public String getTitle() {
            return title;
        }

        public String getImage() {
            return image;
        }

        public String getButtonText() {
            return buttonText;
        }

        public String getButtonLink() {
            return buttonLink;
        }
    }
}