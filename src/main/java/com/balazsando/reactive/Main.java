package com.balazsando.reactive;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Main {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        long ts = System.currentTimeMillis();
        CompletableFuture.supplyAsync(
                () -> HttpRequest.newBuilder()
                        .uri(URI.create("https://www.google.com"))
                        .GET()
                        .build())

            .thenCompose(request -> {
                HttpClient client = HttpClient.newHttpClient();
                return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
            })

            .exceptionally(error -> {
                error.printStackTrace();
                return null;
            })

            .thenApply(response -> response != null ? response.body() : "Request failed.")
            .get();

        System.out.println(System.currentTimeMillis() - ts);
    }
}
