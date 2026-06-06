package com.bookstore.core.servlets;

import com.bookstore.core.service.NPUtilService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;

@Component(service = Servlet.class)
@SlingServletPaths("/bin/demo/recent-article")
//@SlingServletResourceTypes(
//        extensions = {"json", "xml"},
//        selectors = {"recent","feature", "popular"},
//        methods = {"GET", "POST"},
//        resourceTypes = "newsportel/service/recent-article")
public class RecentArticle extends SlingAllMethodsServlet {

    private static final Logger LOG = LoggerFactory.getLogger(RecentArticle.class);

    @Reference
    NPUtilService npUtilService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws ServletException, IOException {
        ResourceResolver resolver = npUtilService.getResourceResolver();
        LOG.info("userID Login: {}",resolver.getUserID());


        response.getWriter().write("Message from do get method");
    }

    @Override
    protected void doPost( SlingHttpServletRequest request, SlingHttpServletResponse response) throws ServletException, IOException {
        response.getWriter().write("Message from doPost method");
    }
}