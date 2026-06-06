package com.bookstore.core.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

import org.apache.sling.models.annotations.injectorspecific.ChildResource;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class NavigationModel {

    @ChildResource
    private List<NavItemModel> navigation;

    @ChildResource
    private ValidationMessagesModel validationMessages;

    public List<NavItemModel> getNavigation() {
        return navigation;
    }

    public ValidationMessagesModel getValidationMessages() {
        return validationMessages;
    }
}