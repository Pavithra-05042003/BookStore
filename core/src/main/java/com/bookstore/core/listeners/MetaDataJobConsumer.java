package com.bookstore.core.listeners;

import com.day.cq.tagging.Tag;
import com.day.cq.tagging.TagManager;
import org.apache.sling.api.resource.*;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@Component(
        service = JobConsumer.class,
        property = {
                JobConsumer.PROPERTY_TOPICS + "=" + "com/example/publish/validation"
        }
)
public class MetaDataJobConsumer implements JobConsumer {

    private static final Logger log = LoggerFactory.getLogger(MetaDataJobConsumer.class);

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public JobResult process(Job job) {
        String path = (String) job.getProperty("path");
        log.info("Processing publish validation for {}", path);

        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, "validationService");

        try (ResourceResolver resolver = resolverFactory.getServiceResourceResolver(authInfo)) {
            Resource pageRes = resolver.getResource(path + "/jcr:content");
            if (pageRes != null) {
                ValueMap props = pageRes.getValueMap();

                boolean hasCanonicalUrl = props.containsKey("cq:canonicalUrl");
                boolean hasRobotsTag = props.containsKey("cq:robotsTags");
                boolean hasTags = props.containsKey("cq:tags");

                if (!hasCanonicalUrl || !hasRobotsTag || !hasTags) {
                    log.warn("Page {} missing metadata. cq:canonicalUrl={}, cq:robotsTags={}, cq:tags={}",
                            path, hasCanonicalUrl, hasRobotsTag, hasTags);

                    autoEnrich(pageRes, path, resolver);
                    resolver.commit();

                    notifyStakeholders(path, hasCanonicalUrl, hasRobotsTag, hasTags);
                } else {
                    log.info("Page {} passed metadata validation", path);
                }
            }
        } catch (Exception e) {
            log.error("Error validating {}", path, e);
            return JobResult.FAILED;
        }
        return JobResult.OK;
    }

    private void autoEnrich(Resource pageRes, String path, ResourceResolver resolver) {
        ModifiableValueMap mvm = pageRes.adaptTo(ModifiableValueMap.class);
        if (mvm != null) {

            if (!mvm.containsKey("cq:tags")) {
                String randomTag = getRandomWorkflowTag(resolver);
                if (randomTag != null) {
                    mvm.put("cq:tags", new String[]{randomTag});
                    log.info("Auto-tagged page with random workflow tag: {}", randomTag);
                } else {
                    mvm.put("cq:tags", new String[]{"default:untagged"});
                    log.info("Auto-tagged page with default taxonomy");
                }
            }


            if (!mvm.containsKey("cq:canonicalUrl")) {
                String canonicalUrl = deriveCanonicalUrl(path);
                mvm.put("cq:canonicalUrl", canonicalUrl);
                log.info("Auto-added canonical URL: {}", canonicalUrl);
            }

            // Auto-add robotsTags if missing
            if (!mvm.containsKey("cq:robotsTags")) {
                mvm.put("cq:robotsTags", "index");
                log.info("Auto-added default robotsTags");
            }
        }
    }

    private String deriveCanonicalUrl(String path) {
        // Example: strip /content and prepend domain
        String cleanPath = path.replaceFirst("^/content", "");
        return "https://www.bookstore.com" + cleanPath;
    }

    private void notifyStakeholders(String path, boolean canonical, boolean robotTag, boolean tags) {
        log.info("Notification: {} missing fields - cq:canonicalUrl={}, cq:robotsTags={}, cq:tags={}",
                path, canonical, robotTag, tags);
        // Extend with MailService, Slack webhook, etc.
    }

    private String getRandomWorkflowTag(ResourceResolver resolver) {
        TagManager tagManager = resolver.adaptTo(TagManager.class);
        if (tagManager != null) {
            Tag rootTag = tagManager.resolve("/content/cq:tags/workflow");
            if (rootTag != null) {
                Iterator<Tag> subtags = rootTag.listChildren();
                List<Tag> tagList = new ArrayList<>();
                while (subtags.hasNext()) {
                    tagList.add(subtags.next());
                }
                if (!tagList.isEmpty()) {
                    Tag randomTag = tagList.get(new Random().nextInt(tagList.size()));
                    return randomTag.getPath();
                }
            }
        }
        return null;
    }
}