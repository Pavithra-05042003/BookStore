package com.bookstore.core.schedulers;

import static org.junit.jupiter.api.Assertions.*;
import org.apache.sling.commons.scheduler.ScheduleOptions;
import org.apache.sling.commons.scheduler.Scheduler;
import org.apache.sling.event.jobs.JobManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.mockito.Mockito.*;

class WeeklyReportSchedulerTest {

    private WeeklyReportScheduler schedulerComponent;
    private Scheduler scheduler;
    private JobManager jobManager;

    @BeforeEach
    void setUp() throws Exception {
        schedulerComponent = new WeeklyReportScheduler();
        scheduler = mock(Scheduler.class);
        jobManager = mock(JobManager.class);

        // Inject mocks via reflection
        var schedulerField = WeeklyReportScheduler.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        schedulerField.set(schedulerComponent, scheduler);

        var jobManagerField = WeeklyReportScheduler.class.getDeclaredField("jobManager");
        jobManagerField.setAccessible(true);
        jobManagerField.set(schedulerComponent, jobManager);
    }

    @Test
    void testActivateSchedulesJob() {
        ScheduleOptions options = mock(ScheduleOptions.class);
        when(scheduler.EXPR("0 0 0 ? * MON")).thenReturn(options);

        schedulerComponent.activate();

        verify(scheduler, times(1)).schedule(eq(schedulerComponent), eq(options));
    }

    @Test
    void testDeactivateUnschedulesJob() {
        schedulerComponent.deactivate();

        verify(scheduler, times(1)).unschedule("weeklyReportScheduler");
    }

    @Test
    void testRunAddsJobToJobManager() {
        schedulerComponent.run();

        verify(jobManager, times(1))
                .addJob(eq("com/bookstore/site/report"), argThat(props ->
                        props instanceof Map && "com/bookstore/site/report".equals(props.get("job.topic"))
                ));
    }
}