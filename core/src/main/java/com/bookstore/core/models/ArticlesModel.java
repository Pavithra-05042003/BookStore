package com.bookstore.core.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ArticlesModel {

    @Getter
    @ValueMapValue
    private String author;

    @Getter
    @ValueMapValue
    private String price;

    @Getter
    @ValueMapValue
    private String publishedDate;

}