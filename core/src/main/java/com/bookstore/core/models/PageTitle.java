package com.bookstore.core.models;

import com.day.cq.wcm.api.Page;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;
import org.apache.sling.models.annotations.injectorspecific.Self;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;


@Model(adaptables = HttpServletRequest.class)
public class PageTitle {

    @ScriptVariable
    private Page currentPage;
    public String getPageTitle() {

        if (currentPage != null) {
            return currentPage.getTitle(); } else {
            return "No title available"; }
    }
}

