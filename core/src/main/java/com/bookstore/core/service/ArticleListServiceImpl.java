package com.bookstore.core.service;

import com.bookstore.core.config.ArticleListConfig;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.metatype.annotations.Designate;

@Component(
        service = ArticleListService.class,
        immediate = true
)

@Designate(ocd = ArticleListConfig.class)

public class ArticleListServiceImpl implements ArticleListService {

    private String cfRootPath;

    @Activate
    protected void activate(ArticleListConfig config) {

        this.cfRootPath = config.cfRootPath();
    }

    @Override
    public String getCfRootPath() {

        return cfRootPath;
    }
}