package com.bookstore.core.service;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.metatype.annotations.Designate;

@Component(service = SendDateService.class)
@Designate(ocd = DateSendConfig.class)
public class SendDateImpl implements SendDateService {

    private String apiUrl;

    @Activate
    protected void activate(DateSendConfig config) {

        this.apiUrl = config.apiPath();
    }

    @Override
    public String getApiURl() {
        return apiUrl;
    }
}