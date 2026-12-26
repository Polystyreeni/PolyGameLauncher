package com.github.polystyreeni.gamelauncher.gui;

import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.github.polystyreeni.gamelauncher.core.SettingsManager;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;

import net.miginfocom.swing.MigLayout;

/**
 * Settings panel.
 */
public class SettingsPanel extends JPanel {

    private static final String INSTALL_PATH_TOOLTIP = "Game install directory.";

    public SettingsPanel(SettingsManager settingsManager, boolean isClosable, 
        Runnable applyAction, Runnable cancelAction) {
        // Components
        final JTextField savePathTextField = new JTextField();
        final Color defaultTextFg = savePathTextField.getForeground();
        final JButton fileChooserButton = new JButton("...");
        final JCheckBox separateDownloadsCheckBox = new JCheckBox("Separate downloads");
        final JCheckBox transferSavesFromPrevious = new JCheckBox("Transfer saves from previous version");
        final JCheckBox clearSavesCheckBox = new JCheckBox("Clear saves on new version install");
        final JButton cancelButton = new JButton("Cancel");
        final JButton applyButton = new JButton("Apply");

        // Tooltips
        savePathTextField.setToolTipText(INSTALL_PATH_TOOLTIP);
        fileChooserButton.setToolTipText("Choose install directory from file system.");
        separateDownloadsCheckBox.setToolTipText("Install different game versions to their own directories.");
        transferSavesFromPrevious.setToolTipText("Automatically transfers saves from previous version. Only used when versions are installed into different directories.");
        clearSavesCheckBox.setToolTipText("Remove save files when new version is installed. Only used when versions are installed into to the same directory.");

        final LauncherSettings activeSettings = settingsManager.getSettings() != null 
            ? settingsManager.getSettings()
            : LauncherSettings.Builder.defaults().build();

        final LauncherSettings.Builder settingsBuilder = new LauncherSettings.Builder(activeSettings);

        // Set initial values
        savePathTextField.setText(activeSettings.getDownloadPath());
        separateDownloadsCheckBox.setSelected(activeSettings.isSeparateDownloads());
        transferSavesFromPrevious.setSelected(activeSettings.isTransferSavesFromOld());
        clearSavesCheckBox.setSelected(activeSettings.clearSavesOnVersionOverride());

        // Set initial activity of buttons
        transferSavesFromPrevious.setEnabled(activeSettings.isSeparateDownloads());
        clearSavesCheckBox.setEnabled(!activeSettings.isSeparateDownloads());

        // Listeners
        savePathTextField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void changedUpdate(DocumentEvent e) {
                setDefaultTextFieldSettings();
                settingsBuilder.withDownloadPath(savePathTextField.getText());
                onValueChange(applyButton, settingsBuilder, activeSettings, isClosable);
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                setDefaultTextFieldSettings();
                settingsBuilder.withDownloadPath(savePathTextField.getText());
                onValueChange(applyButton, settingsBuilder, activeSettings, isClosable);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                setDefaultTextFieldSettings();
                settingsBuilder.withDownloadPath(savePathTextField.getText());
                onValueChange(applyButton, settingsBuilder, activeSettings, isClosable);
            }

            private void setDefaultTextFieldSettings() {
                savePathTextField.setForeground(defaultTextFg);
                savePathTextField.setToolTipText(INSTALL_PATH_TOOLTIP);
            }
        });

        separateDownloadsCheckBox.addChangeListener(evt -> {
            final boolean checked = separateDownloadsCheckBox.isSelected();
            settingsBuilder.withSeparateDownloads(checked);

            transferSavesFromPrevious.setEnabled(checked);
            clearSavesCheckBox.setEnabled(!checked);

            onValueChange(applyButton, settingsBuilder, activeSettings, isClosable);
        });

        transferSavesFromPrevious.addChangeListener(evt -> {
            final boolean checked = transferSavesFromPrevious.isSelected();
            settingsBuilder.withTransferSavesFromOld(checked);
            onValueChange(applyButton, settingsBuilder, activeSettings, isClosable);
        });

        clearSavesCheckBox.addChangeListener(evt -> {
            final boolean checked = clearSavesCheckBox.isSelected();
            settingsBuilder.withClearSavesOnVersionOverwrite(checked);
            onValueChange(applyButton, settingsBuilder, activeSettings, isClosable);
        });

        // Button activity
        cancelButton.setEnabled(isClosable);
        applyButton.setEnabled(!isClosable);

        fileChooserButton.addActionListener(l -> {
            final JFileChooser fileChooser = createFileChooser(savePathTextField.getText());
            final int option = fileChooser.showOpenDialog(this);
            if (JFileChooser.APPROVE_OPTION == option) {
                savePathTextField.setText(fileChooser.getSelectedFile().toPath().toAbsolutePath().toString());
            }
        });

        // Button actions
        applyButton.addActionListener(l -> {
            final LauncherSettings newSettings = settingsBuilder.build();
            if (pathValid(newSettings.getDownloadPath())) {
                settingsManager.saveSettings(newSettings);
                settingsManager.setSettings(newSettings);
                applyAction.run();
            } else {
                savePathTextField.setForeground(Color.RED);
                savePathTextField.setToolTipText("Save path is not valid");
            }
        });

        cancelButton.addActionListener(l -> {
            cancelAction.run();
        });

        setLayout(new MigLayout("debug", "[grow, fill][]", "[][][][][][][fill, grow][]"));
        add(new JLabel("Install directory:"), "wrap");
        add(savePathTextField, "growx");
        add(fileChooserButton, "span, wrap");
        add(separateDownloadsCheckBox, "span, wrap");
        add(transferSavesFromPrevious, "span, wrap");
        add(clearSavesCheckBox, "span, pushy, wrap");
        add(new JPanel(), "span, grow, push, wrap");

        final JPanel buttonPanel = new JPanel(new MigLayout("ins 0", "[grow, push][]", "[grow, push]"));
        buttonPanel.add(cancelButton, "alignr, wmin button");
        buttonPanel.add(applyButton, "wmin button");
        add(buttonPanel, "span, alignx right, aligny bottom, pushx, growy");
    }

    private void onValueChange(JButton applyButton, LauncherSettings.Builder currentSettings, 
        LauncherSettings activeSettings, boolean isClosable) {
        if (!isClosable) {
            // Always allowed to apply when setting initial settings
            applyButton.setEnabled(true);
        } else {
            applyButton.setEnabled(!currentSettings.settingsEqual(activeSettings));
        }
    }

    private static JFileChooser createFileChooser(String pathStr) {
        final Path path = pathValid(pathStr) ? Path.of(pathStr) : Path.of("");
        final JFileChooser fileChooser = new JFileChooser(path.toFile());
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        return fileChooser;
    }

    private static boolean pathValid(String pathStr) {
        try {
            final Path path = Path.of(pathStr);
            return Files.exists(path);
        } catch (InvalidPathException e) {
            return false;
        }
    }
}
