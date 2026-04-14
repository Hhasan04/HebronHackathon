package com.transport.mvp.controller;

import com.transport.mvp.util.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Application configuration and theme controller.
 * Returns the Palestinian theme configuration and supported languages.
 *
 * <p>This endpoint is public — no authentication required.
 */
@RestController
@RequestMapping("/api/config")
@Slf4j
public class ConfigController {

    /**
     * GET /api/config
     * Returns the Palestine Transport theme, branding, and i18n configuration.
     *
     * <p>Response example:
     * <pre>
     * {
     *   "appName": "فلسطين ترانسبورت",
     *   "supportedLanguages": ["en", "ar"],
     *   "defaultLanguage": "ar",
     *   "theme": {
     *     "primaryColor": "#149954",
     *     "secondaryColor": "#E4312B",
     *     "flagEmoji": "🇵🇸",
     *     "name": "Palestine"
     *   }
     * }
     * </pre>
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConfig() {

        Map<String, Object> theme = Map.of(
                "primaryColor", "#149954",      // Palestinian flag green
                "secondaryColor", "#E4312B",    // Palestinian flag red
                "accentColor", "#000000",        // Palestinian flag black
                "flagEmoji", "🇵🇸",
                "name", "Palestine"
        );

        Map<String, Object> config = Map.of(
                "appName", "فلسطين ترانسبورت",
                "appNameEn", "Palestine Transport",
                "supportedLanguages", List.of("en", "ar"),
                "defaultLanguage", "ar",
                "currency", "ILS",
                "currencySymbol", "₪",
                "theme", theme
        );

        return ResponseEntity.ok(ApiResponse.success(config, "Configuration loaded"));
    }
}
