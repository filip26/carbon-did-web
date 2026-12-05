package com.apicatalog.did.web;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Map;

import com.apicatalog.did.Did;
import com.apicatalog.did.DidDocument;
import com.apicatalog.did.DidDocument.WithMetadata;

public class DidWebHttpLoader implements DidWebResolver.Loader {

    @FunctionalInterface
    public interface DocumentReader {
        Map<String, ?> read(InputStream is) throws IOException;
    }

    @FunctionalInterface
    public interface DocumentAdapter {
        DidDocument from(Did did, Map<String, ?> document);
    }

    private final DocumentReader reader;
    private final DocumentAdapter adapter;
    private final HttpClient httpClient;

    private Duration timeout;

    public DidWebHttpLoader(
            DocumentReader reader,
            DocumentAdapter adapter,
            HttpClient httpClient) {
        this.reader = reader;
        this.adapter = adapter;
        this.httpClient = httpClient;
        this.timeout = Duration.ofSeconds(1);
    }

    @Override
    public WithMetadata loadDocument(DidWeb did) {

        var request = HttpRequest.newBuilder(did.url()).GET().timeout(timeout).build();

        try {
            var response = httpClient.send(request, BodyHandlers.ofInputStream());

            if (response.statusCode() != 200) {
                throw new IllegalArgumentException();
            }

            try (var is = response.body()) {

                var map = reader.read(is);

                var doc = adapter.from(did.toDid(), map);

                return new WithMetadata(
                        DidWebMetadata.from(did, response),
                        doc);
            }

        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    public void timeout(Duration timeout) {
        this.timeout = timeout;
    }

    public Duration timeout() {
        return timeout;
    }
}
