package com.bookstore.core.schedulers;

//import org.apache.sling.commons.scheduler.ScheduleOptions;
//import org.apache.sling.commons.scheduler.Scheduler;
//import org.apache.sling.event.jobs.JobManager;
//import org.osgi.service.component.annotations.Activate;
//import org.osgi.service.component.annotations.Component;
//import org.osgi.service.component.annotations.Deactivate;
//import org.osgi.service.component.annotations.Reference;
//import org.osgi.service.metatype.annotations.Designate;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Component(immediate = true, service = Runnable.class)
//@Designate(ocd = ExpirySchedulerConfig.class)
//public class ContentExpiryScheduler implements Runnable {
//
//    @Reference
//    private Scheduler scheduler;
//
//    @Reference
//    private JobManager jobManager;   // ✅ inject JobManager
//
//    @Override
//    public void run() {
//        runJob();
//    }
//
//    @Activate
//    protected void activate(ExpirySchedulerConfig config) {
//        ScheduleOptions options = scheduler.EXPR(config.scheduler_expression());
//        options.name("ContentExpiryJob");
//        options.canRunConcurrently(false);
//
//        scheduler.schedule(this, options);
//    }
//
//    @Deactivate
//    protected void deactivate() {
//        scheduler.unschedule("ContentExpiryJob");
//    }
//
//    private void runJob() {
//        Map<String, Object> props = new HashMap<>();
//        jobManager.addJob("com/bookstore/site/content-deactivation", props);
//        jobManager.addJob("com/bookstore/site/content-activation", props);
//    }
//}