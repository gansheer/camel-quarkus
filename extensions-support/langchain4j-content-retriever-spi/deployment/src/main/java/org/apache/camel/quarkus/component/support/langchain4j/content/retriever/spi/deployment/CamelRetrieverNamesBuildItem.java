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
package org.apache.camel.quarkus.component.support.langchain4j.content.retriever.spi.deployment;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.quarkus.builder.item.MultiBuildItem;

/**
 * The names of every valid Camel retriever, declared in configuration or with {@code @Retriever}, and their
 * descriptions, so that the RAG bridge can check the retrievers its augmentors reference and build a language-model
 * query router over them. Multi, so a consumer gets an empty list when the {@code langchain4j-content-retriever}
 * extension is not present.
 */
public final class CamelRetrieverNamesBuildItem extends MultiBuildItem {

    private final Set<String> names;
    private final Map<String, String> descriptions;

    public CamelRetrieverNamesBuildItem(Set<String> names) {
        this(names, Map.of());
    }

    /** @param descriptions by retriever name; a retriever without a description has no entry */
    public CamelRetrieverNamesBuildItem(Set<String> names, Map<String, String> descriptions) {
        this.names = Set.copyOf(names);
        this.descriptions = Map.copyOf(descriptions);
    }

    public Set<String> getNames() {
        return names;
    }

    public Optional<String> getDescription(String name) {
        return Optional.ofNullable(descriptions.get(name));
    }
}
