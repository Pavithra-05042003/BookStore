//package com.bookstore.core.schedulers;
//
//import com.bookstore.core.service.NPUtilService;
//import com.day.cq.replication.ReplicationActionType;
//import com.day.cq.replication.Replicator;
//import com.day.cq.search.PredicateGroup;
//import com.day.cq.search.Query;
//import com.day.cq.search.QueryBuilder;
//import com.day.cq.search.result.Hit;
//import com.day.cq.search.result.SearchResult;
//import org.apache.sling.api.resource.Resource;
//import org.apache.sling.api.resource.ResourceResolver;
//import org.apache.sling.api.resource.ValueMap;
//import org.apache.sling.event.jobs.Job;
//import org.apache.sling.event.jobs.consumer.JobConsumer;
//import org.osgi.service.component.annotations.Component;
//import org.osgi.service.component.annotations.Reference;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import javax.jcr.Node;
//import javax.jcr.Session;
//import java.util.Calendar;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.Map;
//
//@Component(
//        service = JobConsumer.class,
//        property = {
//                JobConsumer.PROPERTY_TOPICS + "=com/bookstore/site/content-activation",
//                JobConsumer.PROPERTY_TOPICS + "=com/bookstore/site/content-deactivation"
//        }
//)
//public class ContentExpiryJobConsumer implements JobConsumer {
//
//    private static final Logger log = LoggerFactory.getLogger(ContentExpiryJobConsumer.class);
//    private static final String ROOT_PAGE="/content/bookstore/us/en/products";
//
//    @Reference
//    private NPUtilService npUtilService;
//
//    @Reference
//    private Replicator replicator;
//
//    @Override
//    public JobResult process(Job job) {
//
//        String topic = job.getTopic();
//        log.info("Job started for topic: {}", topic);
//
//        try (ResourceResolver resolver = npUtilService.getResourceResolver()) {
//           log.info("resourceResolver working");
//            Session session = resolver.adaptTo(Session.class);
//            QueryBuilder qb = resolver.adaptTo(QueryBuilder.class);
//
//            Map<String, String> predicate = new HashMap<>();
//            predicate.put("path", ROOT_PAGE);
//            predicate.put("type", "cq:Page");
//            Query query = qb.createQuery(PredicateGroup.create(predicate), session);
//            SearchResult result = query.getResult();
//
//            for (Hit hit : result.getHits()) {
//                log.info("loop");
//                String pagePath = hit.getPath();
//                String jcrPagePath=pagePath+"/jcr:content";
//                Resource pageResource=resolver.getResource(jcrPagePath);
//                ValueMap valueMap = pageResource.adaptTo(ValueMap.class);
//                Date expiryDate = valueMap.get("expiryDate", Date.class);
//                Date activationDate = valueMap.get("cq:activationDate", Date.class);
//                if (activationDate != null && expiryDate != null) {
//                    if (activationDate.before(expiryDate)) {
//                        replicator.replicate(session, ReplicationActionType.DEACTIVATE, pagePath);
//                        logAudit(session, pagePath, "Unpublished due to expiry");
//
//                    } else {
//                        replicator.replicate(session, ReplicationActionType.ACTIVATE, pagePath);
//                        logAudit(session, pagePath, "Published due to activation schedule");
//
//                    }
//                }
//
//
//
//                log.info("loop hit");
//                if (topic.equals("com/bookstore/site/content-deactivation")) {
//                    replicator.replicate(session, ReplicationActionType.DEACTIVATE, pagePath);
//                    logAudit(session, pagePath, "Unpublished due to expiry");
//                    log.info("logaudit called successfully");
//                } else {
//                    replicator.replicate(session, ReplicationActionType.ACTIVATE, pagePath);
//                    logAudit(session, pagePath, "Published due to activation schedule");
//                    log.info("logaudit not working");
//                }
//            }
//
//            session.save();
//            log.info("Job completed successfully for topic: {}", topic);
//            return JobResult.OK;
//
//        } catch (Exception e) {
//            log.error("Error while processing job for topic: {}", topic, e);
//            return JobResult.FAILED;
//        }
//    }
//
//    private void logAudit(Session session, String pagePath, String action) {
//        try {
//            log.info("logaudit start");
//            Node auditNode = session.getNode("/var/audit");
//            Node entry = auditNode.addNode(action.replace(" ", "-") + "-" + System.currentTimeMillis());
//            entry.setProperty("pagePath", pagePath);
//            entry.setProperty("action", action);
//            entry.setProperty("timestamp", Calendar.getInstance());
//            log.info("logAudit working");
//        } catch (Exception e) {
//            log.error("Error writing audit log for {}", pagePath, e);
//        }
//    }
//}