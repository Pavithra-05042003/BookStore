package com.bookstore.core.listeners;

import com.bookstore.core.service.NPUtilService;

import com.day.cq.replication.ReplicationAction;
import com.day.cq.replication.ReplicationActionType;

import com.day.cq.workflow.WorkflowException;
import com.day.cq.workflow.WorkflowService;
import com.day.cq.workflow.WorkflowSession;
import com.day.cq.workflow.exec.WorkflowData;
import com.day.cq.workflow.model.WorkflowModel;

import org.apache.sling.api.resource.ResourceResolver;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import org.osgi.service.event.Event;
import org.osgi.service.event.EventHandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;

@Component(
        service = EventHandler.class,
        property = {
                "event.topics=com/day/cq/replication"
        }
)
public class PageActivationEventHandler
        implements EventHandler {

    private static final Logger log = LoggerFactory.getLogger(PageActivationEventHandler.class);

    @Reference
    private NPUtilService npUtilService;

    @Reference
    private WorkflowService workflowService;

    @Override
    public void handleEvent(Event event) {

        try {

            ReplicationAction replicationAction = ReplicationAction.fromEvent(event);

            if (replicationAction == null) {

                log.info("Replication Action is null");
                return;
            }

            ReplicationActionType actionType = replicationAction.getType();

            if (!ReplicationActionType.ACTIVATE.equals(actionType)) {

                return;
            }

            String path = replicationAction.getPath();

            log.info("Activated Page Path : {}", path);

            if (!path.startsWith("/content/bookstore")) {

                log.info("Path not under bookstore");
                return;
            }

            try (ResourceResolver resolver = npUtilService.getResourceResolver()) {

                Session session = resolver.adaptTo(Session.class);

                WorkflowSession workflowSession = workflowService.getWorkflowSession(session);

                if (workflowSession == null) {
                    log.info("WorkflowSession is null");
                    return;
                }

                WorkflowModel workflowModel = workflowSession.getModel("/var/workflow/models/pageactivationwfm");

                if (workflowModel == null) {

                    log.info("Workflow Model not found");
                    return;
                }

                WorkflowData workflowData = workflowSession.newWorkflowData("JCR_PATH", path);

                workflowSession.startWorkflow(workflowModel, workflowData);

                log.info("Workflow Started Successfully for : {}", path);
            }

        } catch (WorkflowException e) {
            log.error("Error while starting workflow", e);
        }
    }
}