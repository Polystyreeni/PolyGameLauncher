package com.github.polystyreeni.gamelauncher.data;

/**
 * Download type of the file. There may be different ways to handle different download types.
 */
public enum DownloadType {
    // Normal ZIP file
    ZIP,
    // For large files, Google Drive will display a warning about not being able to scan the file
    // for viruses and prompts the user for a download. Use this type to bypass this check.
    GOOGLE_DRIVE_LARGE_ZIP
}