/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import com.sun.net.httpserver.HttpServer;
import id.xzeelarcadia.liminalia.update.ModrinthHttpSource;
import id.xzeelarcadia.liminalia.update.ModrinthVersion;
import id.xzeelarcadia.liminalia.update.VersionType;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModrinthHttpSourceTest {
    private static final String AGENT = "Xzeel/Liminalia/test (https://example.invalid)";

    private interface Check {
        void run(ModrinthHttpSource source, List<String> requests) throws Exception;
    }

    private static void serve(int status, byte[] body, Check check) throws Exception {
        List<String> requests = new ArrayList<>();
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/v2/", exchange -> {
            requests.add(exchange.getRequestURI().getRawPath() + "?" + exchange.getRequestURI().getRawQuery()
                    + "|" + exchange.getRequestHeaders().getFirst("User-Agent"));
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
            if (body.length > 0) {
                try (OutputStream stream = exchange.getResponseBody()) {
                    stream.write(body);
                }
            }
            exchange.close();
        });
        server.start();
        try {
            URI base = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/v2/");
            check.run(new ModrinthHttpSource(base, AGENT), requests);
        } finally {
            server.stop(0);
        }
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void sendsFilteredRequestWithIdentifyingUserAgent() throws Exception {
        String body = "[{\"id\":\"v1\",\"version_number\":\"1.3.2\",\"version_type\":\"release\","
                + "\"game_versions\":[\"26.3\"],\"loaders\":[\"fabric\"]}]";
        serve(200, bytes(body), (source, requests) -> {
            List<ModrinthVersion> versions = source.versions("liminalia", "26.3");
            assertEquals(1, versions.size());
            assertEquals(VersionType.RELEASE, versions.getFirst().type());
            assertEquals(1, requests.size());
            assertEquals("/v2/project/liminalia/version?loaders=%5B%22fabric%22%5D&game_versions=%5B%2226.3%22%5D"
                    + "&include_changelog=false|" + AGENT, requests.getFirst());
        });
    }

    @Test
    void nonOkStatusesAreErrors() throws Exception {
        for (int status : new int[]{404, 410, 429, 500}) {
            serve(status, bytes("{}"), (source, _) -> assertThrows(IOException.class, () -> source.versions("liminalia", "26.3")));
        }
    }

    @Test
    void oversizedBodiesAreRejected() throws Exception {
        byte[] big = new byte[ModrinthHttpSource.MAX_BYTES + 10];
        java.util.Arrays.fill(big, (byte) ' ');
        serve(200, big, (source, _) -> assertThrows(IOException.class, () -> source.versions("liminalia", "26.3")));
    }

    @Test
    void malformedBodyFailsAsRuntimeException() throws Exception {
        serve(200, bytes("<html>"), (source, _) -> assertThrows(RuntimeException.class, () -> source.versions("liminalia", "26.3")));
    }

    @Test
    void refusedConnectionIsAnIoError() {
        ModrinthHttpSource source = new ModrinthHttpSource(URI.create("http://127.0.0.1:1/v2/"), AGENT);
        assertThrows(IOException.class, () -> source.versions("liminalia", "26.3"));
        assertTrue(ModrinthHttpSource.API_V2.toString().startsWith("https://api.modrinth.com/"));
    }
}
