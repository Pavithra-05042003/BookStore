package com.bookstore.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.*;
import org.apache.sling.models.annotations.injectorspecific.*;

import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;
import java.util.stream.Collectors;

@Model(adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class CarouselV2Model {

    // Inject the multifield child resources
    @Inject
    @Named("items") // <-- must match the multifield node name in dialog XML
    private List<Resource> items;

    public List<Item> getItems() {
        if (items == null) {
            return List.of();
        }
        return items.stream()
                .map(res -> res.adaptTo(Item.class))
                .collect(Collectors.toList());
    }

    @Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
    public static class Item {
        @Inject @Named("title") private String title;
        @Inject @Named("image") private String image;
        @Inject @Named("buttonText") private String buttonText;
        @Inject @Named("buttonLink") private String buttonLink;

        public String getTitle() { return title; }
        public String getImage() { return image; }
        public String getButtonText() { return buttonText; }
        public String getButtonLink() { return buttonLink; }
    }
}

