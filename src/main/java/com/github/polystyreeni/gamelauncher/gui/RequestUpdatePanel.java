package com.github.polystyreeni.gamelauncher.gui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import com.github.polystyreeni.gamelauncher.core.DownloadHandler;
import com.github.polystyreeni.gamelauncher.data.GameVersion;

import net.miginfocom.swing.MigLayout;

public class RequestUpdatePanel extends JPanel {

    private final JPanel changeLogPanel;
    private final JTextArea changeLogTextArea;

    public RequestUpdatePanel(GameVersion latestInstalledVersion, 
            GameVersion newVersion,
            DownloadHandler downloadHandler,
            Runnable applyAction,
            Runnable cancelAction) {
        final JLabel updateLabel = new JLabel(createUpdateString(latestInstalledVersion, newVersion));

        final JPanel buttonPanel = new JPanel(new MigLayout("ins 0", "[][][][]"));
        final JButton changeLogButton = new JButton("Changelog");
        final JButton cancelButton = new JButton("Cancel");
        final JButton applyButton = new JButton("OK");

        this.changeLogTextArea = createTextArea();
        this.changeLogPanel = createChangeLogPanel(this.changeLogTextArea);

        cancelButton.addActionListener(l -> cancelAction.run());
        applyButton.addActionListener(l -> applyAction.run());
        changeLogButton.addActionListener(l -> {
            downloadHandler.requestChangeLog(this::onChangeLogReceived);
        });

        buttonPanel.add(changeLogButton, "wmin button, pushx");
        buttonPanel.add(cancelButton, "wmin button");
        buttonPanel.add(applyButton, "wmin button");

        setLayout(new MigLayout("", "[]", "[fill][fill, grow][]"));
        add(updateLabel, "growx, wrap");
        add(changeLogPanel, "hidemode 0, span, grow, push");
        add(buttonPanel, "growx, pushx, wrap");
        this.changeLogPanel.setVisible(false);
    }

    private static String createUpdateString(GameVersion latestInstalledVersion, GameVersion newVersion) {
        final StringBuilder sb = new StringBuilder();
        sb.append("<html>");
        sb.append("A new game version is available. Do you want to update?");
        sb.append("<br/>");
        sb.append("<br/>");
        sb.append("Latest installed version: ");
        sb.append("<b>");
        sb.append(latestInstalledVersion == null ? "null" : latestInstalledVersion.toDisplayString());  // TODO: Should never be null here
        sb.append("</b>");
        sb.append("<br/>");
        sb.append("Latest available version: ");
        sb.append("<b>");
        sb.append(newVersion.toDisplayString());
        sb.append("</b>");
        sb.append("</html>");
        return sb.toString();
    }

    private JTextArea createTextArea() {
        final JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setRows(100);
        return textArea;
    }

    private JPanel createChangeLogPanel(JTextArea textArea) {
        final JPanel panel = new JPanel(new MigLayout("ins 0", "[fill, grow]"));
        final JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(10);

        panel.add(scrollPane, "grow, push, shrink");

        return panel;
    }

    private void onChangeLogReceived(String changeLogData) {
        SwingUtilities.invokeLater(() -> {
            this.changeLogPanel.setVisible(true);
            final String text = changeLogData != null ? changeLogData : "Failed to fetch changelog";
            this.changeLogTextArea.setText(text);
            this.changeLogTextArea.setCaretPosition(0);
        });
    }
}