package com.bookstore.core.models;

import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith({AemContextExtension.class, MockitoExtension.class})
class ProductItemsModelTest {

    AemContext context = new AemContext();
    ProductItemsModel model;

    @BeforeEach
    void setUp() {
        context.addModelsForClasses(ProductItemsModel.class);

        // Load JSON from src/test/resources/Product.json
        context.load().json("/Product.json", "/content/productItems");

        Resource resource = context.resourceResolver().getResource("/content/productItems");
        model = resource.adaptTo(ProductItemsModel.class);
    }

    @Test
    void testProductTitle() {
        assertEquals("Remote", model.getPrdTitle());
    }

    @Test
    void testPrdImg() {
        assertEquals("/content/dam/wknd-shared/en/activities/camping/camp-summer-night.jpg", model.getImgPath());
    }

    @Test
    void testPrdColor() {
        assertEquals("#39CCCC", model.getColor());
    }

    @Test
    void testPrdTag() {
        assertEquals("/content/cq:tags/default/do-not-translate", model.getTag());
    }

    @Test
    void testPrdExp() {
        assertNotNull(model.getExpiryDate());
    }

    @Test
    void testProductPrice() {
        assertEquals("20000", model.prdPrice());
    }

    // --- Branch coverage for init() ---

    @Test
    void testInitLeavesExpiredFalseForFutureDate() {
        Resource resource = context.create().resource("/content/futureItem",
                "sling:resourceType", "bookstore/components/Product-items",
                "prdTitle", "Future Product",
                "productExpiry", new java.util.Date(System.currentTimeMillis() + 86400000)); // tomorrow

        ProductItemsModel futureModel = resource.adaptTo(ProductItemsModel.class);
        assertFalse(futureModel.isExpired(), "Future expiry should leave isExpiry false");
    }


    @Test
    void testInitSetsExpiredTrueForPastDate() {
        Resource resource = context.create().resource("/content/pastItem",
                "sling:resourceType", "bookstore/components/Product-items",
                "prdTitle", "Old Product",
                "productExpiry", new java.util.Date(System.currentTimeMillis() - 86400000)); // yesterday

        ProductItemsModel pastModel = resource.adaptTo(ProductItemsModel.class);
        assertTrue(pastModel.isExpired(), "Past expiry should set isExpiry true");
    }

    @Test
    void testInitLeavesExpiredFalseForNullDate() {
        Resource resource = context.create().resource("/content/noExpiryItem",
                "sling:resourceType", "bookstore/components/Product-items",
                "prdTitle", "No Expiry Product");

        ProductItemsModel noExpiryModel = resource.adaptTo(ProductItemsModel.class);
        assertFalse(noExpiryModel.isExpired(), "Null expiry should leave isExpiry false");
    }
}