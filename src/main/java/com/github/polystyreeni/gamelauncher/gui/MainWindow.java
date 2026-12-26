package com.github.polystyreeni.gamelauncher.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.Objects;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import com.github.polystyreeni.gamelauncher.core.Constants;
import com.github.polystyreeni.gamelauncher.core.Destroyable;
import com.github.polystyreeni.gamelauncher.core.Destroyables;
import com.github.polystyreeni.gamelauncher.core.DownloadHandler;
import com.github.polystyreeni.gamelauncher.core.DownloadHandlerListener;
import com.github.polystyreeni.gamelauncher.core.GameStarter;
import com.github.polystyreeni.gamelauncher.core.SettingsManager;
import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.data.LauncherStatus;
import com.github.polystyreeni.gamelauncher.data.VersionRepository;
import com.github.polystyreeni.gamelauncher.exception.LaunchGameException;
import com.github.polystyreeni.gamelauncher.log.LogInterceptor;
import com.github.polystyreeni.gamelauncher.log.Logger;
import com.github.polystyreeni.gamelauncher.log.Logger.LogEntry;
import com.github.polystyreeni.gamelauncher.log.Logger.LogLevel;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;

import net.miginfocom.swing.MigLayout;

/**
 * Main window of the application.
 */
public class MainWindow implements Destroyable {
    private static final Dimension PREFERRED_SIZE = new Dimension(1280, 720);
    private static final Dimension MIN_SIZE = new Dimension(640, 480);
    private static final Dimension SETTINGS_MIN_SIZE = new Dimension(420, 230);
    private static final Dimension UPDATE_MIN_SIZE = new Dimension(400, 300);
    private static final Dimension ABOUT_MIN_SIZE = new Dimension(420, 150);

    private static final String UPDATE_MENU_NAME = "updatemenu";

    private final JFrame mainFrame;
    private final JMenuBar menuBar;
    private final JProgressBar progressBar;
    private final JButton playButton;
    private final JLabel activeVersionLabel;

    // Menus
    private final JMenu versionMenu = new JMenu("Versions");

    private final VersionRepository versionRepository;
    private final SettingsManager settingsManager;
    private final DownloadHandler downloadHandler;
    private final GameStarter gameStarter;

    private final Destroyables destroyables;
    private final DownloadHandlerListenerImpl downloadListener = new DownloadHandlerListenerImpl();

    private JDialog activeSettingsPanel = null;
    private JDialog requestUpdateDialog = null;
    private JDialog aboutDialog = null;

    public MainWindow(VersionRepository versionRepository, SettingsManager settingsManager, 
        LauncherSettings initialSettings, DownloadHandler downloadHandler, 
        GameStarter gameStarter, Destroyables destroyables) {
        this.versionRepository = versionRepository;
        this.settingsManager = settingsManager;
        this.downloadHandler = downloadHandler;
        this.gameStarter = gameStarter;
        this.destroyables = destroyables;

        this.mainFrame = new JFrame("PolyGameLauncher");
        this.mainFrame.setLayout(new MigLayout("fill"));

        // Create components
        this.menuBar = createMenuBar();

        this.playButton = new JButton("Play");
        this.playButton.addActionListener(l -> onPlay());
        this.progressBar = createProgressBar();
        this.activeVersionLabel = new JLabel("");

        final JLabel logLabel = new JLabel("");

        this.versionRepository.addListener(this::populateVersionMenu);
        this.destroyables.add(() -> this.versionRepository.removeListener(this::populateVersionMenu));

        // Always save settings on application close
        this.destroyables.add(() -> this.settingsManager.saveSettings(this.settingsManager.getSettings()));

        populateVersionMenu();

        // Add components
        this.mainFrame.setJMenuBar(this.menuBar);
        final JPanel mainPanel = new JPanel(new MigLayout("fill", "[][][][]", "[][grow][][]"));

        final JPanel versionPanel = new JPanel(new MigLayout("ins 0"));
        versionPanel.add(this.activeVersionLabel, "pushx, align right");
        mainPanel.add(versionPanel, "grow, wrap, pushx");

        mainPanel.add(new JPanel(), "wrap");

        final JPanel buttonPanel = new JPanel(new MigLayout("ins 0", "[grow, fill]"));
        buttonPanel.add(this.playButton, "w " + (MIN_SIZE.width - 40) + "!, h 40!, align center");
        mainPanel.add(buttonPanel, "span, growx, wrap");

        mainPanel.add(this.progressBar, "span, growx");
        mainPanel.add(logLabel, "span, growx");

        // Configure main frame
        this.mainFrame.add(mainPanel, "grow, push");
        this.mainFrame.setPreferredSize(PREFERRED_SIZE);
        this.mainFrame.setMinimumSize(MIN_SIZE);
        this.mainFrame.setVisible(true);
        this.mainFrame.addWindowListener(createWindowAdapter());

        this.downloadHandler.addListener(this.downloadListener);
        this.destroyables.add(() -> this.downloadHandler.removeListener(this.downloadListener));

        final LogInterceptor logInterceptor = new LogInterceptor() {
            @Override
            public LogLevel getLogLevel() {
                return LogLevel.INFO;
            }

            @Override
            public void onLogReceived(LogEntry entry) {
                final Color color;
                switch (entry.logLevel()) {
                    case WARN:
                        color = Color.YELLOW.darker();
                        break;
                    case ERROR:
                        color = Color.RED.darker();
                        break;
                    default:
                        color = Color.BLACK;
                        break;
                }
                logLabel.setForeground(color);
                logLabel.setText(formatLogEntry(entry));
            }
        };

        Logger.getInstance().addLogInterceptor(logInterceptor);
        this.destroyables.add(() -> Logger.getInstance().removeLogInterceptor(logInterceptor));

        if (initialSettings == null) {
            // Force user to set settings on first install
            openSettingsPanel(false);
        } else {
            // Not a first, install, start checking versions
            setUiActiveVersion(initialSettings.getActiveVersion());
            this.downloadHandler.checkForUpdates();
        }

        try {
            final ImageIcon icon = new ImageIcon(getClass().getResource(Constants.APP_ICON_NAME));
            this.mainFrame.setIconImage(icon.getImage());
        } catch (Exception e) {
            Logger.getInstance().warn("Failed to load app icon: {0}", e.getMessage(), e);
        }
    }

