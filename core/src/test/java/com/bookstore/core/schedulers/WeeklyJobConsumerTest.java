package com.bookstore.core.schedulers;

import com.bookstore.core.service.NPUtilService;
import com.day.cq.dam.api.AssetManager;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.jcr.Node;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class WeeklyJobConsumerTest {

    private WeeklyJobConsumer consumer;
    private NPUtilService npUtilService;
    private ResourceResolver resolver;
    private AssetManager assetManager;

    @BeforeEach
    void setUp() throws Exception {
        consumer = new WeeklyJobConsumer();
        npUtilService = mock(NPUtilService.class);
        resolver = mock(ResourceResolver.class);
        assetManager = mock(AssetManager.class);

        // Inject mocks via reflection
        var field = WeeklyJobConsumer.class.getDeclaredField("service");
        field.setAccessible(true);
        field.set(consumer, npUtilService);

        when(npUtilService.getResourceResolver()).thenReturn(resolver);
    }

    @Test
    void testProcessSuccess() throws Exception {
        Job job = mock(Job.class);

        // Mock page root with one child page node
        Resource pageRoot = mock(Resource.class);
        Resource pageChild = mock(Resource.class);
        Node pageNode = mock(Node.class);

        when(resolver.getResource("/content/bookstore")).thenReturn(pageRoot);
        when(pageRoot.getChildren()).thenReturn(java.util.List.of(pageChild));
        when(pageChild.adaptTo(Node.class)).thenReturn(pageNode);
        when(pageNode.isNodeType("cq:Page")).thenReturn(true);

        // Mock DAM root with one child asset node
        Resource damRoot = mock(Resource.class);
        Resource damChild = mock(Resource.class);
        Node damNode = mock(Node.class);

        when(resolver.getResource("/content/dam/bookstore")).thenReturn(damRoot);
        when(damRoot.getChildren()).thenReturn(java.util.List.of(damChild));
        when(damChild.adaptTo(Node.class)).thenReturn(damNode);
        when(damNode.isNodeType("dam:Asset")).thenReturn(true);

        // Mock missing properties
        ValueMap valueMap = mock(ValueMap.class);
        when(pageChild.getValueMap()).thenReturn(valueMap);
        when(valueMap.containsKey("jcr:title")).thenReturn(false);
        when(valueMap.containsKey("jcr:description")).thenReturn(false);

        // Mock report folder and AssetManager
        Resource reportFolder = mock(Resource.class);
        when(resolver.getResource("/content/dam/bookstore/reports")).thenReturn(reportFolder);
        when(resolver.adaptTo(AssetManager.class)).thenReturn(assetManager);

        JobConsumer.JobResult result = consumer.process(job);

        verify(assetManager, times(1)).createAsset(
                startsWith("/content/dam/bookstore/reports/site-report-"),
                any(),
                eq("application/json"),
                eq(true)
        );
        verify(resolver, times(1)).commit();
        assertEquals(JobConsumer.JobResult.OK, result);
    }

    @Test
    void testProcessNullResolver() {
        when(npUtilService.getResourceResolver()).thenReturn(null);
        Job job = mock(Job.class);

        JobConsumer.JobResult result = consumer.process(job);

        assertEquals(JobConsumer.JobResult.FAILED, result);
    }

    @Test
    void testProcessMissingReportFolder() {
        Job job = mock(Job.class);

        when(resolver.getResource("/content/dam/bookstore/reports")).thenReturn(null);

        JobConsumer.JobResult result = consumer.process(job);

        // No asset creation attempted
        verify(resolver, never()).adaptTo(AssetManager.class);
        assertEquals(JobConsumer.JobResult.OK, result); // still OK, but no report saved
    }

    @Test
    void testProcessMissingAssetManager() throws PersistenceException {
        Job job = mock(Job.class);

        Resource reportFolder = mock(Resource.class);
        when(resolver.getResource("/content/dam/bookstore/reports")).thenReturn(reportFolder);
        when(resolver.adaptTo(AssetManager.class)).thenReturn(null);

        JobConsumer.JobResult result = consumer.process(job);

        // No asset creation attempted
        verify(resolver, never()).commit();
        assertEquals(JobConsumer.JobResult.OK, result); // still OK, but no report saved
    }
}