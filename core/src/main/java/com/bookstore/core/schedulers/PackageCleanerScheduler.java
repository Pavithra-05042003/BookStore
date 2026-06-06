package com.bookstore.core.schedulers;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import javax.jcr.Session;

import com.bookstore.core.service.NPUtilService;
import com.bookstore.core.service.PackageCleanerConfig;

import org.apache.jackrabbit.vault.packaging.JcrPackage;
import org.apache.jackrabbit.vault.packaging.JcrPackageManager;
import org.apache.jackrabbit.vault.packaging.Packaging;

import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.commons.scheduler.ScheduleOptions;
import org.apache.sling.commons.scheduler.Scheduler;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;

import org.osgi.service.metatype.annotations.Designate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
        service = PackageCleanerScheduler.class,
        immediate = true
)
@Designate(ocd = PackageCleanerConfig.class)
public class PackageCleanerScheduler implements Runnable {

    private static final Logger log =
            LoggerFactory.getLogger(PackageCleanerScheduler.class);

    private String schedulerJobName;

    private List<String> packageGroups;

    @Reference
    private Scheduler scheduler;

    @Reference
    private Packaging packaging;

    @Reference
    private NPUtilService npUtilService;

    private int deleteOlderThanDays;

    private int deleteOlderThanHours;

    @Activate
    @Modified
    protected void activate(PackageCleanerConfig config) {

        schedulerJobName = this.getClass().getSimpleName();

        packageGroups = Arrays.asList(config.packagesPaths());

        deleteOlderThanDays =
                config.deletePackagesOlderThanDays();

        deleteOlderThanHours=config.deletePackagesOlderThanHours();

        removeScheduler();

        addScheduler(config);
    }
    @Deactivate
    protected void deactivate() {

        removeScheduler();

        log.info("Scheduler Deactivated");
    }

    @Override
    public void run() {

        log.info("RUN METHOD EXECUTED");

        try (ResourceResolver resourceResolver =
                     npUtilService.getResourceResolver()) {

            Session session = resourceResolver.adaptTo(Session.class);

            if (session == null) {

                log.info("Session is null");
                return;
            }

            JcrPackageManager packageManager =
                    packaging.getPackageManager(session);

            for (String group : packageGroups) {

                deletePackages(packageManager, group);
            }

        } catch (Exception e) {

            log.error("Error while deleting packages", e);
        }
    }


    private void deletePackages(JcrPackageManager packageManager,
                                String groupName) {

        try {

            List<JcrPackage> packages =
                    packageManager.listPackages(groupName, false);

            if (packages == null || packages.isEmpty()) {

                log.info("No packages found");
                return;
            }

            Calendar thresholdDate = Calendar.getInstance();

            if (deleteOlderThanDays > 0) {

                thresholdDate.add(Calendar.DATE,
                        -deleteOlderThanDays);

                thresholdDate.set(Calendar.HOUR_OF_DAY, 23);
                thresholdDate.set(Calendar.MINUTE, 59);
                thresholdDate.set(Calendar.SECOND, 59);
                thresholdDate.set(Calendar.MILLISECOND, 999);

                log.info("Deleting packages older than {} days",
                        deleteOlderThanDays);

            } else if (deleteOlderThanHours > 0) {

                thresholdDate.add(Calendar.HOUR,
                        -deleteOlderThanHours);

                log.info("Deleting packages older than {} hours",
                        deleteOlderThanHours);
            }

            for (JcrPackage jcrPackage : packages) {

                try {

                    Calendar createdDate =
                            jcrPackage.getNode()
                                    .getProperty("jcr:created")
                                    .getDate();

                    String packageName =
                            jcrPackage.getNode().getName();

                    if (createdDate != null
                            && createdDate.before(thresholdDate)) {

                        log.info("Deleting Package : {}",
                                packageName);

                        jcrPackage.close();

                        packageManager.remove(jcrPackage);

                        log.info("Deleted Package : {}",
                                packageName);
                    }

                } catch (Exception e) {

                    log.error("Error deleting package", e);
                }
            }

        } catch (Exception e) {

            log.error("Error fetching packages", e);
        }
    }

    private void addScheduler(PackageCleanerConfig config) {

        try {

            if (config.enabled()) {

                ScheduleOptions options =
                        scheduler.EXPR(config.schedulerExpression());

                options.name(schedulerJobName);

                options.canRunConcurrently(false);

                scheduler.schedule(this, options);

                log.info("Scheduler Registered Successfully");

            } else {

                log.info("Scheduler Disabled");
            }

        } catch (Exception e) {

            log.error("Error while registering scheduler", e);
        }
    }

    private void removeScheduler() {

        try {
            scheduler.unschedule(schedulerJobName);

            log.info("Scheduler Removed");

        } catch (Exception e) {

            log.error("Error removing scheduler", e);
        }
    }
}