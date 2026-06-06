//package com.bookstore.core.service;
//
//import com.adobe.granite.workflow.WorkflowSession;
//import com.adobe.granite.workflow.exec.WorkItem;
//import com.adobe.granite.workflow.exec.WorkflowData;
//import com.adobe.granite.workflow.metadata.MetaDataMap;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import static org.mockito.Mockito.*;
//
//class RejectNotificationProcessTest {
//
//    private RejectNotificationProcess process;
//    private EmailService emailService;
//
//    @BeforeEach
//    void setUp() {
//        process = new RejectNotificationProcess();
//        emailService = mock(EmailService.class);
//
//        // Inject mock EmailService into process
//        try {
//            var field = RejectNotificationProcess.class.getDeclaredField("emailService");
//            field.setAccessible(true);
//            field.set(process, emailService);
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to inject mock", e);
//        }
//    }
//
//    @Test
//    void testExecuteSendsEmail() throws Exception {
//        // Mock workflow objects
//        WorkItem workItem = mock(WorkItem.class);
//        WorkflowSession session = mock(WorkflowSession.class);
//        MetaDataMap metaDataMap = mock(MetaDataMap.class);
//
//        WorkflowData workflowData = mock(WorkflowData.class);
//        when(workItem.getWorkflowData()).thenReturn(workflowData);
//        when(workflowData.getPayload()).thenReturn("/content/site/page1");
//
//        // Execute process
//        process.execute(workItem, session, metaDataMap);
//
//        // Verify emailService.sendEmail called with expected values
//        verify(emailService, times(1)).sendEmail(
//                eq("gangapavithrapavithra@gmail.com"),
//                eq("Page Rejected"),
//                eq("Your page /content/site/page1 was rejected. Please update and resubmit.")
//        );
//    }
//
//    @Test
//    void testExecuteHandlesExceptionGracefully() throws Exception {
//        WorkItem workItem = mock(WorkItem.class);
//        WorkflowSession session = mock(WorkflowSession.class);
//        MetaDataMap metaDataMap = mock(MetaDataMap.class);
//
//        WorkflowData workflowData = mock(WorkflowData.class);
//        when(workItem.getWorkflowData()).thenReturn(workflowData);
//        when(workflowData.getPayload()).thenReturn("/content/site/page2");
//
//        // Simulate exception in emailService
//        doThrow(new RuntimeException("Email failed"))
//                .when(emailService).sendEmail(anyString(), anyString(), anyString());
//
//        // Execute process (should catch exception internally and not throw)
//        process.execute(workItem, session, metaDataMap);
//
//        // Verify sendEmail was attempted
//        verify(emailService, times(1)).sendEmail(anyString(), anyString(), anyString());
//    }
//}