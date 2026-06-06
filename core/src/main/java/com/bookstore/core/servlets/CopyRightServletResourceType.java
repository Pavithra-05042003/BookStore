package com.bookstore.core.servlets;


import javax.json.Json;
import javax.json.JsonObjectBuilder;
import javax.servlet.Servlet;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;

import javax.servlet.ServletException;
import java.io.IOException;

@Component(service = Servlet.class)
@SlingServletResourceTypes(
        extensions = "json",
        methods = {"GET","POST"},
        resourceTypes = "demo/components/copy-rights")
public class CopyRightServletResourceType extends SlingAllMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        Resource resource=request.getResource();
        ValueMap props=resource.getValueMap();

        String componentText = props.get("componentText",String.class);
        String copyrightText = props.get("copyrightText",String.class);

        JsonObjectBuilder nodeProps = Json.createObjectBuilder();
        nodeProps.add("componentText", componentText);
        nodeProps.add("copyrightText", copyrightText);


        response.getWriter().write(nodeProps.build().toString());
    }
}
