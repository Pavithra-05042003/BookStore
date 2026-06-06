package com.bookstore.core.models;

import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(AemContextExtension.class)
class ProductDetailsAddPathTest {

    private final AemContext context = new AemContext();
    private ProductDetailsAddPath model;

    @BeforeEach
    void setUp() {
        context.addModelsForClasses(ProductDetailsAddPath.class);
    }

    @Test
    void testPathAndFeatureEnabledTrue() {
        context.load().json("/ProductDetailsTrue.json", "/content/product");
        Resource resource = context.resourceResolver().getResource("/content/product");
        model = resource.adaptTo(ProductDetailsAddPath.class);

        assertNotNull(model);
        assertEquals("/content/bookstore/product1", model.getPath());
        assertTrue(model.isFeatureEnabled());
    }

    @Test
    void testFeatureDisabledWhenFalse() {
        context.load().json("/ProductDetailsFalse.json", "/content/product");
        Resource resource = context.resourceResolver().getResource("/content/product");
        model = resource.adaptTo(ProductDetailsAddPath.class);

        assertNotNull(model);
        assertEquals("/content/bookstore/product2", model.getPath());
        assertFalse(model.isFeatureEnabled());
    }

    @Test
    void testFeatureDisabledWhenMissing() {
        context.load().json("/ProductDetailsMissing.json", "/content/product");
        Resource resource = context.resourceResolver().getResource("/content/product");
        model = resource.adaptTo(ProductDetailsAddPath.class);

        assertNotNull(model);
        assertEquals("/content/bookstore/product3", model.getPath());
        assertFalse(model.isFeatureEnabled());
    }

    @Test
    void testFeatureEnabledCaseInsensitive() {
        context.load().json("/ProductDetailsUpper.json", "/content/product");
        Resource resource = context.resourceResolver().getResource("/content/product");
        model = resource.adaptTo(ProductDetailsAddPath.class);

        assertNotNull(model);
        assertEquals("/content/bookstore/product4", model.getPath());
        assertTrue(model.isFeatureEnabled());
    }
}