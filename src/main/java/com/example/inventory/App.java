package com.example.inventory;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

public class App {
    private static final String PRODUCTS_JSON = """
            [
              {"sku":"COFFEE-001","name":"Coffee Beans","quantity":42},
              {"sku":"TEA-002","name":"Green Tea","quantity":18},
              {"sku":"MUG-003","name":"Travel Mug","quantity":7}
            ]
            """;

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", App::handleRequest);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();

        System.out.println("Inventory service listening on port " + port);
    }

    static String productsJson() {
        return PRODUCTS_JSON;
    }

    private static void handleRequest(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            respond(exchange, 405, "text/plain; charset=utf-8", "Method not allowed");
            return;
        }

        switch (exchange.getRequestURI().getPath()) {
            case "/":
                String hostname = System.getenv().getOrDefault("HOSTNAME", "local");
                respond(
                        exchange,
                        200,
                        "application/json; charset=utf-8",
                        "{\"service\":\"inventory-service\",\"host\":\"" + hostname + "\"}"
                );
                break;
            case "/health":
                respond(exchange, 200, "application/json; charset=utf-8", "{\"status\":\"UP\"}");
                break;
            case "/api/products":
                respond(exchange, 200, "application/json; charset=utf-8", productsJson());
                break;
            default:
                respond(exchange, 404, "text/plain; charset=utf-8", "Not found");
        }
    }

    private static void respond(
            HttpExchange exchange,
            int status,
            String contentType,
            String body
    ) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }
}
