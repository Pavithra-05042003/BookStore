package com.bookstore.core.schedulers;

import org.apache.sling.commons.scheduler.Scheduler;
import org.apache.sling.event.jobs.JobManager;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

@Component(service = Runnable.class, immediate = true)
public class WeeklyReportScheduler implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(WeeklyReportScheduler.class);

    @Reference
    private Scheduler scheduler;

    @Reference
    private JobManager jobManager;

    private static final String JOB_TOPIC = "com/bookstore/site/report";
    private static final String SCHEDULER_NAME = "weeklyReportScheduler";

    @Override
    public void run() {
        log.info("Inside scheduler - triggering job every 30 seconds");

        try {
            Map<String, Object> props = new HashMap<>();
            props.put("job.topic", JOB_TOPIC);

            jobManager.addJob(JOB_TOPIC, props);
            log.info("Job [{}] submitted to JobManager", JOB_TOPIC);

        } catch (Exception e) {
            log.error("Error submitting job", e);
        }
    }

    @Activate
    protected void activate() {
        try {
            scheduler.schedule(this, scheduler.EXPR("0 0 0 ? * MON"));
            log.info("Scheduler [{}] activated to run every 30 seconds", SCHEDULER_NAME);
        } catch (Exception e) {
            log.error("Error scheduling [{}]", SCHEDULER_NAME, e);
        }
    }

    @Deactivate
    protected void deactivate() {
        try {
            scheduler.unschedule(SCHEDULER_NAME);
            log.info("Scheduler [{}] unscheduled", SCHEDULER_NAME);
        } catch (Exception e) {
            log.error("Error unscheduling [{}]", SCHEDULER_NAME, e);
        }
    }
}
