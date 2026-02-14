# Burp Suite JSON Exporter for Claude Code Analysis

Export HTTP request/response data from Burp Suite Repeater to JSON files that can be analyzed by Claude Code.

## Project Structure

```
burp-json-exporter/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradle/wrapper/gradle-wrapper.properties
└── src/main/java/burp/jsonexporter/
    ├── BurpJsonExporter.java           # Extension entry point
    ├── ExportContextMenuProvider.java  # Right-click context menu
    ├── RequestResponseExporter.java    # JSON export logic
    └── model/
        ├── ExportedRequest.java
        ├── ExportedResponse.java
        └── ExportedHttpExchange.java
```

## Requirements

- Java 17+
- Burp Suite Professional or Community Edition

## Building

```bash
./gradlew clean jar
```

The JAR will be created at `build/libs/burp-json-exporter-1.0.0.jar`

## Installation

1. Open Burp Suite
2. Go to Extensions > Installed > Add
3. Select `build/libs/burp-json-exporter-1.0.0.jar`
4. Verify "JSON Exporter for Claude Code" appears in the loaded extensions

## Usage

1. Send a request in the Repeater tab
2. Right-click on the request/response panel
3. Select "Export to JSON for Claude Code"
4. Files are saved to `~/burp-exports/`

For bulk export, select multiple items in Proxy History or other tables and right-click.

## Output Format

Files are named with timestamp and endpoint: `2024-01-15_14-30-22_users.json`

```json
{
  "exportedAt": "2024-01-15T14:30:22",
  "request": {
    "method": "POST",
    "url": "https://api.example.com/users/123",
    "path": "/users/123",
    "headers": {
      "Content-Type": "application/json",
      "Authorization": "Bearer ..."
    },
    "body": "{\"name\": \"John\"}"
  },
  "response": {
    "statusCode": 200,
    "reasonPhrase": "OK",
    "headers": {
      "Content-Type": "application/json"
    },
    "body": "{\"success\": true}"
  }
}
```
