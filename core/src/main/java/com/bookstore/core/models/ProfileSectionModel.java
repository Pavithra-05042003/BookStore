package com.bookstore.core.models;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;

import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;

import org.apache.sling.api.resource.Resource;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ProfileSectionModel {

    @Getter
    @ValueMapValue
    @JsonProperty("mainHeading")
    private String heading;

    @Getter
    @ValueMapValue
    private String description;

    @Getter
    @ValueMapValue
    private String readMoreText;
    @Getter
    @ValueMapValue
    private String previousLabel;
    @Getter
    @ValueMapValue
    private String nextLabel;

    @Getter
    @ChildResource
    private ArticlesModel articles;

}