package com.apicatalog.did.web;

import java.util.Map;

import com.apicatalog.did.DidDocument;
import com.apicatalog.did.DidDocument.Relationship;
import com.apicatalog.did.DidUrl;
import com.apicatalog.did.method.VerificationMethod;

/**
 * A resolver implementation for the {@code did:web} method.
 *
 */
public final class DidWebResolver implements
        VerificationMethod.Resolver,
        DidDocument.Resolver {

    @FunctionalInterface
    public interface Loader {
        DidDocument.WithMetadata loadDocument(DidWeb did);
    }

    public static final String DID_1_1_CONTEXT = "https://www.w3.org/ns/did/v1.1";

    private final Loader loader;

    public DidWebResolver(
            Loader loader) {
        this.loader = loader;
    }

    @Override
    public DidDocument.WithMetadata resolve(DidUrl url, Map<String, Object> options) {

        if (!DidWeb.isDidWeb(url)) {
            throw new IllegalArgumentException();
        }

        if (url.query() != null || url.path() != null) {
            throw new IllegalArgumentException();
        }

        var didWeb = DidWeb.from(url.methodSpecificId());

        return loader.loadDocument(didWeb);
    }

    @Override
    public VerificationMethod resolveMethod(DidUrl url, Relationship rel, Map<String, Object> options) {

        if (url.fragment() == null || url.fragment().isBlank()) {
            throw new IllegalArgumentException();
        }

        var resolution = resolve(url, options);

        if (resolution.metadata() != null) {
            if (resolution.metadata().isDeactivated()) {
                return null;
            }
        }

        return resolution.document().findMethod(url, rel).orElse(null);
    }
}
