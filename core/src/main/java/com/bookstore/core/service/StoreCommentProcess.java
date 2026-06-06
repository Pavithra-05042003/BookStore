package com.bookstore.core.service;

import com.bookstore.core.constants.WorkflowConstants;

import com.day.cq.workflow.WorkflowException;
import com.day.cq.workflow.WorkflowSession;

import com.day.cq.workflow.exec.HistoryItem;
import com.day.cq.workflow.exec.WorkItem;
import com.day.cq.workflow.exec.WorkflowProcess;

import com.day.cq.workflow.metadata.MetaDataMap;

import org.osgi.service.component.annotations.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Component(
        service = WorkflowProcess.class,
        property = {
                "process.label=Store Workflow Action And Comment"
        }
)
public class StoreCommentProcess
        implements WorkflowProcess {

    private static final Logger LOG =
            LoggerFactory.getLogger(
                    StoreCommentProcess.class);

    @Override
    public void execute(WorkItem workItem,
                        WorkflowSession workflowSession,
                        MetaDataMap metaDataMap)
            throws WorkflowException {

        try {

            List<HistoryItem> historyItems =
                    workflowSession.getHistory(
                            workItem.getWorkflow());

            String latestComment = "";
            String latestAction = "";

            for (HistoryItem item : historyItems) {

                if (item.getComment() != null) {

                    latestComment =
                            item.getComment();
                }

                if (item.getAction() != null) {

                    latestAction =
                            item.getAction();
                }
            }

            LOG.info("Workflow Action : {}",
                    latestAction);

            LOG.info("Workflow Comment : {}",
                    latestComment);


            workItem.getWorkflowData()
                    .getMetaDataMap()
                    .put(
                            WorkflowConstants.APPROVAL_COMMENT,
                            latestComment
                    );

            workItem.getWorkflowData()
                    .getMetaDataMap()
                    .put(
                            WorkflowConstants.WORKFLOW_ACTION,
                            latestAction
                    );

        } catch (Exception e) {

            LOG.error("Error storing workflow action/comment",
                    e);

            throw new WorkflowException(e);
        }
    }
}