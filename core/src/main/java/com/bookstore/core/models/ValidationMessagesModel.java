package com.bookstore.core.models;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ValidationMessagesModel {
   @Getter
    @ValueMapValue
    private String numberValidationMessage;
    @Getter
    @ValueMapValue
    private String passwordValidationMessage;
    @Getter
    @ChildResource
    private ForgotPasswordModel forGotPassword;



}