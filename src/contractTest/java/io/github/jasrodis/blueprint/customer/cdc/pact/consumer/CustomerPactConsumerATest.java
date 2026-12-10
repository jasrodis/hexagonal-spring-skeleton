package io.github.jasrodis.blueprint.customer.cdc.pact.consumer;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import au.com.dius.pact.core.model.annotations.PactDirectory;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.api.rest.CustomerResponse;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static io.github.jasrodis.blueprint.customer.api.rest.TestCustomerResponse.TEST_CUSTOMER_RESPONSE;
import static io.github.jasrodis.blueprint.customer.api.rest.TestCustomerRequest.TEST_CUSTOMER_REQUEST;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.*;
import static io.github.jasrodis.blueprint.customer.api.TestWebUser.TEST_ADMIN_TOKEN;
import static io.github.jasrodis.blueprint.customer.api.TestWebUser.TEST_USER_TOKEN;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.TEXT_PLAIN_VALUE;

@ExtendWith(PactConsumerTestExt.class)
@PactDirectory("src/contractTest/resources/customer/cdc/pact")
public class CustomerPactConsumerATest {

    static final String BEARER_AUTH_REGEX = "Bearer [A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]*";
    static final String URI_WITH_ID_REGEX = "^/customers/[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}$";

    @Pact(consumer = "consumerA", provider = "customerAPI")
    public V4Pact getCustomer(PactBuilder builder) {
        return builder
                .usingLegacyDsl()
                .given("an existing customer")
                .uponReceiving("get existing customer interaction")
                .method("GET")
                .matchPath(URI_WITH_ID_REGEX, String.format("/customers/%s", TEST_CUSTOMER_ID))
                .matchHeader(AUTHORIZATION, BEARER_AUTH_REGEX, TEST_USER_TOKEN)
                .willRespondWith()
                .status(200)
                .matchHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE, APPLICATION_JSON_VALUE)
                .body(newJsonBody(object -> object
                    .uuid("id", TEST_CUSTOMER_ID.value())
                    .stringType("firstName", TEST_CUSTOMER_RESPONSE.firstName())
                    .stringType("lastName", TEST_CUSTOMER_RESPONSE.lastName())
                    .stringType("fullName", TEST_CUSTOMER_RESPONSE.fullName())).build())
                .toPact()
                .asV4Pact().get();
    }

    @Pact(consumer = "consumerA", provider = "customerAPI")
    public V4Pact addCustomer(PactBuilder builder) {
        return builder
                .usingLegacyDsl()
                .given("with default customer id")
                .uponReceiving("add new customer interaction")
                .method("POST")
                .path("/customers")
                .matchHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE, APPLICATION_JSON_VALUE)
                .matchHeader(AUTHORIZATION, BEARER_AUTH_REGEX, TEST_USER_TOKEN)
                .body(newJsonBody(object -> object
                        .stringType("firstName", TEST_CUSTOMER_REQUEST.firstName())
                        .stringType("lastName", TEST_CUSTOMER_REQUEST.lastName())).build())
                .willRespondWith()
                .status(201)
                .matchHeader(CONTENT_TYPE, TEXT_PLAIN_VALUE, TEXT_PLAIN_VALUE)
                .body(TEST_CUSTOMER_ID.toString(), TEXT_PLAIN_VALUE)
                .toPact()
                .asV4Pact().get();
    }

    @Pact(consumer = "consumerA", provider = "customerAPI")
    public V4Pact replaceCustomer(PactBuilder builder) {
        return builder
                .usingLegacyDsl()
                .given("an existing customer")
                .uponReceiving("replace existing customer interaction")
                .method("PUT")
                .matchPath(URI_WITH_ID_REGEX, String.format("/customers/%s", TEST_CUSTOMER_ID))
                .matchHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE, APPLICATION_JSON_VALUE)
                .matchHeader(AUTHORIZATION, BEARER_AUTH_REGEX, TEST_USER_TOKEN)
                .body(newJsonBody(object -> object
                    .stringType("firstName", TEST_CUSTOMER_REQUEST.firstName())
                    .stringType("lastName", TEST_CUSTOMER_REQUEST.lastName())).build())
                .willRespondWith()
                .status(204)
                .toPact()
                .asV4Pact().get();
    }

    @Pact(consumer = "consumerA", provider = "customerAPI")
    public V4Pact removeCustomer(PactBuilder builder) {
        return builder
                .usingLegacyDsl()
                .given("an existing customer")
                .uponReceiving("remove existing customer interaction")
                .method("DELETE")
                .matchPath(URI_WITH_ID_REGEX, String.format("/customers/%s", TEST_CUSTOMER_ID))
                .matchHeader(AUTHORIZATION, BEARER_AUTH_REGEX, TEST_ADMIN_TOKEN)
                .willRespondWith()
                .status(204)
                .toPact()
                .asV4Pact().get();
    }

    @Test
    @PactTestFor(pactMethod = "getCustomer")
    void getCustomer_whenExists(MockServer mockServer) {
        RestTemplate restTemplate = templateWithAuth(mockServer);
        CustomerResponse result = fetchCustomer(restTemplate);
        Assertions.assertThat(result).isEqualTo(TEST_CUSTOMER_RESPONSE);
    }

    private CustomerResponse fetchCustomer(RestTemplate restTemplate) {
        return restTemplate.getForObject("/customers/{id}", CustomerResponse.class, TEST_CUSTOMER_ID);
    }

    @Test
    @PactTestFor(pactMethod = "addCustomer")
    void addCustomer(MockServer mockServer) {
        CustomerId result = CustomerId.parse(templateWithAuth(mockServer).postForObject("/customers", TEST_CUSTOMER_REQUEST, String.class));
        Assertions.assertThat(result).isEqualTo(TEST_CUSTOMER_ID);
    }

    @Test
    @PactTestFor(pactMethod = "replaceCustomer")
    void replaceCustomer(MockServer mockServer) {
        templateWithAuth(mockServer).put("/customers/{id}", TEST_CUSTOMER_REQUEST, TEST_CUSTOMER_ID);
    }

    @Test
    @PactTestFor(pactMethod = "removeCustomer")
    void removeCustomer(MockServer mockServer) {
        templateWithAuthElevatedMode(mockServer).delete("/customers/{id}", TEST_CUSTOMER_ID);
    }

    private RestTemplate templateWithAuth(MockServer mockServer) {
        return new RestTemplateBuilder()
                .rootUri(mockServer.getUrl())
                .defaultHeader(AUTHORIZATION, TEST_USER_TOKEN)
                .defaultHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE)
                .build();
    }

    private RestTemplate templateWithAuthElevatedMode(MockServer mockServer) {
        return new RestTemplateBuilder()
                .rootUri(mockServer.getUrl())
                .defaultHeader(AUTHORIZATION, TEST_ADMIN_TOKEN)
                .defaultHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE)
                .build();
    }
}