    @Override
    public void destroy() {
        this.destroyables.destroy();
        if (this.activeSettingsPanel != null) {
            this.activeSettingsPanel.dispose();
            this.activeSettingsPanel = null;
        }

        if (this.requestUpdateDialog != null) {
            this.requestUpdateDialog.dispose();
            this.requestUpdateDialog = null;
        }

        if (this.aboutDialog != null) {
            this.aboutDialog.dispose();
            this.aboutDialog = null;
        }

        this.mainFrame.dispose();
    }

    private JProgressBar createProgressBar() {
        final JProgressBar bar = new JProgressBar(JProgressBar.HORIZONTAL);
        bar.setIndeterminate(true);
        bar.setStringPainted(true);
        bar.setVisible(false);

        return bar;
    }

    private JMenuBar createMenuBar() {
        final JMenuBar bar = new JMenuBar();

        // File menu
        final JMenu fileMenu = new JMenu("File");
        final JMenuItem exitItem = new JMenuItem("Quit");
        exitItem.addActionListener(l -> requestExit());

        fileMenu.add(exitItem);

        // Edit menu
        final JMenu editMenu = new JMenu("Edit");
        final JMenuItem settingsItem = new JMenuItem("Settings");

        settingsItem.addActionListener(l -> {
            if (this.activeSettingsPanel == null) {
                Logger.getInstance().debug("openSettingsPanel");
                openSettingsPanel(true);
            }
        });

        editMenu.add(settingsItem);

        final JMenu aboutMenu = new JMenu("Help");
        final JMenuItem aboutItem = new JMenuItem("About");

        aboutItem.addActionListener(l -> {
            if (this.aboutDialog == null) {
                Logger.getInstance().debug("Open about menu");
                this.aboutDialog = createAboutDialog();
                this.aboutDialog.setVisible(true);
                this.aboutDialog.setAlwaysOnTop(true);
            }
        });

        aboutMenu.add(aboutItem);

        // TODO: Delete/relocate game versions
        // TODO: Transfer saves when install path is changed

        bar.add(fileMenu);
        bar.add(editMenu);
        bar.add(versionMenu);
        bar.add(aboutMenu);

        return bar;
    }

    private void populateVersionMenu() {
        this.versionMenu.removeAll();
        Logger.getInstance().debug("Populate version menu");
        final LauncherSettings settings = this.settingsManager.getSettings();
        this.versionRepository.findSorted().stream().forEach(version -> {
            final JCheckBoxMenuItem item = new JCheckBoxMenuItem(version.toDisplayString());
            item.setSelected(settings != null && version.equals(settings.getActiveVersion()));
            item.addActionListener(l -> {
                // Change version
                final LauncherSettings newSettings = new LauncherSettings.Builder(settings)
                    .withActiveVersion(version).build();
                this.settingsManager.setSettings(newSettings);
                setUiActiveVersion(version);
            });
            this.versionMenu.add(item);
        });

        final GameVersion activeVersion = settings != null ? settings.getActiveVersion() : null;
        setVersionLabelText(activeVersion);
    }

