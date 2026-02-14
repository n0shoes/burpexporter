package burp.jsonexporter;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;

public class BurpJsonExporter implements BurpExtension {

    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("JSON Exporter for Claude Code");

        RequestResponseExporter exporter = new RequestResponseExporter();
        ExportContextMenuProvider contextMenuProvider = new ExportContextMenuProvider(api, exporter);

        api.userInterface().registerContextMenuItemsProvider(contextMenuProvider);

        api.logging().logToOutput("JSON Exporter for Claude Code loaded successfully");
        api.logging().logToOutput("Right-click on requests with responses to export to ~/burp-exports/");
    }
}
