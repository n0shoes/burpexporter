package burp.jsonexporter;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;
import burp.api.montoya.ui.contextmenu.MessageEditorHttpRequestResponse;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExportContextMenuProvider implements ContextMenuItemsProvider {

    private final MontoyaApi api;
    private final RequestResponseExporter exporter;

    public ExportContextMenuProvider(MontoyaApi api, RequestResponseExporter exporter) {
        this.api = api;
        this.exporter = exporter;
    }

    @Override
    public List<Component> provideMenuItems(ContextMenuEvent event) {
        List<Component> menuItems = new ArrayList<>();

        List<HttpRequestResponse> requestResponses = getRequestResponses(event);

        List<HttpRequestResponse> withResponses = requestResponses.stream()
                .filter(rr -> rr.response() != null)
                .toList();

        if (withResponses.isEmpty()) {
            return menuItems;
        }

        String menuText = withResponses.size() == 1
                ? "Export to JSON for Claude Code"
                : "Export " + withResponses.size() + " items to JSON for Claude Code";

        JMenuItem exportItem = new JMenuItem(menuText);
        exportItem.addActionListener(e -> exportAll(withResponses, false));
        menuItems.add(exportItem);

        String bodyMenuText = withResponses.size() == 1
                ? "Export Response Body"
                : "Export " + withResponses.size() + " Response Bodies";
        JMenuItem exportBodyItem = new JMenuItem(bodyMenuText);
        exportBodyItem.addActionListener(e -> exportAll(withResponses, true));
        menuItems.add(exportBodyItem);

        return menuItems;
    }

    private List<HttpRequestResponse> getRequestResponses(ContextMenuEvent event) {
        List<HttpRequestResponse> results = new ArrayList<>();

        Optional<MessageEditorHttpRequestResponse> editorRequestResponse = event.messageEditorRequestResponse();
        if (editorRequestResponse.isPresent()) {
            HttpRequestResponse rr = editorRequestResponse.get().requestResponse();
            if (rr != null) {
                results.add(rr);
            }
        }

        if (results.isEmpty()) {
            results.addAll(event.selectedRequestResponses());
        }

        return results;
    }

    private void exportAll(List<HttpRequestResponse> requestResponses, boolean bodyOnly) {
        List<String> exportedFiles = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (HttpRequestResponse rr : requestResponses) {
            try {
                String filePath = bodyOnly
                        ? exporter.exportResponseBody(rr)
                        : exporter.export(rr);
                exportedFiles.add(filePath);
            } catch (Exception e) {
                errors.add(e.getMessage());
                api.logging().logToError("Export failed: " + e.getMessage());
            }
        }

        showResultDialog(exportedFiles, errors);
    }

    private void showResultDialog(List<String> exportedFiles, List<String> errors) {
        StringBuilder message = new StringBuilder();

        if (!exportedFiles.isEmpty()) {
            message.append("Successfully exported ").append(exportedFiles.size()).append(" file(s):\n\n");
            for (String file : exportedFiles) {
                message.append(file).append("\n");
            }
        }

        if (!errors.isEmpty()) {
            if (!exportedFiles.isEmpty()) {
                message.append("\n");
            }
            message.append("Errors (").append(errors.size()).append("):\n");
            for (String error : errors) {
                message.append(error).append("\n");
            }
        }

        int messageType = errors.isEmpty() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE;
        String title = errors.isEmpty() ? "Export Complete" : "Export Complete with Errors";

        JOptionPane.showMessageDialog(null, message.toString(), title, messageType);
    }
}
