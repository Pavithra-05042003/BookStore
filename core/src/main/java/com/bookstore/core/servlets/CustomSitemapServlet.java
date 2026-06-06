package com.bookstore.core.servlets;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.api.resource.*;

import javax.servlet.Servlet;

import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;

import java.io.IOException;
import java.util.Iterator;

@Component(service = Servlet.class)
@SlingServletPaths("/bin/custom/sitemap")
public class CustomSitemapServlet extends SlingSafeMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {

        ResourceResolver resolver = request.getResourceResolver();
        Resource root = resolver.getResource("/content/bookstore/us/en/articlelanding");

        response.setContentType("application/xml");

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">");

        traversePages(root, xml);

        xml.append("</urlset>");

        response.getWriter().write(xml.toString());
    }

    private void traversePages(Resource resource, StringBuilder xml) {
        if (resource == null) return;

        ValueMap props = resource.getValueMap();

        if ("cq:Page".equals(resource.getResourceType())) {

            String path = resource.getPath();

            if (!path.contains("error") && !props.get("hideInNav", false)) {

                xml.append("<url>");
                xml.append("<loc>localhost:4502").append(path).append(".html</loc>");
                xml.append("</url>");
            }
        }

        for (Resource child : resource.getChildren()) {
            traversePages(child, xml);
        }
    }
}