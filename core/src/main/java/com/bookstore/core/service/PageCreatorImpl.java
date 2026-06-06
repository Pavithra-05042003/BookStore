package com.bookstore.core.service;



import com.day.cq.dam.api.Asset;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.apache.sling.api.resource.*;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.Designate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

@Component(service = PageCreatorService.class, immediate = true)
@Designate(ocd = PageCreatorConfiguration.class)
public class PageCreatorImpl implements PageCreatorService {

    private static final Logger log = LoggerFactory.getLogger(PageCreatorService.class);

    @Reference
    private NPUtilService service;

    private String damPath;
    private String parentPagePath;
    private String templatePath;

    @Activate
    protected void activate(PageCreatorConfiguration config) {
        this.damPath = config.damPath();
        this.parentPagePath = config.parentPath();
        this.templatePath = config.templatePath();

        log.info("Activated with DAM: {}", damPath);
    }

    @Override
    public List<String> processExcelAndCreatePages() {

        List<String> messages = new ArrayList<>();

        try (ResourceResolver resolver = service.getResourceResolver()) {

            messages.add("Running as user: " + resolver.getUserID());

            PageManager pageManager = resolver.adaptTo(PageManager.class);
            if (pageManager == null) {
                messages.add("PageManager is null");
                return messages;
            }

            Page parentPage = pageManager.getPage(parentPagePath);
            if (parentPage == null) {
                messages.add("Parent page does not exist: " + parentPagePath);
                return messages;
            }

            Resource excelResource = resolver.getResource(damPath);
            if (excelResource == null) {
                messages.add("Excel not found at: " + damPath);
                return messages;
            }

            Asset asset = excelResource.adaptTo(Asset.class);
            if (asset == null) {
                messages.add("Not a DAM asset: " + damPath);
                return messages;
            }

            try (InputStream is = asset.getOriginal().getStream();
                 Workbook workbook = new XSSFWorkbook(is)) {

                Sheet sheet = workbook.getSheetAt(0);
                Iterator<Row> rows = sheet.iterator();

                while (rows.hasNext()) {
                    Row row = rows.next();

                    if (row.getRowNum() == 0) continue;

                    String origin = getCellValue(row.getCell(0));
                    String destination = getCellValue(row.getCell(1));

                    if (isEmpty(origin) || isEmpty(destination)) {
                        messages.add("Skipping row " + row.getRowNum());
                        continue;
                    }

                    String pageName = (origin + "-to-" + destination)
                            .toLowerCase()
                            .replaceAll("[^a-z0-9]+", "-");

                    String pagePath = parentPagePath + "/" + pageName;
                    if(resolver.getResource(pagePath)!=null){
                        messages.add("page already exist");
                        continue;
                    }

                    String title = capitalize(origin) + " to " + capitalize(destination);

                    try {
                        Page createdPage = pageManager.create(
                                parentPagePath,
                                pageName,
                                templatePath,
                                title
                        );


                        if (createdPage != null) {
                            Resource contentRes = createdPage.getContentResource();
                            ModifiableValueMap props = contentRes.adaptTo(ModifiableValueMap.class);

                            props.put("origin", origin);
                            props.put("destination", destination);

                            props.put("titleTemplate", "{origin} to {destination}");
                           resolver.commit();
                        } else {
                            messages.add("Failed to create page for row " + row.getRowNum());
                        }

                    } catch (Exception e) {
                        messages.add("Error creating page at row " + row.getRowNum());
                    }
                }

                resolver.commit();
                messages.add("All pages committed successfully");
            }

            deleteExcel(resolver, messages);

        } catch (Exception e) {
            messages.add("Error processing Excel: " + e.getMessage());
        }

        return messages;
    }
    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0,1).toUpperCase() + text.substring(1).toLowerCase();
    }

    private String getCellValue(Cell cell) {
        return cell == null ? "" : cell.toString().trim();
    }

    private boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }

    private void deleteExcel(ResourceResolver resolver, List<String> messages) {

        try {
            Resource resource = resolver.getResource(damPath);

            if (resource == null) {
                messages.add("Excel not found for deletion: " + damPath);
                return;
            }

            resolver.delete(resource);
            resolver.commit();

            messages.add("Excel asset deleted successfully");

        } catch (Exception e) {
            messages.add("Error deleting Excel asset");
        }
    }
}