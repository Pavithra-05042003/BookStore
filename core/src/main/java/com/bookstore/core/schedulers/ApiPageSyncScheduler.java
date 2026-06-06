package com.bookstore.core.schedulers;




import com.bookstore.core.service.ProductSchedulerConfiguration;
import org.apache.sling.commons.scheduler.ScheduleOptions;
import org.apache.sling.commons.scheduler.Scheduler;
import org.apache.sling.event.jobs.JobManager;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;


@Component(service = Runnable.class, immediate = true)
@Designate(ocd = ProductSchedulerConfiguration.class)
public class ApiPageSyncScheduler implements Runnable {

    private static final Logger LOG = LoggerFactory.getLogger(ApiPageSyncScheduler.class);

    @Reference
    private Scheduler scheduler;

    @Reference
    private JobManager jobManager;

    private String parentPath;
    private String templatePath;
    private String cronExpression;
    private String api;
    private final String jobName = "apiPageSyncJob";

    @Activate
    @Modified
    protected void activate(ProductSchedulerConfiguration config) {
        this.parentPath = config.parent_path();
        this.templatePath = config.template_path();
        this.cronExpression = config.scheduler_expression();
        this.api=config.apiURL();
        if(config.enable()){
            scheduler.unschedule(jobName);
            ScheduleOptions options = scheduler.EXPR(cronExpression);
            options.name(jobName);
            options.canRunConcurrently(false);
            scheduler.schedule(this, options);

            LOG.info("Scheduler registered with cron: {} and parentPath: {}", cronExpression, parentPath);
        }

       else{
           scheduler.unschedule(jobName);
        }
    }



    @Override
    public void run() {
        Map<String, Object> props = new HashMap<>();
        props.put("parentPath", parentPath);
        props.put("templatePath", templatePath);
        props.put("apiurl",api);
        jobManager.addJob("com/bookstore/jobs/apiPageSync", props);
        LOG.info("Job scheduled for API Page Sync");
    }
}