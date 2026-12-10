package io.github.jasrodis.blueprint.customer.api.rest;

import io.github.jasrodis.blueprint.customer.application.CustomerUseCases;
import io.github.jasrodis.blueprint.customer.domain.CustomerAlreadyExistException;
import io.github.jasrodis.blueprint.customer.domain.CustomerNotFoundException;
import io.github.jasrodis.blueprint.config.web.ErrorHandlingConfiguration;
import io.github.jasrodis.blueprint.config.security.MethodSecurityConfiguration;
import io.github.jasrodis.blueprint.config.web.WebSecurityConfiguration;
import io.github.jasrodis.blueprint.customer.config.web.CustomerApiConfiguration;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static io.github.jasrodis.blueprint.customer.api.TestWebUser.TEST_USER_TOKEN;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Security and error mapping of the API, without a database. */
@ActiveProfiles("test")
@WebMvcTest(CustomerController.class)
@ContextConfiguration(classes = {CustomerApiConfiguration.class, WebSecurityConfiguration.class,
        ErrorHandlingConfiguration.class, MethodSecurityConfiguration.class, CustomerApiSecurityTest.MeterConfiguration.class})
class CustomerApiSecurityTest {

    @TestConfiguration
    static class MeterConfiguration {
        @Bean
        MeterRegistry meterRegistry() {
            return new SimpleMeterRegistry();
        }
    }

    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    CustomerUseCases service;

    @Test
    void should_reject_a_request_without_token() throws Exception {
        mockMvc.perform(get("/customers/{id}", TEST_CUSTOMER_ID)).andExpect(status().isUnauthorized());
    }

    @Test
    void should_reject_a_token_with_a_bad_signature() throws Exception {
        mockMvc.perform(get("/customers/{id}", TEST_CUSTOMER_ID).header(AUTHORIZATION, "Bearer a.b.c"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void should_return_not_found_as_problem_detail() throws Exception {
        when(service.get(any())).thenThrow(new CustomerNotFoundException(TEST_CUSTOMER_ID));

        mockMvc.perform(get("/customers/{id}", TEST_CUSTOMER_ID).header(AUTHORIZATION, TEST_USER_TOKEN))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Customer not found"));
    }

    @Test
    void should_return_bad_request_when_customer_exists() throws Exception {
        when(service.register(any())).thenThrow(new CustomerAlreadyExistException(new io.github.jasrodis.blueprint.customer.domain.CustomerName("John", "Doe")));

        mockMvc.perform(post("/customers").header(AUTHORIZATION, TEST_USER_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"John\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Customer exists"));
    }
}
