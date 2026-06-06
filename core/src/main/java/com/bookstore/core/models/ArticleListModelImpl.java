package com.bookstore.core.models;

import com.bookstore.core.service.ArticleListService;
import com.day.cq.commons.jcr.JcrConstants;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;

import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Model(
        adaptables = Resource.class,
        adapters = ArticleListModel.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ArticleListModelImpl implements ArticleListModel {

    private static final Logger LOG =
            LoggerFactory.getLogger(ArticleListModelImpl.class);

    private static final String PROP_TITLE = "title";
    private static final String PROP_DESCRIPTION = "description";
    private static final String PROP_IMAGE = "image";
    private static final String PROP_TAGS = "cq:tags";

    private static final String DATA_MASTER_PATH =
            JcrConstants.JCR_CONTENT + "/data/master";

    private static final String METADATA_PATH =
            JcrConstants.JCR_CONTENT + "/metadata";

    @Self
    private Resource resource;

    @OSGiService
    private ArticleListService articleListService;

    @ValueMapValue
    private String articleTag1;

    @ValueMapValue
    private String articleTag2;

    @ValueMapValue
    private String articleTag3;

    @ValueMapValue
    private String articleTag4;

    private final List<ArticleBean> articles =
            new ArrayList<>();


    @PostConstruct
    protected void init() {

        LOG.info("========== ARTICLE LIST MODEL STARTED ==========");

        try {

            if (resource == null) {

                LOG.info("Resource is NULL");
                return;
            }

            if (articleListService == null) {

                LOG.info("ArticleListService is NULL");
                return;
            }

            String cfRootPath =
                    articleListService.getCfRootPath();

            LOG.info("Configured CF Root Path : {}",
                    cfRootPath);

            ResourceResolver resolver =
                    resource.getResourceResolver();

            Resource rootResource =
                    resolver.getResource(cfRootPath);

            if (rootResource == null) {

                LOG.info("CF Root Resource NOT FOUND");
                return;
            }

            LOG.info("CF Root Resource FOUND : {}",
                    rootResource.getPath());

            Iterator<Resource> fragments =
                    rootResource.listChildren();

            while (fragments.hasNext()) {

                Resource cfResource =
                        fragments.next();

                LOG.info("--------------------------------");

                LOG.info("Processing CF : {}",
                        cfResource.getPath());

                /*
                  Skip jcr:content
                 */

                if (JcrConstants.JCR_CONTENT.equals(
                        cfResource.getName())) {

                    LOG.info("Skipping jcr:content node");
                    continue;
                }

                Resource dataResource =
                        cfResource.getChild(DATA_MASTER_PATH);

                if (dataResource == null) {

                    LOG.info("data/master node NOT FOUND");
                    continue;
                }

                LOG.info("data/master FOUND");

                Resource metadataResource =
                        cfResource.getChild(METADATA_PATH);

                String title =
                        dataResource.getValueMap()
                                .get(PROP_TITLE, "");

                String description =
                        dataResource.getValueMap()
                                .get(PROP_DESCRIPTION, "");

                String image =
                        dataResource.getValueMap()
                                .get(PROP_IMAGE, "");

                LOG.info("Title : {}", title);

                LOG.info("Image : {}", image);


                String finalTag = "";

                if (metadataResource != null) {

                    String[] tags =
                            metadataResource.getValueMap()
                                    .get(PROP_TAGS,
                                            String[].class);

                    if (tags != null) {

                        LOG.info("Total Tags Found : {}",
                                tags.length);

                        for (String tag : tags) {

                            LOG.info("Checking Tag : {}", tag);

                            if (tag != null && tag.contains("/article-")) {

                                finalTag = tag.substring(tag.lastIndexOf("/") + 1).trim().toLowerCase();

                                LOG.info("Matched Article Tag : {}", finalTag);

                                break;
                            }
                        }
                    }
                }

                LOG.info("Final Tag Assigned : {}", finalTag);

                ArticleBean articleBean = new ArticleBean(title, description, image, finalTag);

                articles.add(articleBean);

                LOG.info("Article Added Successfully : {}",
                        title);
            }

            LOG.info("========== TOTAL ARTICLES : {} ==========", articles.size());

        } catch (Exception e) {
            LOG.info("Exception occurred while loading articles");
            LOG.info(e.getMessage());
        }
    }

    @Override
    public List<ArticleBean> getArticles() {
        LOG.info("Returning Articles List");
        return articles;
    }

    public String getArticleTag1() {
        return articleTag1;
    }

    public String getArticleTag2() {
        return articleTag2;
    }

    public String getArticleTag3() {
        return articleTag3;}
    public String getArticleTag4() {
        return articleTag4;
    }
}