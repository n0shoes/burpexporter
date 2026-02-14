package burp.jsonexporter.model;

public class ExportedHttpExchange {
    private final String exportedAt;
    private final ExportedRequest request;
    private final ExportedResponse response;

    public ExportedHttpExchange(String exportedAt, ExportedRequest request, ExportedResponse response) {
        this.exportedAt = exportedAt;
        this.request = request;
        this.response = response;
    }

    public String getExportedAt() {
        return exportedAt;
    }

    public ExportedRequest getRequest() {
        return request;
    }

    public ExportedResponse getResponse() {
        return response;
    }
}
