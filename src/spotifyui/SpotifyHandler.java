package spotifyui;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SpotifyHandler {

    String clientId = "d2de0675ae03470a94fd2cf7919b5236";
    String clientSecret = "0d4fa4b4a15e4315b1db71b4c4dc10ec";
    // 1. Base64 encode "client_id:client_secret"
    String auth = clientId + ":" + clientSecret;
    String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
    String accessToken;

    public void authenticator(String[] args) throws Exception {

        // 2. Build the POST request
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://accounts.spotify.com/api/token"))
                .header("Authorization", "Basic " + encodedAuth)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials"))
                .build();

        // 3. Send the request and get the JSON response
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            String responseBody = response.body();
            System.out.println("Response JSON: " + responseBody);
            // Parse "access_token" from responseBody using a JSON library like Jackson or Gson
            Pattern pattern = Pattern.compile("\"access_token\"\\s*:\\s*\"([^\"]+)\"");
            Matcher matcher = pattern.matcher(responseBody);

            if (matcher.find()) {
                accessToken = matcher.group(1);
                System.out.println("Access Token: " + accessToken);
            }
        } else {
            System.out.println("Error: " + response.statusCode() + " - " + response.body());
        }

    }

    public void RetrievePlaylists() throws Exception {

        // Build the GET request
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.spotify.com/v1/me/playlists"))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        // 3. Send the request and get the JSON response
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            String responseBody = response.body();
            System.out.println("Response JSON: " + responseBody);
        } else {
            System.out.println("Error: " + response.statusCode() + " - " + response.body());
        }

    }

    public static void main(String[] args) {
        SpotifyHandler handler = new SpotifyHandler();

        try {
            System.out.println("Authenticating...");
            handler.authenticator(args);

            System.out.println("\nRetrieving playlists...");
            handler.RetrievePlaylists();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
