package com.bookstore.core.models;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;

import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.List;

@Model(
        adaptables = {
                Resource.class,
                SlingHttpServletRequest.class
        },
        defaultInjectionStrategy =
                DefaultInjectionStrategy.OPTIONAL
)

public class ArticleDetailsModel {

    private static final Logger LOG =
            LoggerFactory.getLogger(
                    ArticleDetailsModel.class
            );

    private static final String ARTICLE_RESOURCE_TYPE =
            "bookstore/components/article";

    @SlingObject
    private ResourceResolver resourceResolver;

    @ValueMapValue
    private String articlePath;

    @ValueMapValue
    private int articlecount;

    private List<Resource> articles =
            new ArrayList<>();

    @PostConstruct
    protected void init() {

        LOG.info("ArticleDetailsModel init started");

        if (articlePath == null
                || resourceResolver == null) {

            LOG.warn(
                    "articlePath or resourceResolver is null"
            );

            return;
        }

        Resource articleData =
                resourceResolver.getResource(
                        articlePath
                );

        if (articleData == null) {

            LOG.warn(
                    "No resource found at path: {}",
                    articlePath
            );

            return;
        }

        collectArticles(articleData);

        if (articlecount > 0
                && articles.size() > articlecount) {

            articles =
                    new ArrayList<>(
                            articles.subList(
                                    0,
                                    articlecount
                            )
                    );
        }

        LOG.info(
                "Total collected articles: {}",
                articles.size()
        );
    }

    private void collectArticles(
            Resource resource
    ) {

        if (resource == null) {

            return;
        }

        LOG.debug(
                "Checking resource: {}",
                resource.getPath()
        );

        /* =========================
           RESOURCE TYPE CHECK
        ========================= */

        if (resource.isResourceType(
                ARTICLE_RESOURCE_TYPE)) {

            articles.add(resource);

            LOG.debug(
                    "Article added: {}",
                    resource.getPath()
            );
        }

        /* =========================
           RECURSION
        ========================= */

        for (Resource child :
                resource.getChildren()) {

            collectArticles(child);
        }
    }

    public List<Resource> getArticles() {

        return articles;
    }

    public String getArticlePath() {

        return articlePath;
    }

    public int getArticlecount() {

        return articlecount;
    }
}