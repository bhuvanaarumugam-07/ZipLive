import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;

public class Main {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        System.out.println("ZipLive Started at http://localhost:8080");

        server.createContext("/", exchange -> {
            try {
                byte[] file = Files.readAllBytes(Paths.get("./index.html"));
                exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, file.length);
                exchange.getResponseBody().write(file);
            } catch (Exception e) {}
            exchange.close();
        });

        server.createContext("/upload", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                String siteName = "site-" + System.currentTimeMillis();
                Files.createDirectories(Paths.get("sites/" + siteName));
                byte[] data = exchange.getRequestBody().readAllBytes();
                Files.write(Paths.get("sites/" + siteName + "/website.zip"), data);
                String hostUrl = "http://localhost:8080/sites/" + siteName;
                String json = "{\"hostUrl\":\"" + hostUrl + "\"}";
                exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(200, json.length());
                exchange.getResponseBody().write(json.getBytes());
                System.out.println("New Site Hosted on ZipLive: " + siteName);
            }
            exchange.close();
        });

        server.setExecutor(null);
        server.start();
    }
}