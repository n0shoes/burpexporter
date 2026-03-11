package burp.jsonexporter;

import burp.api.montoya.http.message.HttpHeader;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.jsonexporter.model.ExportedHttpExchange;
import burp.jsonexporter.model.ExportedRequest;
import burp.jsonexporter.model.ExportedResponse;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class RequestResponseExporter {

    private static final String EXPORT_DIR = System.getProperty("user.home") + "/burp-exports";
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter FILENAME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private final Gson gson;

    public RequestResponseExporter() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public String export(HttpRequestResponse requestResponse) throws IOException {
        ensureExportDirectoryExists();

        LocalDateTime now = LocalDateTime.now();
        ExportedHttpExchange exchange = convertToExchange(requestResponse, now);

        String filename = generateFilename(requestResponse.request(), now);
        Path filePath = Paths.get(EXPORT_DIR, filename);

        String json = gson.toJson(exchange);
        Files.writeString(filePath, json);

        return filePath.toString();
    }

    public String exportResponseBody(HttpRequestResponse requestResponse) throws IOException {
        ensureExportDirectoryExists();

        LocalDateTime now = LocalDateTime.now();
        String filename = generateFilename(requestResponse.request(), now, "_body");
        Path filePath = Paths.get(EXPORT_DIR, filename);

        String body = requestResponse.response().bodyToString();
        Files.writeString(filePath, body);

        return filePath.toString();
    }

    private void ensureExportDirectoryExists() throws IOException {
        Path exportPath = Paths.get(EXPORT_DIR);
        if (!Files.exists(exportPath)) {
            Files.createDirectories(exportPath);
        }
    }

    private ExportedHttpExchange convertToExchange(HttpRequestResponse requestResponse, LocalDateTime timestamp) {
        ExportedRequest exportedRequest = convertRequest(requestResponse.request());
        ExportedResponse exportedResponse = convertResponse(requestResponse.response());

        return new ExportedHttpExchange(
                timestamp.format(TIMESTAMP_FORMATTER),
                exportedRequest,
                exportedResponse
        );
    }

    private ExportedRequest convertRequest(HttpRequest request) {
        Map<String, String> headers = new LinkedHashMap<>();
        for (HttpHeader header : request.headers()) {
            headers.put(header.name(), header.value());
        }

        return new ExportedRequest(
                request.method(),
                request.url(),
                request.path(),
                headers,
                request.bodyToString()
        );
    }

    private ExportedResponse convertResponse(HttpResponse response) {
        Map<String, String> headers = new LinkedHashMap<>();
        for (HttpHeader header : response.headers()) {
            headers.put(header.name(), header.value());
        }

        return new ExportedResponse(
                response.statusCode(),
                response.reasonPhrase(),
                headers,
                response.bodyToString()
        );
    }

    private String generateFilename(HttpRequest request, LocalDateTime timestamp) {
        return generateFilename(request, timestamp, "");
    }

    private String generateFilename(HttpRequest request, LocalDateTime timestamp, String suffix) {
        String path = request.path();
        String endpoint = extractEndpoint(path);
        String timestampStr = timestamp.format(FILENAME_FORMATTER);
        return timestampStr + "_" + endpoint + suffix + ".json";
    }

    private String extractEndpoint(String path) {
        if (path == null || path.isEmpty() || path.equals("/")) {
            return "root";
        }

        String cleanPath = path.split("\\?")[0];

        if (cleanPath.endsWith("/")) {
            cleanPath = cleanPath.substring(0, cleanPath.length() - 1);
        }

        int lastSlash = cleanPath.lastIndexOf('/');
        String endpoint = lastSlash >= 0 ? cleanPath.substring(lastSlash + 1) : cleanPath;

        endpoint = endpoint.replaceAll("[^a-zA-Z0-9_-]", "_");

        if (endpoint.isEmpty()) {
            return "root";
        }

        if (endpoint.length() > 50) {
            endpoint = endpoint.substring(0, 50);
        }

        return endpoint;
    }
}
