package com.corp.kb.service;

import com.corp.kb.config.ChromaConfig;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ChromaDB v2 API client.
 *
 * All paths follow the v2 layout:
 *   /api/v2/tenants/{tenant}/databases/{database}/collections[/{id}/...]
 *
 * Default tenant  = "default_tenant"
 * Default database = "default_database"
 *
 * These match the defaults ChromaDB ships with and can be overridden in
 * application.yml:  chroma.tenant / chroma.database
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VectorStoreService {

    @Qualifier("chromaWebClient")
    private final WebClient chromaWebClient;
    private final ChromaConfig.ChromaProperties chromaProperties;

    private String collectionId;

    /**
     * EndPoint for chromaDB: /api/v2/tenants/{tenant}/databases/{db}/collections
     */
    private String collectionsBase() {
        return "/api/v2/tenants/" + chromaProperties.getTenant()
                + "/databases/" + chromaProperties.getDatabase()
                + "/collections";
    }

    /**
     *  EndPoint for chromaDB: /api/v2/tenants/{tenant}/databases/{db}/collections/{collectionId}
     */
    private String collectionPath() {
        return collectionsBase() + "/" + collectionId;
    }

    @PostConstruct
    public void initCollection() {
        try {
            // Try to create: ChromaDB v2 returns 409 if it already exists
            Map<String, Object> body = Map.of("name", chromaProperties.getCollectionName());

            @SuppressWarnings("unchecked")
            Map<String, Object> response = chromaWebClient.post()
                    .uri(collectionsBase())
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null) {
                collectionId = (String) response.get("id");
                log.info("ChromaDB v2 collection created: id={}", collectionId);
            }
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().value() == 409 || e.getStatusCode().value() == 422) {
                // If Already exists then fetch it
                collectionId = fetchCollectionId();
                log.info("ChromaDB v2 collection already exists: id={}", collectionId);
            } else {
                log.warn("ChromaDB not available at startup ({}): {}", e.getStatusCode(), e.getMessage());
            }
        } catch (Exception e) {
            log.warn("ChromaDB not available at startup: {}", e.getMessage());
        }
    }

    private String fetchCollectionId() {
        @SuppressWarnings("unchecked")
        Map<String, Object> resp = chromaWebClient.get()
                .uri(collectionsBase() + "/" + chromaProperties.getCollectionName())
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        if (resp == null) throw new RuntimeException("ChromaDB collection not found");
        return (String) resp.get("id");
    }

    public void upsert(String id, List<Double> embedding, String content, Map<String, String> metadata) {
        ensureCollectionId();
        Map<String, Object> body = Map.of(
                "ids",        List.of(id),
                "embeddings", List.of(embedding),
                "documents",  List.of(content),
                "metadatas",  List.of(metadata)
        );
        chromaWebClient.post()
                .uri(collectionPath() + "/upsert")
                .bodyValue(body)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    public List<QueryResult> query(List<Double> embedding, int nResults) {
        ensureCollectionId();
        Map<String, Object> body = Map.of(
                "query_embeddings", List.of(embedding),
                "n_results",        nResults,
                "include",          List.of("documents", "metadatas", "distances")
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> response = chromaWebClient.post()
                .uri(collectionPath() + "/query")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null) return List.of();

        @SuppressWarnings("unchecked")
        List<List<String>> documentsList = (List<List<String>>) response.get("documents");
        @SuppressWarnings("unchecked")
        List<List<Map<String, String>>> metadatasList = (List<List<Map<String, String>>>) response.get("metadatas");

        if (documentsList == null || documentsList.isEmpty()) return List.of();

        List<String> docs  = documentsList.get(0);
        List<Map<String, String>> metas = (metadatasList != null && !metadatasList.isEmpty())
                ? metadatasList.get(0) : List.of();

        List<QueryResult> results = new ArrayList<>();
        for (int i = 0; i < docs.size(); i++) {
            Map<String, String> meta = i < metas.size() ? metas.get(i) : Map.of();
            results.add(new QueryResult(docs.get(i), meta));
        }
        return results;
    }

    public void deleteByIds(List<String> ids) {
        if (ids.isEmpty()) return;
        ensureCollectionId();
        chromaWebClient.post()
                .uri(collectionPath() + "/delete")
                .bodyValue(Map.of("ids", ids))
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    private void ensureCollectionId() {
        if (collectionId == null) {
            collectionId = fetchCollectionId();
        }
    }

    public record QueryResult(String content, Map<String, String> metadata) {}
}
