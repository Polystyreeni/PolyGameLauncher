package com.github.polystyreeni.gamelauncher.gui;

import java.awt.datatransfer.StringSelection;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.github.polystyreeni.gamelauncher.core.Constants;

import net.miginfocom.swing.MigLayout;

/**
 * About panel.
 */
public class AboutPanel extends JPanel {
    public AboutPanel() {

        final JLabel nameLabel = new JLabel(Constants.APPLICATION_NAME);
        final JLabel versionLabel = new JLabel(Constants.APPLICATION_VERSION);
        final JLabel url = new JLabel(Constants.VERSION_CONTROL_URL);
        final JLabel copiedLabel = new JLabel("");
        final JButton copyUrlButton = new JButton("Copy");

        setLayout(new MigLayout("", "[grow][]"));
        add(nameLabel, "span, wrap");
        add(versionLabel, "span, wrap");
        add(url);
        add(copyUrlButton, "wmin button, wrap");
        add(copiedLabel, "span");

        copyUrlButton.addActionListener(l -> {
            final StringSelection stringSelection = new StringSelection(url.getText());
            final Clipboard clipBoard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipBoard.setContents(stringSelection, null);
            copiedLabel.setText("URL copied to clipboard");
        });
    }
}