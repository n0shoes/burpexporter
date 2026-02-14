package burp.jsonexporter.model;

import java.util.Map;

public class ExportedRequest {
    private final String method;
    private final String url;
    private final String path;
    private final Map<String, String> headers;
    private final String body;

    public ExportedRequest(String method, String url, String path, Map<String, String> headers, String body) {
        this.method = method;
        this.url = url;
        this.path = path;
        this.headers = headers;
        this.body = body;
    }

    public String getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }
}