    private void setUiActiveVersion(GameVersion version) {
        if (version != null) {
            final String versionStr = version.toDisplayString();
            this.activeVersionLabel.setText(versionStr);
            for (int i = 0; i < this.versionMenu.getItemCount(); ++i) {
                if (this.versionMenu.getItem(i) instanceof JCheckBoxMenuItem checkBox) {
                    checkBox.setSelected(Objects.equals(versionStr, checkBox.getText()));
                }
            }
        } else {
            this.activeVersionLabel.setText("");
        }
    }

    private void setVersionLabelText(GameVersion version) {
        if (version != null) {
            this.activeVersionLabel.setText(version.toDisplayString());
        } else {
            this.activeVersionLabel.setText("");
        }
    }

    private void openSettingsPanel(boolean closable) {
        if (this.downloadHandler.isRunning() || this.requestUpdateDialog != null) {
            Logger.getInstance().warn("Cannot change settings while download in progress");
            return;
        }

        this.activeSettingsPanel = createSettingsDialog(closable);
        this.activeSettingsPanel.setVisible(true);
        this.activeSettingsPanel.setAlwaysOnTop(true);
    }

    private JDialog createSettingsDialog(boolean closable) {
        final SettingsPanel settingsPanel = new SettingsPanel(this.settingsManager, closable,
            closable ? this::onSettingsApplied : this::onSettingsCreated,
            this::onSettingsCancelled);

        final JDialog dialog = new JDialog(this.mainFrame);
        dialog.setTitle(closable ? "Edit settings" : "Initial settings");
        dialog.setLayout(new MigLayout("", "[fill, grow]"));
        dialog.add(settingsPanel);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(createSettingsWindowAdapter());
        dialog.setSize(SETTINGS_MIN_SIZE);
        dialog.setMinimumSize(SETTINGS_MIN_SIZE);
        return dialog;
    }

    private JDialog createAboutDialog() {
        final AboutPanel aboutPanel = new AboutPanel();

        final JDialog dialog = new JDialog(this.mainFrame);
        dialog.setTitle("About");
        dialog.setLayout(new MigLayout("", "[fill, grow]"));
        dialog.add(aboutPanel);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(createAboutWindowAdapter());
        dialog.setSize(ABOUT_MIN_SIZE);
        dialog.setMinimumSize(ABOUT_MIN_SIZE);
        dialog.setResizable(false);
        return dialog;
    }

    private void onSettingsApplied() {
        this.activeSettingsPanel.dispose();
        this.activeSettingsPanel = null;
    }

    private void onSettingsCreated() {
        // Settings created for the first time, only start updating game now
        onSettingsApplied();
        this.downloadHandler.checkForUpdates();
    }

    private void onSettingsCancelled() {
        this.activeSettingsPanel.dispose();
        this.activeSettingsPanel = null;
    }

    private void requestExit() {
        if (this.downloadHandler.isRunning()) {
            final int userResponse = JOptionPane.showConfirmDialog(null, 
                "Launcher is still updating the game. Are you sure you want to exit?",
                "Close application",
                JOptionPane.YES_NO_OPTION);

            if (userResponse == JOptionPane.YES_OPTION) {
                destroy();
            }
        } else {
            destroy();
        }
    }

