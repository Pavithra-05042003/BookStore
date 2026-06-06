package com.bookstore.core.schedulers;

import static org.junit.jupiter.api.Assertions.*;

import com.bookstore.core.service.ProductSchedulerConfiguration;
import org.apache.sling.commons.scheduler.ScheduleOptions;
import org.apache.sling.commons.scheduler.Scheduler;
import org.apache.sling.event.jobs.JobManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class ApiPageSyncSchedulerTest {

    private ApiPageSyncScheduler schedulerComponent;
    private Scheduler scheduler;
    private JobManager jobManager;

    @BeforeEach
    void setUp() throws Exception {
        schedulerComponent = new ApiPageSyncScheduler();
        scheduler = mock(Scheduler.class);
        jobManager = mock(JobManager.class);

        // Inject mocks via reflection
        var schedulerField = ApiPageSyncScheduler.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        schedulerField.set(schedulerComponent, scheduler);

        var jobManagerField = ApiPageSyncScheduler.class.getDeclaredField("jobManager");
        jobManagerField.setAccessible(true);
        jobManagerField.set(schedulerComponent, jobManager);
    }

    @Test
    void testActivateWithEnableTrueSchedulesJob() {
        ProductSchedulerConfiguration config = mock(ProductSchedulerConfiguration.class);
        when(config.parent_path()).thenReturn("/content/site");
        when(config.template_path()).thenReturn("/apps/templates/page");
        when(config.scheduler_expression()).thenReturn("0 0 * * * ?");
        when(config.apiURL()).thenReturn("http://fake/api");
        when(config.enable()).thenReturn(true);

        ScheduleOptions options = mock(ScheduleOptions.class);
        when(scheduler.EXPR("0 0 * * * ?")).thenReturn(options);

        schedulerComponent.activate(config);

        verify(scheduler, times(1)).unschedule("apiPageSyncJob");
        verify(scheduler, times(1)).schedule(eq(schedulerComponent), eq(options));
        verify(options).name("apiPageSyncJob");
        verify(options).canRunConcurrently(false);
    }

    @Test
    void testActivateWithEnableFalseUnschedulesJob() {
        ProductSchedulerConfiguration config = mock(ProductSchedulerConfiguration.class);
        when(config.enable()).thenReturn(false);

        schedulerComponent.activate(config);

        verify(scheduler, times(1)).unschedule("apiPageSyncJob");
        verify(scheduler, never()).schedule(any(Runnable.class), any(ScheduleOptions.class));
    }

    @Test
    void testRunAddsJobToJobManager() {
        // Set fields directly
        try {
            var parentField = ApiPageSyncScheduler.class.getDeclaredField("parentPath");
            parentField.setAccessible(true);
            parentField.set(schedulerComponent, "/content/site");

            var templateField = ApiPageSyncScheduler.class.getDeclaredField("templatePath");
            templateField.setAccessible(true);
            templateField.set(schedulerComponent, "/apps/templates/page");

            var apiField = ApiPageSyncScheduler.class.getDeclaredField("api");
            apiField.setAccessible(true);
            apiField.set(schedulerComponent, "http://fake/api");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        schedulerComponent.run();

        verify(jobManager, times(1))
                .addJob(eq("com/bookstore/jobs/apiPageSync"), argThat(props ->
                        "/content/site".equals(props.get("parentPath")) &&
                                "/apps/templates/page".equals(props.get("templatePath")) &&
                                "http://fake/api".equals(props.get("apiurl"))
                ));
    }
}