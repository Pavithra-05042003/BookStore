package com.bookstore.core.models;

import com.adobe.cq.export.json.ComponentExporter;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;

@JsonInclude(JsonInclude.Include.NON_EMPTY)

@Model(
        adaptables = Resource.class,
        adapters = ComponentExporter.class,
        resourceType = "bookstore/components/profilePage",
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)

@Exporter(
        name = "jackson",
        extensions = "json"
)

public class ProfilePageModel implements ComponentExporter {

    @Getter
    @ChildResource
    private ProfileSectionModel profileSection;

    @Getter
    @ChildResource
    private NavigationModel navigation;

    @Override
    public String getExportedType() {
        return "bookstore/components/profilePage";
    }
}