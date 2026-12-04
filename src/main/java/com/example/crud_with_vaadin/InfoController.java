package com.example.crud_with_vaadin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/info -> {"studentId":"73599","applicationName":"First Java CRUD REST","version":"1.0.0"}
 * No authentication is configured in this application, so the endpoint is public.
 */
@RestController
public class InfoController {

    // A Java record is a small immutable class; Jackson turns its fields into JSON properties.
    public record AppInfo(String studentId, String applicationName, String version) {
    }

    @GetMapping("/api/info")
    public AppInfo info() {
        return new AppInfo("73599", "First Java CRUD REST", "1.0.0");
    }
}
