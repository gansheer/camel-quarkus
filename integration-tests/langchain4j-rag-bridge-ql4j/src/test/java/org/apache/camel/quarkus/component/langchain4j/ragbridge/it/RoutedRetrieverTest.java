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
package org.apache.camel.quarkus.component.langchain4j.ragbridge.it;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

/**
 * A configured augmentor routing with a language model over a configured and a {@code @Retriever} retriever, each
 * described. No {@code @QuarkusIntegrationTest} counterpart: the profile changes build-time configuration.
 */
@QuarkusTest
@TestProfile(RoutedRetrieverProfile.class)
class RoutedRetrieverTest {

    @Test
    void routerPicksTheDescribedSource() {
        // the router model picks the source described as support articles
        RestAssured.given()
                .queryParam("customerId", "c-42")
                .body("Is my order delayed?")
                .post("/content-retriever/configured-chat")
                .then()
                .statusCode(200)
                .body(allOf(
                        containsString("KB article matching 'Is my order delayed?'"),
                        containsString("camel_retrieval_source: kb-builder"),
                        not(containsString("camel_retrieval_source: orders-config")),
                        not(containsString("customer: c-42"))));
    }
}
