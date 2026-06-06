package com.bookstore.core.servlets;

import com.bookstore.core.service.DateSendConfig;
import com.bookstore.core.service.SendDateService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import org.json.*;
import javax.servlet.Servlet;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;


@Component(service = Servlet.class)

@SlingServletPaths("/bin/sendData")
public class SendDataServlet extends SlingAllMethodsServlet {

   @Reference
    private SendDateService sendDateService;

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {

        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        JSONObject jsonPayload = new JSONObject();
        jsonPayload.put("StartDate",startDate);
        jsonPayload.put("EndDate",endDate);

        URL url = new URL(sendDateService.getApiURl());

        HttpURLConnection httpURLConnection =
                (HttpURLConnection) url.openConnection();

        httpURLConnection.setRequestMethod("POST");
        httpURLConnection.setDoOutput(true);
        httpURLConnection.setRequestProperty("Content-Type", "application/json");


        try (OutputStream os = httpURLConnection.getOutputStream()) {
            os.write(jsonPayload.toString().getBytes());
        }

        response.setContentType("application/json");
        response.getWriter().write(jsonPayload.toString());

    }
}