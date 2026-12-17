/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.camel.quarkus.component.langchain4j.embeddingstore.deployment;

import java.util.List;
import java.util.Map;

import io.quarkus.runtime.configuration.ConfigurationException;
import org.apache.camel.quarkus.component.langchain4j.embeddingstore.RagBridgeConfig.Router;
import org.apache.camel.quarkus.component.langchain4j.embeddingstore.RagBridgeConfig.RouterFallback;
import org.apache.camel.quarkus.component.langchain4j.embeddingstore.deployment.Langchain4jEmbeddingstoreRagProcessor.AugmentorDefinition;
import org.apache.camel.quarkus.component.langchain4j.embeddingstore.deployment.Langchain4jEmbeddingstoreRagProcessor.RouterDefinition;
import org.junit.jupiter.api.Test;

import static org.apache.camel.quarkus.component.langchain4j.embeddingstore.deployment.Langchain4jEmbeddingstoreRagProcessor.validateRouting;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RagAugmentorRoutingValidationTest {

    private static final Map<String, String> DESCRIBED = Map.of("orders", "Orders", "kb", "Support articles");

    private static AugmentorDefinition augmentor(String store, List<String> retrievers, RouterDefinition router) {
        return new AugmentorDefinition(store, null, false, retrievers, router);
    }

    private static RouterDefinition languageModel(RouterFallback fallback, String storeDescription) {
        return new RouterDefinition(Router.LANGUAGE_MODEL, null, fallback, storeDescription);
    }

    private static String failure(AugmentorDefinition def, Map<String, String> descriptions) {
        return assertThrows(ConfigurationException.class, () -> validateRouting("a", def, descriptions)).getMessage();
    }

    @Test
    void defaultRouterNeedsNoDescription() {
        assertDoesNotThrow(() -> validateRouting("a",
                augmentor("store", List.of("orders"), RouterDefinition.DEFAULT), Map.of()));
    }

    @Test
    void describedLanguageModelRouterIsValid() {
        assertDoesNotThrow(() -> validateRouting("a",
                augmentor("store", List.of("orders", "kb"), languageModel(RouterFallback.FAIL, "Policies")),
                DESCRIBED));
    }

    @Test
    void languageModelRouterWithoutFallbackFailsTheBuild() {
        String message = failure(augmentor(null, List.of("orders"), languageModel(null, null)), DESCRIBED);
        assertTrue(message.contains("quarkus.camel.langchain4j.rag.augmentors.a.router-fallback"), message);
    }

    @Test
    void undescribedSourcesFailTheBuild() {
        String message = failure(augmentor("store", List.of("orders", "typo-free"),
                languageModel(RouterFallback.ROUTE_TO_ALL, null)), DESCRIBED);
        assertTrue(message.contains("quarkus.camel.langchain4j.rag.augmentors.a.embedding-store-description"),
                message);
        assertTrue(message.contains("quarkus.camel.langchain4j.retriever.typo-free.description"), message);
        assertTrue(!message.contains("retriever.orders.description"), message);
    }

    @Test
    void routerSettingsWithDefaultRouterFailTheBuild() {
        String message = failure(augmentor("store", List.of(),
                new RouterDefinition(Router.DEFAULT, "router", RouterFallback.FAIL, "Policies")), Map.of());
        assertTrue(message.contains("router-model-name"), message);
        assertTrue(message.contains("router-fallback"), message);
        assertTrue(message.contains("embedding-store-description"), message);
        assertTrue(message.contains("router=language-model"), message);
    }

    @Test
    void storeDescriptionWithoutStoreFailsTheBuild() {
        String message = failure(augmentor(null, List.of("orders"), languageModel(RouterFallback.FAIL, "Policies")),
                DESCRIBED);
        assertTrue(message.contains("embedding-store-description without .embedding-store-name"), message);
    }
}
