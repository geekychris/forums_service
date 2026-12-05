package com.example.forum.util;

import com.example.forum.exception.BadRequestException;

import java.util.Locale;
import java.util.Set;

/**
 * Rejects uploads whose file extension is executable or script content.
 */
public final class UploadValidator {

    private static final Set<String> BLOCKED_EXTENSIONS = Set.of(
            "exe", "dll", "bat", "cmd", "com", "msi", "scr", "sh", "bin", "jar", "js", "vbs", "ps1");

    private UploadValidator() {
    }

    public static void validateFilename(String filename) {
        if (filename == null) {
            return;
        }
        int dot = filename.lastIndexOf('.');
        if (dot >= 0) {
            String ext = filename.substring(dot + 1).toLowerCase(Locale.ROOT);
            if (BLOCKED_EXTENSIONS.contains(ext)) {
                throw new BadRequestException("File type '." + ext + "' is not allowed");
            }
        }
    }
}
