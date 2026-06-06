package com.bookstore.core.schedulers;

import com.bookstore.core.service.NPUtilService;
import com.day.cq.dam.api.AssetManager;
import org.apache.sling.api.resource.*;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component(
        service = JobConsumer.class,
        property = {
                JobConsumer.PROPERTY_TOPICS + "=com/bookstore/site/report"
        }
)
public class WeeklyJobConsumer implements JobConsumer {

    private static final Logger log = LoggerFactory.getLogger(WeeklyJobConsumer.class);

    private static final String PAGE_ROOT = "/content/bookstore";
    private static final String DAM_ROOT = "/content/dam/bookstore";
    private static final String REPORT_PATH = "/content/dam/bookstore/reports";

    @Reference
    private NPUtilService service;

    @Override
    public JobResult process(Job job) {

        log.info("Weekly Job Started");

        try (ResourceResolver resolver = service.getResourceResolver()) {

            if (resolver == null) {
                log.error("ResourceResolver is NULL");
                return JobResult.FAILED;
            }

            int pageCount = nodeCount(resolver, PAGE_ROOT, "cq:Page");
            int assetCount = nodeCount(resolver, DAM_ROOT, "dam:Asset");

            int missingTitle = countMissingProperties(resolver, PAGE_ROOT, "jcr:title");
            int missingDesc = countMissingProperties(resolver, PAGE_ROOT, "jcr:description");

            JSONObject report = new JSONObject();
            report.put("date", new Date().toString());
            report.put("totalPages", pageCount);
            report.put("totalAssets", assetCount);
            report.put("missingTitles", missingTitle);
            report.put("missingDescriptions", missingDesc);

            saveReport(resolver, report);

            log.info("Weekly Job Completed Successfully");

            return JobResult.OK;

        } catch (Exception e) {

            log.error("Error while processing report job", e);
            return JobResult.FAILED;
        }
    }

    private int nodeCount(ResourceResolver resolver, String path, String primaryType) {

        int count = 0;

        Resource root = resolver.getResource(path);

        if (root != null) {

            for (Resource child : root.getChildren()) {

                Node node = child.adaptTo(Node.class);

                try {

                    if (node != null && node.isNodeType(primaryType)) {
                        count++;
                    }

                    count += nodeCount(resolver, child.getPath(), primaryType);

                } catch (RepositoryException e) {
                    log.error("Error checking node type", e);
                }
            }
        }

        return count;
    }

    private int countMissingProperties(ResourceResolver resolver, String path, String propertyName) {

        int count = 0;

        Resource root = resolver.getResource(path);

        if (root != null) {

            for (Resource child : root.getChildren()) {

                ValueMap map = child.getValueMap();

                if (!map.containsKey(propertyName)) {
                    count++;
                }

                count += countMissingProperties(resolver, child.getPath(), propertyName);
            }
        }

        return count;
    }

    private void saveReport(ResourceResolver resolver, JSONObject report) throws Exception {

        Resource folder = resolver.getResource(REPORT_PATH);

        if (folder == null) {
            log.error("Report folder does not exist: {}", REPORT_PATH);
            return;
        }

        AssetManager assetManager = resolver.adaptTo(AssetManager.class);

        if (assetManager == null) {
            log.error("AssetManager is NULL");
            return;
        }

        String fileName = "site-report-" +
                new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss").format(new Date()) +
                ".json";

        String assetPath = REPORT_PATH + "/" + fileName;

        String jsonString = report.toString(4);

        InputStream inputStream = new ByteArrayInputStream(
                jsonString.getBytes(StandardCharsets.UTF_8)
        );

        log.info("Creating report asset at {}", assetPath);

        assetManager.createAsset(
                assetPath,
                inputStream,
                "application/json",
                true
        );

        resolver.commit();

        log.info("Report successfully saved in DAM: {}", assetPath);
    }
}