package com.bookstore.core.servlets;

import com.day.crx.JcrConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;

import org.apache.sling.api.servlets.SlingSafeMethodsServlet;

import org.apache.sling.commons.json.JSONObject;
import org.apache.sling.commons.json.JSONArray;

import org.osgi.service.component.annotations.Component;

import javax.servlet.Servlet;

import java.io.IOException;
import java.util.Iterator;
import java.util.Map;

@Component(
        service = Servlet.class,
        property = {
                "sling.servlet.methods=GET",
                "sling.servlet.resourceTypes=cq/Page",
                "sling.servlet.selectors=data",
                "sling.servlet.extensions=json"
        })
public class DynamicDataServlet extends SlingSafeMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {

        try {
            Resource pageResource = request.getResource();

            Resource contentResource = pageResource.getChild(JcrConstants.JCR_CONTENT);

            JSONObject finalJson = new JSONObject();
            if (contentResource != null) {
                Iterator<Resource> children = contentResource.listChildren();

                while (children.hasNext()) {
                    Resource child = children.next();

                    finalJson.put(child.getName(), buildJson(child));
                }
            }
            response.setContentType("application/json");

            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(finalJson.toString(4));

        } catch (Exception e) {
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private JSONObject buildJson(Resource resource) throws Exception {

        JSONObject jsonObject = new JSONObject();

        ValueMap properties = resource.getValueMap();

        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (key.startsWith("jcr:") || key.startsWith("cq:") || key.startsWith("sling:")) {
                continue;
            }

            if (value instanceof String[]) {
                JSONArray jsonArray = new JSONArray();
                for (String item : (String[]) value) {
                    jsonArray.put(item);
                }
                jsonObject.put(key, jsonArray);
            } else {
                jsonObject.put(key, value);
            }
        }

        Iterator<Resource> children = resource.listChildren();

        while (children.hasNext()) {

            Resource child = children.next();

            jsonObject.put(child.getName(), buildJson(child));
        }

        return jsonObject;
    }
}