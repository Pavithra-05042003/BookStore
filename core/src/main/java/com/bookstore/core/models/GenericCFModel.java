package com.bookstore.core.models;

import javax.annotation.PostConstruct;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import com.bookstore.core.service.GraphQLService;

import lombok.Getter;

@Getter
@Model(adaptables = Resource.class)
public class GenericCFModel {

    @ValueMapValue
    private String cfPath;

    @OSGiService
    private GraphQLService graphQLService;

    private GenericCF article;

    @PostConstruct
    protected void init() {

        article = graphQLService.getContentFragment(cfPath);
    }
}