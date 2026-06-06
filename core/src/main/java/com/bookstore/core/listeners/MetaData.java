package com.bookstore.core.listeners;

import com.day.cq.replication.ReplicationAction;
import com.day.cq.replication.ReplicationActionType;
import org.apache.sling.event.jobs.JobManager;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
        service = EventHandler.class,
        immediate = true,
        property = {
                EventConstants.EVENT_TOPIC + "=" + ReplicationAction.EVENT_TOPIC
        }
)
public class MetaData implements EventHandler {

    private static final Logger log = LoggerFactory.getLogger(MetaData.class);
    private static final String JOB_TOPIC = "com/example/publish/validation";

    @Reference
    private JobManager jobManager;

    @Override
    public void handleEvent(Event event) {
        ReplicationAction action = ReplicationAction.fromEvent(event);
        if (ReplicationActionType.ACTIVATE.equals(action.getType())) {
            String path = action.getPath();
            if (path.startsWith("/content/bookstore/us/en/products")) {
                log.info("Enqueuing validation job for {}", path);
                jobManager.addJob(JOB_TOPIC, java.util.Collections.singletonMap("path", path));
            }
        }
    }
}