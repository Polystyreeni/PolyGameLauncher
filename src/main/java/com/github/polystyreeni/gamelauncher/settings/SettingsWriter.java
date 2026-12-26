package com.github.polystyreeni.gamelauncher.settings;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.github.polystyreeni.gamelauncher.core.Constants;
import com.github.polystyreeni.gamelauncher.data.GameVersion;

/**
 * Writes settings to a file.
 */
public class SettingsWriter {
    private final LauncherSettings settings;

    public SettingsWriter(LauncherSettings settings) {
        this.settings = settings;
    }

    /**
     * Writes launcher settings.
     * @throws ParserConfigurationException
     * @throws TransformerConfigurationException
     * @throws TransformerException
     */
    public void write() throws ParserConfigurationException, TransformerConfigurationException, TransformerException {
        final DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        final DocumentBuilder builder = dbf.newDocumentBuilder();
        final Document document = builder.newDocument();

        final Element rootElement = document.createElement(SettingsConstants.NAME_ROOT);
        document.appendChild(rootElement);

        final Element downloadPathElem = document.createElement(SettingsConstants.NAME_DOWNLOAD_PATH);
        downloadPathElem.appendChild(document.createTextNode(this.settings.getDownloadPath()));
        rootElement.appendChild(downloadPathElem);

        final Element separateVersionsElement = document.createElement(SettingsConstants.NAME_SEPARATE_DOWNLOADS);
        separateVersionsElement.appendChild(document.createTextNode(Boolean.toString(this.settings.isSeparateDownloads())));
        rootElement.appendChild(separateVersionsElement);

        final Element transferSavesElement = document.createElement(SettingsConstants.NAME_TRANSFER_SAVES);
        transferSavesElement.appendChild(document.createTextNode(Boolean.toString(this.settings.isTransferSavesFromOld())));
        rootElement.appendChild(transferSavesElement);

        final Element clearSavesElement = document.createElement(SettingsConstants.NAME_CLEAR_ON_OVERWRITE);
        clearSavesElement.appendChild(document.createTextNode(Boolean.toString(this.settings.clearSavesOnVersionOverride())));
        rootElement.appendChild(clearSavesElement);

        final Element activeVersionElement = document.createElement(SettingsConstants.NAME_ACTIVE_VERSION);
        activeVersionElement.appendChild(document.createTextNode(getVersionText(settings.getActiveVersion())));
        rootElement.appendChild(activeVersionElement);

        final Element versionListElement = document.createElement(SettingsConstants.NAME_VERSION_INSTALLS);
        for (VersionInstall versionInstall : settings.getVersionInstalls()) {
            final Element versionInstallElement = document.createElement(SettingsConstants.NAME_VERSION_INSTALL);

            final Element versionElement = document.createElement(SettingsConstants.NAME_VERSION_INSTALL_VERSION);
            versionElement.appendChild(document.createTextNode(versionInstall.getVersion().toVersionString()));
            versionInstallElement.appendChild(versionElement);

            final Element pathElement = document.createElement(SettingsConstants.NAME_VERSION_INSTALL_PATH);
            pathElement.appendChild(document.createTextNode(versionInstall.getInstallPath()));
            versionInstallElement.appendChild(pathElement);

            versionListElement.appendChild(versionInstallElement);
        }

        rootElement.appendChild(versionListElement);

        final Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.ENCODING, "utf-8");
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");

        final DOMSource domSource = new DOMSource(document);
        final StreamResult streamResult = new StreamResult(Constants.SETTINGS_PATH.toFile());
        transformer.transform(domSource, streamResult);
    }

    private static String getVersionText(GameVersion version) {
        return version != null ? version.toVersionString() : GameVersion.UNINITIALIZED_VERSION.toVersionString();
    }
}