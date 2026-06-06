package com.bookstore.core.schedulers;

import com.bookstore.core.service.FetchApiData;
import com.bookstore.core.service.NPUtilService;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.day.cq.wcm.api.PageManagerFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.apache.sling.api.resource.*;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.json.JSONArray;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
        service = JobConsumer.class,
        property = {
                JobConsumer.PROPERTY_TOPICS + "=com/bookstore/jobs/apiPageSync"
        }
)
public class ApiPageSyncJobConsumer implements JobConsumer {

    private static final Logger LOG = LoggerFactory.getLogger(ApiPageSyncJobConsumer.class);

    @Reference
    private NPUtilService npUtilService;

    @Reference
    private FetchApiData fetchApiData;

    @Override
    public JobResult process(Job job) {
        String parentPath = job.getProperty("parentPath", String.class);
        String templatePath = job.getProperty("templatePath", String.class);
        String api = job.getProperty("apiurl", String.class);


        try (ResourceResolver resolver = npUtilService.getResourceResolver()) {
            PageManager pageManager = resolver.adaptTo(PageManager.class);

            try (CloseableHttpClient client = HttpClients.createDefault()) {
                HttpGet request = new HttpGet(api);
                try (CloseableHttpResponse response = client.execute(request)) {
                    String json = EntityUtils.toString(response.getEntity());
                    ObjectMapper mapper = new ObjectMapper();
                    JsonNode jsonNode = mapper.readTree(json);

                    if (jsonNode.isArray()) {
                        for (JsonNode node : jsonNode) {
                            int id = node.get("id").asInt();
                            String title = node.get("title").asText();

                            String pageName = String.valueOf(id);
                            String pagePath = parentPath + "/" + pageName;

                            Resource exitsingResource = resolver.getResource(pagePath);
                            if (exitsingResource != null) {
                                continue;
                            }
                            pageManager.create(parentPath, pageName, templatePath, title, true);
                            resolver.commit();

                        }
                    }
                }
            }

            return JobResult.OK;
        } catch (Exception e) {
            LOG.error("Error fetching API data", e);
            return JobResult.FAILED;
        }

    }

}