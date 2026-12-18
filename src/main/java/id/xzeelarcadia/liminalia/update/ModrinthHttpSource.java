/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.update;

import com.google.gson.JsonArray;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public final class ModrinthHttpSource implements UpdateService.Source {
    public static final URI API_V2 = URI.create("https://api.modrinth.com/v2/");
    public static final int MAX_BYTES = 1_048_576;

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);
    private static final String LOADER = "fabric";

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build();
    private final URI base;
    private final String userAgent;

    public ModrinthHttpSource(URI base, String userAgent) {
        this.base = base;
        this.userAgent = userAgent;
    }

    @Override
    public List<ModrinthVersion> versions(String slug, String minecraftVersion) throws IOException, InterruptedException {
        URI uri = base.resolve("project/" + slug + "/version?loaders=" + encode(LOADER)
                + "&game_versions=" + encode(minecraftVersion) + "&include_changelog=false");
        HttpRequest request = HttpRequest.newBuilder(uri)
                .GET()
                .timeout(REQUEST_TIMEOUT)
                .header("User-Agent", userAgent)
                .header("Accept", "application/json")
                .build();
        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        try (InputStream body = response.body()) {
            if (response.statusCode() != 200) {
                throw new IOException("Modrinth answered HTTP " + response.statusCode());
            }
            byte[] bytes = body.readNBytes(MAX_BYTES + 1);
            if (bytes.length > MAX_BYTES) {
                throw new IOException("Modrinth response exceeds " + MAX_BYTES + " bytes");
            }
            return ModrinthParser.parse(new String(bytes, StandardCharsets.UTF_8));
        }
    }

    private static String encode(String value) {
        JsonArray array = new JsonArray();
        array.add(value);
        return URLEncoder.encode(array.toString(), StandardCharsets.UTF_8);
    }
}
