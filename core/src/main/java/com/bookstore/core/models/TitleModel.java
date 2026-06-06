package com.bookstore.core.models;

import com.day.cq.wcm.api.Page;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.*;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;

@Model(
        adaptables = SlingHttpServletRequest.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class TitleModel {

    private static final Logger log = LoggerFactory.getLogger(TitleModel.class);
    @ScriptVariable
    private Page currentPage;

    private String finalTitle;

    @PostConstruct
    protected void init() {

        if (currentPage == null) {
            finalTitle = "No Page Context";
            return;
        }

        String origin = currentPage.getProperties().get("origin", "");
        log.info("the origin :"+origin);

        String destination = currentPage.getProperties().get("destination", "");
        String template = currentPage.getProperties().get("titleTemplate", "{origin} to {destination}");

        finalTitle = template
                .replace("{origin}", origin)
                .replace("{destination}", destination);
    }

    public String getFinalTitle() {
        return finalTitle;
    }
}