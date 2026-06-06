package com.bookstore.core.workflow;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;

import com.adobe.granite.workflow.exec.ParticipantStepChooser;
import com.adobe.granite.workflow.exec.WorkItem;

import com.adobe.granite.workflow.metadata.MetaDataMap;

import com.bookstore.core.constants.WorkflowConstants;

import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
        service = ParticipantStepChooser.class,
        property = {
                "chooser.label=BookStore Approver Chooser"
        }
)
public class DynamicParticipantStep implements ParticipantStepChooser {

    private static final Logger LOG = LoggerFactory.getLogger(DynamicParticipantStep.class);

    @Override
    public String getParticipant(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap) throws WorkflowException {

        String locale = workItem.getWorkflowData().getMetaDataMap().get(WorkflowConstants.LOCALE_KEY, String.class);

        LOG.info("Retrieved locale : {}", locale);

        if (WorkflowConstants.US_LOCALE.equals(locale)) {

            return WorkflowConstants.US_APPROVER;
        }

        if (WorkflowConstants.IN_LOCALE.equals(locale)) {

            return WorkflowConstants.IN_APPROVER;
        }

        if (WorkflowConstants.CN_LOCALE.equals(locale)) {

            return WorkflowConstants.CN_APPROVER;
        }

        return WorkflowConstants.DEFAULT_APPROVER;
    }
}