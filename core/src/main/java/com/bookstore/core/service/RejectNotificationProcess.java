//package com.bookstore.core.service;
//
//import com.adobe.granite.workflow.WorkflowException;
//import com.adobe.granite.workflow.WorkflowSession;
//import com.adobe.granite.workflow.exec.WorkItem;
//import com.adobe.granite.workflow.exec.WorkflowProcess;
//import com.adobe.granite.workflow.metadata.MetaDataMap;
//
//import org.osgi.service.component.annotations.Component;
//import org.osgi.service.component.annotations.Reference;
//
//@Component(
//        service = WorkflowProcess.class,
//        property = {"process.label=Send Reject Email Notification"}
//)
//public class RejectNotificationProcess implements WorkflowProcess {
//
//
////    @Reference
////    private EmailService emailService;
////
////    @Override
////    public void execute(WorkItem item, WorkflowSession session, MetaDataMap args) throws WorkflowException {
////
////        try {
////
////            String payloadPath = item.getWorkflowData().getPayload().toString();
////
////            String authorEmail = "gangapavithrapavithra@gmail.com";
////
////            String subject = "Page Rejected";
////
////            String body = "Your page " + payloadPath + " was rejected. Please update and resubmit.";
////
////           // emailService.sendEmail(authorEmail, subject, body);
////
////        } catch (Exception e) {
////          System.out.println("error encountered");
////        }
////    }
//}