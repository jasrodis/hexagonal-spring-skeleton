package io.github.jasrodis.blueprint.customer.cdc.pact.consumer;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import au.com.dius.pact.core.model.annotations.PactDirectory;
import io.github.jasrodis.blueprint.customer.api.rest.CustomerResponse;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static io.github.jasrodis.blueprint.customer.api.rest.TestCustomerResponse.TEST_CUSTOMER_RESPONSE;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static io.github.jasrodis.blueprint.customer.api.TestWebUser.TEST_USER_TOKEN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@ExtendWith(PactConsumerTestExt.class)
@PactDirectory("src/contractTest/resources/customer/cdc/pact")
public class CustomerPactConsumerBTest {

    static final String BEARER_AUTH_REGEX = "Bearer [A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]*";
    static final String URI_WITH_ID_REGEX = "^/customers/[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}$";

    @Pact(consumer = "consumerB", provider = "customerAPI")
    public V4Pact getCustomer(PactBuilder builder) {
        return builder
                .usingLegacyDsl()
                .given("an existing customer")
                .uponReceiving("get existing customer interaction")
                .method("GET")
                .matchPath(URI_WITH_ID_REGEX, String.format("/customers/%s", TEST_CUSTOMER_ID))
                .matchHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE, APPLICATION_JSON_VALUE)
                .matchHeader(AUTHORIZATION, BEARER_AUTH_REGEX, TEST_USER_TOKEN)
                .willRespondWith()
                .status(200)
                .body(newJsonBody(object -> object
                    .uuid("id", TEST_CUSTOMER_ID.value())
                    .stringType("firstName", TEST_CUSTOMER_RESPONSE.firstName())
                    .stringType("lastName", TEST_CUSTOMER_RESPONSE.lastName())
                    .stringType("fullName", TEST_CUSTOMER_RESPONSE.fullName())).build())
                .toPact()
                .asV4Pact().get();
    }

    @Pact(consumer = "consumerB", provider = "customerAPI")
    public V4Pact getCustomer_noAuth(PactBuilder builder) {
        return builder
                .usingLegacyDsl()
                .given("an existing customer")
                .uponReceiving("get existing customer without authentication")
                .method("GET")
                .matchPath(URI_WITH_ID_REGEX, String.format("/customers/%s", TEST_CUSTOMER_ID))
                .willRespondWith()
                .status(401)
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

    @Test
    @PactTestFor(pactMethod = "getCustomer_noAuth")
    void getCustomer_whenNoAuth(MockServer mockServer) {
        RestTemplate restTemplate = templateWithoutAuth(mockServer);
        HttpClientErrorException e = assertThrows(HttpClientErrorException.class, () -> fetchCustomer(restTemplate));
        assertEquals(401, e.getStatusCode().value());
    }

    private CustomerResponse fetchCustomer(RestTemplate restTemplate) {
        return restTemplate.getForObject("/customers/{id}", CustomerResponse.class, TEST_CUSTOMER_ID);
    }

    private RestTemplate templateWithAuth(MockServer mockServer) {
        return new RestTemplateBuilder()
                .rootUri(mockServer.getUrl())
                .defaultHeader(AUTHORIZATION, TEST_USER_TOKEN)
                .defaultHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE)
                .build();
    }

    private RestTemplate templateWithoutAuth(MockServer mockServer) {
        return new RestTemplateBuilder()
                .rootUri(mockServer.getUrl())
                .build();
    }
}
