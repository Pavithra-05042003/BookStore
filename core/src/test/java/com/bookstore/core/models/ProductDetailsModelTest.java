package com.bookstore.core.models;

import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(AemContextExtension.class)
class ProductDetailsModelTest {

    private final AemContext context = new AemContext();
    private ProductDetailsModel model;

    @BeforeEach
    void setUp() {
        context.addModelsForClasses(ProductDetailsModel.class, ProductItemsModel.class);
    }

    @Test
    void testBranchA_UsesCfPathWithValidResource() {
        Resource parent = context.create().resource("/content/product",
                "sling:resourceType", "bookstore/components/Product-details",
                "checkerPath", true,
                "cfPath", new String[]{"/content/dam/newsportal/en/blog1"},
                "productTitle", "CF Parent",
                "productDescription", "CF Desc",
                "productCategory", "CF Cat",
                "productStatus", "Active");

        // Create CF resource at expected path
        context.create().resource("/content/dam/newsportal/en/blog1/content/dam/newsportal/en/author-model/jcr:content/data/master",
                "sling:resourceType", "bookstore/components/Product-items",
                "prdTitle", "CF Product",
                "productPrice", "2000");

        model = parent.adaptTo(ProductDetailsModel.class);
        assertNotNull(model);

        List<ProductItems> items = model.getProductMulti();
        assertEquals(1, items.size());
        assertEquals("CF Product", items.get(0).getPrdTitle());

        // Cover getters
        assertEquals("CF Parent", model.getProductTitle());
        assertEquals("CF Desc", model.getDescription());
        assertEquals("CF Cat", model.getCategory());
        assertEquals("Active", model.getProductStatus());
        assertEquals("newsportal/components/Product-details", model.getExportedType());
    }

    @Test
    void testBranchA_NoCfResource() {
        Resource parent = context.create().resource("/content/product",
                "sling:resourceType", "bookstore/components/Product-details",
                "checkerPath", true,
                "cfPath", new String[]{"/content/dam/newsportal/en/missing"});

        model = parent.adaptTo(ProductDetailsModel.class);
        assertNotNull(model);

        // No CF resource found
        assertTrue(model.getProductMulti() == null || model.getProductMulti().isEmpty());
    }

    @Test
    void testBranchB_UsesProductMultiChildren() {
        Resource parent = context.create().resource("/content/product",
                "sling:resourceType", "bookstore/components/Product-details",
                "checkerPath", false,
                "productTitle", "Child Parent");

        // Add child product items
        context.create().resource("/content/product/productMulti/item1",
                "sling:resourceType", "bookstore/components/Product-items",
                "prdTitle", "Child Product",
                "productPrice", "500");

        model = parent.adaptTo(ProductDetailsModel.class);
        assertNotNull(model);

        List<ProductItems> items = model.getProductMulti();
        assertEquals(1, items.size());
        assertEquals("Child Product", items.get(0).getPrdTitle());
    }

    @Test
    void testBranchB_NoChildResources() {
        Resource parent = context.create().resource("/content/product",
                "sling:resourceType", "bookstore/components/Product-details",
                "checkerPath", false);

        model = parent.adaptTo(ProductDetailsModel.class);
        assertNotNull(model);

        assertTrue(model.getProductMulti() == null || model.getProductMulti().isEmpty());
    }
}