package com.bookstore.core.models;

import com.adobe.cq.export.json.ComponentExporter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Model(
        adaptables = {Resource.class, SlingHttpServletRequest.class},
        adapters = {ProductDetails.class, ComponentExporter.class, ProductDetailsModel.class},
        resourceType = "bookstore/components/Product-details",
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(
        name = "jackson",
        extensions = "json"
)
public class ProductDetailsModel implements ProductDetails, ComponentExporter {

    @SlingObject
    private ResourceResolver resourceResolver;

    @ValueMapValue
    private String productTitle;

    @ValueMapValue
    private String productDescription;

    @ValueMapValue
    private String productCategory;

    @ValueMapValue
    private String productStatus;

    @ChildResource
    private List<ProductItems> productMulti;

    private final List<ProductItems> allProducts = new ArrayList<>();

    @ValueMapValue
    private boolean checkerPath;

    @ValueMapValue
    private String[] cfPath;

    @Override
    public List<ProductItems> getProductMulti() {
        // Return the unified list instead of raw child resource
        return allProducts;
    }

    @Override
    public String getProductTitle() {
        return productTitle;
    }

    @Override
    public String getDescription() {
        return productDescription;
    }

    @Override
    public String getCategory() {
        return productCategory;
    }

    @Override
    @JsonIgnore
    public String getProductStatus() {
        return productStatus;
    }

    @Override
    public String getExportedType() {
        return "newsportal/components/Product-details";
    }

    @PostConstruct
    protected void init() {
        if (checkerPath && cfPath != null) {
            for (String path : cfPath) {
                Resource cfResource =
                        resourceResolver.getResource(path + "/content/dam/newsportal/en/author-model/jcr:content/data/master");

                if (cfResource != null) {
                    ProductItems product = cfResource.adaptTo(ProductItems.class);
                    if (product != null) {
                        allProducts.add(product);
                    }
                }
            }
        } else {
            if (productMulti != null) {
                allProducts.addAll(productMulti);
            }
        }
    }
}