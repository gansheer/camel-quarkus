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
package org.apache.camel.quarkus.component.langchain4j.content.retriever.deployment;

import java.util.List;

import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import io.quarkus.arc.Arc;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.literal.NamedLiteral;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.quarkus.component.langchain4j.content.retriever.Retriever;
import org.apache.camel.quarkus.component.langchain4j.content.retriever.RetrieverSpec;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

/**
 * A description, in configuration or on @Retriever, is build-time metadata: it leaves the retriever and the runtime
 * configuration untouched.
 */
class RetrieverDescriptionTest {

    @RegisterExtension
    static final QuarkusExtensionTest CONFIG = new QuarkusExtensionTest()
            .withApplicationRoot(jar -> jar.addClasses(Routes.class, Described.class))
            .overrideConfigKey("quarkus.camel.langchain4j.retriever.orders.uri", "direct:orders")
            .overrideConfigKey("quarkus.camel.langchain4j.retriever.orders.description", "The customer's orders");

    @Test
    void describedRetrieversRetrieve() {
        Assertions.assertEquals("orders", retrieve("orders"));
        Assertions.assertEquals("kb", retrieve("kb"));
    }

    private static String retrieve(String name) {
        ContentRetriever retriever = Arc.container().instance(ContentRetriever.class, NamedLiteral.of(name)).get();
        List<Content> contents = retriever.retrieve(Query.from("question"));
        Assertions.assertEquals(1, contents.size());
        return contents.get(0).textSegment().text();
    }

    @ApplicationScoped
    public static class Described {
        @Retriever(value = "kb", description = "Support articles")
        RetrieverSpec kb() {
            return RetrieverSpec.endpoint("direct:kb");
        }
    }

    @ApplicationScoped
    public static class Routes extends RouteBuilder {
        @Override
        public void configure() {
            from("direct:orders").setBody(constant("orders"));
            from("direct:kb").setBody(constant("kb"));
        }
    }
}
