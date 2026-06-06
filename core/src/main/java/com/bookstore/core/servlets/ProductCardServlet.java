package com.bookstore.core.servlets;

import com.bookstore.core.config.ProductCardConfig;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

@Component(service = Servlet.class)
@SlingServletPaths({"/bin/cards"})
@Designate(ocd = ProductCardConfig.class)
public class ProductCardServlet extends SlingSafeMethodsServlet {

    private static final Logger LOG = LoggerFactory.getLogger(ProductCardServlet.class);

    private String apiUrl;

    @Activate
    protected void activate(ProductCardConfig productCardConfig) {
        this.apiUrl = productCardConfig.url();
        LOG.info("ProductCardServlet activated with API URL : {}", apiUrl);
    }

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws ServletException, IOException {
        LOG.info("Received request for ProductCardServlet");
        HttpURLConnection connection = null;
        try {
            if (apiUrl == null || apiUrl.isEmpty()) {
                LOG.error("API URL is null or empty");
                response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"error\":\"API URL is not configured\"}");
                return;
            }

            LOG.info("Connecting to external API : {}", apiUrl);
            URL url = new URL(apiUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int statusCode = connection.getResponseCode();

            LOG.info("External API response status code : {}", statusCode);

            BufferedReader reader;
            if (statusCode >= 200 && statusCode < 300) {
                reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));

            } else {
                LOG.error("Failed API response with status code : {}", statusCode);

                reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
            }
            StringBuilder apiResponse = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                apiResponse.append(line);
            }
            reader.close();
            LOG.info("Successfully fetched API response");
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(apiResponse.toString());

        }
                catch (IOException e) {
            LOG.error("IO Exception occurred while fetching API data", e);
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().write("{\"error\":\"Unable to read API response\"}");
        }
        finally {

            if (connection != null) {
                connection.disconnect();
                LOG.info("HTTP connection closed");
            }
        }
    }
}