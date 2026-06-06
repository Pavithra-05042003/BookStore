 package com.bookstore.core.workflow;

import com.adobe.granite.security.user.UserProperties;
import com.adobe.granite.security.user.UserPropertiesManager;
import com.bookstore.core.constants.WorkflowConstants;
import com.bookstore.core.service.NPUtilService;
import com.day.cq.mailer.MessageGateway;
import com.day.cq.mailer.MessageGatewayService;
import com.day.cq.workflow.WorkflowException;
import com.day.cq.workflow.WorkflowSession;
import com.day.cq.workflow.exec.HistoryItem;
import com.day.cq.workflow.exec.WorkItem;
import com.day.cq.workflow.exec.WorkflowProcess;
import com.day.cq.workflow.metadata.MetaDataMap;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.SimpleEmail;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.jcr.RepositoryException;
import java.util.List;

@Component(service = WorkflowProcess.class,
        property = {"process.label=BookStore Approval Mail Process"
        }
)

public class EmailServiceImpl implements WorkflowProcess {
    private static final Logger LOG = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Reference
    private MessageGatewayService messageGatewayService;

    @Reference
    private NPUtilService npUtilService;

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap) throws WorkflowException {

        ResourceResolver resourceResolver = null;

        try {
            LOG.info("========== EMAIL WORKFLOW STARTED ==========");

            final String payloadPath = getPayloadPath(workItem);

            LOG.info("Workflow Payload Path : {}", payloadPath);
            resourceResolver = npUtilService.getResourceResolver();

            LOG.info("Service ResourceResolver obtained successfully");

            final String userEmail = getUserEmail(resourceResolver, payloadPath);

            LOG.info("User Email Retrieved : {}", userEmail);

            final String workflowComment = getWorkflowComment(workItem, workflowSession);

            LOG.info("Workflow Comment Retrieved : {}", workflowComment);

            sendApprovalMail(userEmail, workflowComment);

            LOG.info("Approval Mail Sent Successfully");

            LOG.info("========== EMAIL WORKFLOW COMPLETED ==========");

        } catch (RepositoryException exception) {

            LOG.error("Error while processing approval mail workflow", exception);

            throw new WorkflowException(exception);

        } finally {
                closeResolver(resourceResolver);
        }
    }

    //Palod method
    private String getPayloadPath(WorkItem workItem) throws WorkflowException {

        String payloadPath = workItem.getWorkflowData().getPayload().toString();

        if (StringUtils.isBlank(payloadPath)) {
            throw new WorkflowException("Workflow payload path is empty");
        }
        return payloadPath;
    }

    private String getUserEmail(ResourceResolver resolver, String payloadPath) throws WorkflowException, RepositoryException {

        LOG.info("Reading payload resource");
        Resource resource = resolver.getResource(payloadPath);

        if (resource == null) {
            throw new WorkflowException("Unable to find payload resource : " + payloadPath);
        }

        LOG.info("Payload Resource Found");

        ValueMap valueMap = resource.getValueMap();

        // Read cq:lastModifiedBy
        String userId = valueMap.get("cq:lastModifiedBy", String.class);

        LOG.info("cq:lastModifiedBy : {}", userId);

        if (StringUtils.isBlank(userId)) {
            userId = valueMap.get("jcr:lastModifiedBy", String.class);

            LOG.info("Fallback jcr:lastModifiedBy : {}", userId);
        }

        if (StringUtils.isBlank(userId)) {
            throw new WorkflowException("cq:lastModifiedBy and jcr:lastModifiedBy are missing");
        }

        LOG.info("Last Modified User : {}", userId);

        // Get UserPropertiesManager
        UserPropertiesManager userPropertiesManager = resolver.adaptTo(UserPropertiesManager.class);

        if (userPropertiesManager == null) {

            throw new WorkflowException("Unable to adapt UserPropertiesManager");
        }

        LOG.info("UserPropertiesManager Adapted Successfully");

        // Get User Profile
        UserProperties userProperties = userPropertiesManager.getUserProperties(userId, "profile");

        if (userProperties == null) {

            throw new WorkflowException("User profile not found for : " + userId);
        }

        LOG.info("User Profile Retrieved");

        // Get Email
        String email = userProperties.getProperty("email");

        LOG.info("Retrieved User Email : {}", email);

        if (StringUtils.isBlank(email)) {

            throw new WorkflowException("Email not configured for user : " + userId);
        }

        return email;
    }

    private String getWorkflowComment(WorkItem workItem, WorkflowSession workflowSession) {

        try {

            LOG.info("Reading Workflow History");

            List<HistoryItem> historyItems = workflowSession.getHistory(workItem.getWorkflow());

            LOG.info("Total Workflow History Items : {}", historyItems.size());

            for (int index = historyItems.size() - 1; index >= 0; index--) {

                HistoryItem item = historyItems.get(index);

                LOG.info("History Action : {}", item.getAction());

                LOG.info("History Comment : {}", item.getComment());

                if (StringUtils.isNotBlank(item.getComment())) {
                    return item.getComment();
                }
            }

        } catch (WorkflowException exception) {

            LOG.error("Unable to retrieve workflow comment", exception);
        }

        return "No reviewer comment provided";
    }

    private void sendApprovalMail(String userEmail, String workflowComment) throws WorkflowException {

        try {

            LOG.info("Preparing Email");

            MessageGateway<SimpleEmail> gateway = messageGatewayService.getGateway(SimpleEmail.class);

            if (gateway == null) {

                throw new WorkflowException("Unable to retrieve MessageGateway");
            }

            LOG.info("MessageGateway Retrieved");

            SimpleEmail email = new SimpleEmail();

            email.setSubject(WorkflowConstants.MAIL_SUBJECT);

            String mailBody = WorkflowConstants.MAIL_BODY + "\n\nReviewer Comment : " + workflowComment;

            LOG.info("Mail Body : {}", mailBody);

            email.setMsg(mailBody);

            email.setFrom(WorkflowConstants.FROM_MAIL);

            email.addTo(userEmail);

            LOG.info("Sending Email To : {}", userEmail);

            gateway.send(email);

            LOG.info("Email Sent Successfully");

        } catch (EmailException exception) {

            LOG.error("EmailException occurred", exception);

            throw new WorkflowException("Failed to send approval email", exception);
        }
    }

    private void closeResolver(ResourceResolver resolver) {
        if (resolver != null && resolver.isLive()) {
            resolver.close();
            LOG.info("ResourceResolver Closed");
        }
    }
}

