package com.bookstore.core.workflow;

import com.bookstore.core.constants.WorkflowConstants;

import com.day.cq.workflow.WorkflowException;
import com.day.cq.workflow.WorkflowSession;

import com.day.cq.workflow.exec.WorkItem;
import com.day.cq.workflow.exec.WorkflowProcess;

import com.day.cq.workflow.metadata.MetaDataMap;

import org.osgi.service.component.annotations.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = WorkflowProcess.class,
        property = {
                "process.label=Locale Extraction Process"
        }
)
public class LocaleExtractionProcess implements WorkflowProcess {

    private static final Logger LOG =
            LoggerFactory.getLogger(LocaleExtractionProcess.class);

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap) throws WorkflowException {

        String payloadPath =
                workItem.getWorkflowData().getPayload().toString();

        String locale = "default";

        if (payloadPath.startsWith(WorkflowConstants.US_PATH)) {

            locale = WorkflowConstants.US_LOCALE;

        } else if (payloadPath.startsWith(
                WorkflowConstants.IN_PATH)) {

            locale = WorkflowConstants.IN_LOCALE;

        } else if (payloadPath.startsWith(
                WorkflowConstants.CN_PATH)) {

            locale = WorkflowConstants.CN_LOCALE;
        }

        workItem.getWorkflowData().getMetaDataMap().put(WorkflowConstants.LOCALE_KEY,locale);

        LOG.info("Locale stored : {}", locale);
    }
}