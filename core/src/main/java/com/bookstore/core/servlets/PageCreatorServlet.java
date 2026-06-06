package com.bookstore.core.servlets;

import com.bookstore.core.service.PageCreatorService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.io.IOException;
import java.util.List;

@Component(
        service = Servlet.class,
        property = {
                "sling.servlet.paths=/bin/bookstore/create-pages",
                "sling.servlet.methods=GET"
        }
)
public class PageCreatorServlet extends SlingSafeMethodsServlet {

    @Reference
    private PageCreatorService pageCreatorService;


    protected void doGet(SlingHttpServletRequest req, SlingHttpServletResponse resp) throws IOException {

        resp.setContentType("text/plain");

        List<String> messages = pageCreatorService.processExcelAndCreatePages();

        for (String msg : messages) {
            resp.getWriter().write(msg + "\n");
        }
    }
}
