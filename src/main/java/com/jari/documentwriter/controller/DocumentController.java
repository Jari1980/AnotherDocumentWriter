package com.jari.documentwriter.controller;

import com.jari.documentwriter.service.TemplateProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("api/v1/document")
public class DocumentController {

    private final TemplateProcessor templateProcessor;

    @Autowired
    public DocumentController(TemplateProcessor templateProcessor){
        this.templateProcessor = templateProcessor;
    }

    @PostMapping("/generate")
    public Map<String, String> generate(@RequestBody Map<String, String> data) {
        String templatePath = "templates/report.odt";
        String outputPath = "output/result-" + System.currentTimeMillis() + ".odt";

        try {
            templateProcessor.fillTemplate(templatePath, outputPath, data);

            return Map.of(
                    "message", "Document generated",
                    "file", outputPath
            );
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error generating document");
        }
    }
}
