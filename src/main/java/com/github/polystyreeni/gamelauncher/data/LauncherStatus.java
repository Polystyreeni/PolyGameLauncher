package com.github.polystyreeni.gamelauncher.data;

/**
 * Launcher status.
 */
public enum LauncherStatus {
    INITIALIZING,               // Application not yet initialized.
    CHECKING_VERSION,           // Application checking version from remote
    REQUESTING_VERSION_UPDATE,  // Application requesting user to update game
    DOWNLOADING,                // Application downloading new version
    PATCHING,                   // Application patching current version
    DECOMPRESSING,              // Application decompressing downloaded package
    READY_OFFLINE,              // Application ready, but has not been able to check version, or has not updated latest version
    READY                       // Application ready and has checked version
}