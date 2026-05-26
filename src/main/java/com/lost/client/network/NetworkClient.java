package com.lost.client.network;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.prefs.Preferences;

public class NetworkClient {
    private String baseUrl;
    private final HttpClient client;
    private static final String PREF_SERVER_IP = "server_ip";
    
    // Auth state
    private String jwtToken;
    private Long playerId;
    private String username;
    private String userRole;

    public NetworkClient() {
        this.client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        
        // Load saved server IP, default to localhost
        Preferences prefs = Preferences.userNodeForPackage(NetworkClient.class);
        String savedIp = prefs.get(PREF_SERVER_IP, "localhost");
        setServerAddress(savedIp);
    }

    public void setServerAddress(String hostOrIp) {
        if (hostOrIp == null || hostOrIp.trim().isEmpty()) {
            hostOrIp = "localhost";
        }
        
        String ipStr = hostOrIp.trim();
        // Save to preferences
        Preferences prefs = Preferences.userNodeForPackage(NetworkClient.class);
        prefs.put(PREF_SERVER_IP, ipStr);
        
        String clean = ipStr;
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) {
            if (!clean.contains(":")) {
                clean = clean + ":8080";
            }
            clean = "http://" + clean;
        }
        if (!clean.endsWith("/api")) {
            clean = clean + "/api";
        }
        this.baseUrl = clean;
    }

    public String getServerAddress() {
        Preferences prefs = Preferences.userNodeForPackage(NetworkClient.class);
        return prefs.get(PREF_SERVER_IP, "localhost");
    }

    public boolean login(String user, String pass) {
        try {
            String json = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", user, pass);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/players/login"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Parse extremely simple JSON manually (or use Jackson if we want)
                String body = response.body();
                this.jwtToken = extractJsonString(body, "token");
                this.username = extractJsonString(body, "username");
                this.userRole = extractJsonString(body, "role");
                
                String idStr = extractJsonString(body, "playerId");
                if (idStr != null && !idStr.isEmpty()) {
                    // It might be parsed as number in raw json without quotes.
                    // This is a naive parser. Let's handle both.
                    this.playerId = Long.parseLong(idStr.replaceAll("[^0-9]", ""));
                }
                return true;
            } else {
                System.out.println("Login failed: " + response.body());
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean register(String user, String pass, String email) {
        try {
            String json = String.format("{\"username\":\"%s\",\"password\":\"%s\",\"email\":\"%s\"}", user, pass, email);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/players/register"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String extractJsonString(String json, String key) {
        // Very basic json extraction assuming flat JSON like {"key":"value", "key2": 123}
        String search = "\"" + key + "\":";
        int index = json.indexOf(search);
        if (index == -1) return null;
        
        int start = index + search.length();
        int end;
        if (json.charAt(start) == '\"') {
            start++; // skip quote
            end = json.indexOf("\"", start);
        } else {
            // it's a number or boolean
            end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
        }
        return json.substring(start, end).trim();
    }

    // Getters for player state
    public Long getPlayerId() { return playerId; }
    public String getUsername() { return username; }
    public String getUserRole() { return userRole; }
    public String getJwtToken() { return jwtToken; }
    public boolean isLoggedIn() { return jwtToken != null && !jwtToken.isEmpty(); }

    public boolean saveGame(int currentLevel, int health, double sanity, double x, double y) {
        if (!isLoggedIn()) return false;
        try {
            String json = String.format(
                "{\"playerId\":%d,\"currentLevel\":%d,\"health\":%d,\"sanity\":%s,\"positionX\":%s,\"positionY\":%s}",
                playerId, currentLevel, health, String.valueOf(sanity), String.valueOf(x), String.valueOf(y)
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/saves"))
                    .header("Content-Type", "application/json")
                    // If we add JWT filter later: .header("Authorization", "Bearer " + jwtToken)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getSaves() {
        if (!isLoggedIn()) return "[]";
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/saves/" + playerId))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return response.body();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "[]";
    }

    // Legacy method stubs so existing code compiles before we refactor Multiplayer
    public void connect(String host) { System.out.println("Legacy connect called - ignored"); }
    public void setOnMapReceived(Runnable callback) { System.out.println("Legacy setOnMapReceived called - ignored"); }
    public void sendMessage(String msg) { System.out.println("Legacy sendMessage called: " + msg); }
}
