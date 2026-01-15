package de.pano.circlesurvivalplugin.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import de.pano.circlesurvivalplugin.model.ApiRequestSyncResponse;
import de.pano.circlesurvivalplugin.model.TwitchUser;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TwitchServerApiClient {
    private final static String REQUEST_SYNC_URL = "/request-sync/";
    private final static String REQUEST_USER_URL = "/request-user/";
    private final static String DELETE_USER_URL = "/delete-user/";
    private final String apiUrl;
    private final String apiKey;

    public TwitchServerApiClient(String apiUrl, String apiKey) {
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
    }

    public String getConnectString(final String minecraftUuid) throws IOException, URISyntaxException, InterruptedException {
        final var response = sendGetRequest(REQUEST_SYNC_URL + minecraftUuid);
        ObjectMapper mapper = new ObjectMapper();
        final var apiResponse = mapper.readValue(response, ApiRequestSyncResponse.class);
        return apiResponse.getConnectionString();
    }

    public TwitchUser getStatus(final String minecraftUuid) throws IOException, URISyntaxException, InterruptedException {
        final var response = sendGetRequest(REQUEST_USER_URL + minecraftUuid);
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response, TwitchUser.class);
    }

    public void sendCancelRequest(final String minecraftUuid) throws IOException, URISyntaxException, InterruptedException {
        sendDeleteRequest(DELETE_USER_URL + minecraftUuid);
    }

    private String sendGetRequest(final String requestedService) throws IOException, InterruptedException, URISyntaxException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(this.apiUrl + requestedService))
                .header("Authentication", this.apiKey)
                .GET()
                .build();

        return handleServerResponse(client.send(request, HttpResponse.BodyHandlers.ofString()));
    }

    private void sendDeleteRequest(final String requestedService) throws IOException, InterruptedException, URISyntaxException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(this.apiUrl + requestedService))
                .header("Authentication", this.apiKey)
                .DELETE()
                .build();
        handleServerResponse(client.send(request, HttpResponse.BodyHandlers.ofString()));
    }

    private String handleServerResponse(final HttpResponse<String> response) {
        if (response.statusCode() == 200) {
            return response.body();
        } else {
            System.out.println("Failed: " + response.statusCode());
        }
        throw new RuntimeException("Could not get Response from server");
    }
}
