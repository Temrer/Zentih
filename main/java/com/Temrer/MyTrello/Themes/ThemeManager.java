package com.Temrer.MyTrello.Themes;

import java.io.*;
import java.nio.file.*;
import java.util.Objects;
import javafx.scene.Scene;

public class ThemeManager {

    public static void applyTheme(Scene scene, Theme theme) {
        try {
            // Read template from resources
            InputStream in = ThemeManager.class.getResourceAsStream("/themes/theme-template.css");
            String cssTemplate = new String(Objects.requireNonNull(in).readAllBytes());

            // Replace tokens
            String css = cssTemplate
                    .replace("{{PRIMARY_COLOR}}", theme.primaryColor)
                    .replace("{{SECONDARY_COLOR}}", theme.secondaryColor)
                    .replace("{{BACKGROUND_COLOR}}", theme.backgroundColor)
                    .replace("{{LIGHT_TEXT_COLOR}}", theme.lightTextColor)
                    .replace("{{R}}", theme.radius)
                    .replace("{{DARK_TEXT_COLOR}}", theme.darkTextColor);

            // Write to a temporary file (build folder)
            Path tempCss = Files.createTempFile("theme-", ".css");
            Files.writeString(tempCss, css);

            // Apply to scene
            scene.getStylesheets().clear();
            scene.getStylesheets().add(tempCss.toUri().toString());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
