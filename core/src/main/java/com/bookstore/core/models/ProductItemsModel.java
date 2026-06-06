package com.bookstore.core.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.ExporterOption;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.Date;


@Model(adaptables = Resource.class,
        adapters = ProductItems.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)

@Exporter(
        name = "jackson",
        extensions = "json",
        options = {
                @ExporterOption(name = "SerializationFeature.WRITE_DATES_AS_TIMESTAMPS", value = "false")
        }
)
public class ProductItemsModel implements ProductItems{

    @ValueMapValue
    private String prdTitle;

    @ValueMapValue
    private Date productExpiry;

    @ValueMapValue
    private String productPrice;

    @ValueMapValue
    private String productImage;

    @ValueMapValue
    private String productColor;

    @ValueMapValue
    private String productTag;

    private boolean isExpiry=false;

    @Override
    public String getPrdTitle() {
        return prdTitle;
    }

    @Override
    @JsonIgnore
    public Date getExpiryDate() {
        return productExpiry;
    }

    @Override
    public String prdPrice() {
        return productPrice;
    }

    @Override
    public String getImgPath() {
        return productImage;
    }

    @Override
    public String getColor() {
        return productColor;
    }

    @Override
    public String getTag() {
        return productTag;
    }

    @PostConstruct
    public void init()
    {
        Date today = new Date();
        if(productExpiry != null && productExpiry.before(today)){
            isExpiry = true;
        }

    }

    public boolean isExpired() {
        return isExpiry;
    }
}

