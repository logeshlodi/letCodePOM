package org.letcode.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * A tiny web server, built into the JDK, that serves the local practice pages from the classpath.
 *
 * <p>Why not open the files with file:///? Browsers treat file pages as a special, locked-down
 * origin: download links are ignored, some frame and window behaviour differs, and nothing about
 * it looks like a real site. Serving the same files over http://localhost behaves like a real
 * website, needs no install, and starts in milliseconds on a free port the first time a test
 * asks for a page.
 */
final class LocalPracticeServer {

    private static final String ROOT = "practice-site";
    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8",
            "txt", "text/plain; charset=utf-8",
            "pdf", "application/pdf",
            "xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private static String baseUrl;

    private LocalPracticeServer() {
    }

    /** The address of the server, for example http://localhost:51234/, starting it on first use. */
    static synchronized String baseUrl() {
        if (baseUrl == null) {
            baseUrl = start();
        }
        return baseUrl;
    }

    private static String start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/", LocalPracticeServer::serve);
            server.start();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(0)));
            return "http://localhost:" + server.getAddress().getPort() + "/";
        } catch (IOException e) {
            throw new UncheckedIOException("Could not start the local practice server", e);
        }
    }

    private static void serve(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.contains("..")) {
            send(exchange, 400, "text/plain", "Bad path".getBytes());
            return;
        }
        String resource = ROOT + (path.endsWith("/") ? path + "index.html" : path);
        try (InputStream in = LocalPracticeServer.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                send(exchange, 404, "text/plain", ("Not found: " + path).getBytes());
                return;
            }
            String extension = resource.substring(resource.lastIndexOf('.') + 1);
            send(exchange, 200, TYPES.getOrDefault(extension, "application/octet-stream"), in.readAllBytes());
        }
    }

    private static void send(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