    private WindowAdapter createWindowAdapter() {
        return new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                MainWindow.this.requestExit();
            }
        };
    }

    private WindowAdapter createSettingsWindowAdapter() {
        return new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                MainWindow.this.activeSettingsPanel = null;
            }
        };
    }

    private WindowAdapter createUpdateWindowAdapter() {
        return new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (MainWindow.this.requestUpdateDialog != null) {
                    // Dialog closed from close button
                    MainWindow.this.downloadHandler.rejectVersionUpdate();
                    MainWindow.this.requestUpdateDialog = null;
                }
            }
        };
    }

    private WindowAdapter createAboutWindowAdapter() {
        return new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (MainWindow.this.aboutDialog != null) {
                    MainWindow.this.aboutDialog = null;
                }
            }
        };
    }

    private boolean readinessValid() {
        if (this.settingsManager.getSettings().getActiveVersion() == null) {
            // Cannot do anything - no versions are installed
            return false;
        }

        return true;
    }

    private void onPlay() {
        final LauncherSettings activeSettings = this.settingsManager.getSettings();
        if (activeSettings == null || activeSettings.getActiveVersion() == null) {
            throw new IllegalArgumentException("Cannot play because no version is active");
        }

        final GameVersion version = activeSettings.getActiveVersion();
        final String versionPath = this.versionRepository.getInstallPath(version);

        if (versionPath == null) {
            throw new IllegalArgumentException("Install path for version " + version.toString() + " not found");
        }

        try {
            this.gameStarter.launchGame(versionPath);
            requestExit();
        } catch (LaunchGameException e) {
            Logger.getInstance().warn("Cannot launch game: {0}", e.getMessage(), e);
        }
    }

    private void requestVersionUpdate() {
        final RequestUpdatePanel updatePanel = new RequestUpdatePanel(this.versionRepository.getLatestVersion(), 
            this.downloadHandler.getFetchedVersion(),
            this.downloadHandler, this::applyVersionUpdate, this::rejectVersionUpdate);
        this.requestUpdateDialog = new JDialog(this.mainFrame);
        this.requestUpdateDialog.setTitle("Update available");
        this.requestUpdateDialog.setAlwaysOnTop(true);
        this.requestUpdateDialog.addWindowListener(createUpdateWindowAdapter());
        this.requestUpdateDialog.setLayout(new MigLayout(""));
        this.requestUpdateDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        this.requestUpdateDialog.add(updatePanel, "grow");
        this.requestUpdateDialog.setMinimumSize(UPDATE_MIN_SIZE);
        this.requestUpdateDialog.setPreferredSize(UPDATE_MIN_SIZE);
        this.requestUpdateDialog.setVisible(true);
    }

    private void applyVersionUpdate() {
        this.downloadHandler.confirmUpdate();
        this.requestUpdateDialog.dispose();
        this.requestUpdateDialog = null;
    }

    private void rejectVersionUpdate() {
        this.downloadHandler.rejectVersionUpdate();
        this.requestUpdateDialog.dispose();
        this.requestUpdateDialog = null;
    }

    private void setProgressBarState(LauncherStatus status) {
        switch (status) {
            case DOWNLOADING:
                this.progressBar.setVisible(true);
                this.progressBar.setString("Downloading...");
                break;
            case DECOMPRESSING:
                this.progressBar.setVisible(true);
                this.progressBar.setString("Decompressing...");
                break;
            case PATCHING:
                this.progressBar.setVisible(true);
                this.progressBar.setString("Patching...");
                break;
            default:
                this.progressBar.setVisible(false);
                break;
        }
    }

    private void addUpdateMenuItemIfNotExists() {
        for (int i = 0; i < this.menuBar.getMenuCount(); ++i) {
            final JMenu menu = this.menuBar.getMenu(i);
            if (UPDATE_MENU_NAME.equals(menu.getName())) {
                return;
            }
        }

        final JMenu updateMenu = new JMenu("Update");
        updateMenu.setName(UPDATE_MENU_NAME);

        final JMenuItem item = new JMenuItem("Update");
        item.addActionListener(l -> {
            this.downloadHandler.checkForUpdates();
        });

        updateMenu.add(item);
        this.menuBar.add(updateMenu);
        this.menuBar.revalidate();
    }

    private void removeUpdateMenuItem() {
        Logger.getInstance().debug("removeUpdateMenuItem");
        for (int i = 0; i < this.menuBar.getMenuCount(); ++i) {
            if (UPDATE_MENU_NAME.equals(this.menuBar.getMenu(i).getName())) {
                this.menuBar.remove(i);
                break;
            }
        }

        this.menuBar.revalidate();
    }

    private String formatLogEntry(LogEntry logEntry) {
        return logEntry.msg().length() > 120 
            ? logEntry.msg().substring(0, 120).concat("...") : logEntry.msg();
    }

    private class DownloadHandlerListenerImpl implements DownloadHandlerListener {

        @Override
        public void onStatusChange(LauncherStatus newStatus) {
            SwingUtilities.invokeLater(() -> {
                switch (newStatus) {
                case READY, READY_OFFLINE:
                    MainWindow.this.playButton.setEnabled(readinessValid());
                    if (LauncherStatus.READY_OFFLINE == newStatus) {
                        addUpdateMenuItemIfNotExists();
                    } else {
                        removeUpdateMenuItem();
                    }
                    break;
                case REQUESTING_VERSION_UPDATE:
                    MainWindow.this.playButton.setEnabled(false);
                    requestVersionUpdate();
                    break;
                case DOWNLOADING, PATCHING, DECOMPRESSING, INITIALIZING:
                    MainWindow.this.playButton.setEnabled(false);
                    break;
                default:
                    throw new IllegalArgumentException("Illegal state change to " + newStatus);
            }

            setProgressBarState(newStatus);
            });
        }
    }
}