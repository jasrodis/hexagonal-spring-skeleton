package io.github.jasrodis.blueprint.customer.api.rest;

import tools.jackson.databind.ObjectMapper;
import io.github.jasrodis.blueprint.config.web.ErrorHandlingConfiguration;
import io.github.jasrodis.blueprint.config.security.MethodSecurityConfiguration;
import io.github.jasrodis.blueprint.config.web.WebSecurityConfiguration;
import io.github.jasrodis.blueprint.config.web.WebValidationConfiguration;
import io.github.jasrodis.blueprint.customer.config.web.CustomerApiConfiguration;
import io.github.jasrodis.blueprint.customer.config.usecases.CustomerApplicationConfiguration;
import io.github.jasrodis.blueprint.customer.config.persistence.HibernatePersistenceConfiguration;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerIdGenerator;
import io.github.jasrodis.blueprint.support.PostgresTestConfiguration;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.springframework.boot.data.jpa.test.autoconfigure.AutoConfigureDataJpa;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

import static io.github.jasrodis.blueprint.customer.api.TestWebUser.*;
import static io.github.jasrodis.blueprint.customer.api.rest.TestCustomerRequest.TEST_CUSTOMER_REQUEST;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@AutoConfigureDataJpa
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = {
        CustomerApiConfiguration.class,
        WebSecurityConfiguration.class,
        WebValidationConfiguration.class,
        ErrorHandlingConfiguration.class,
        MethodSecurityConfiguration.class,
        HibernatePersistenceConfiguration.class,
        CustomerApplicationConfiguration.class,
        CustomerControllerIT.MeterConfiguration.class,
        PostgresTestConfiguration.class
})
@WebMvcTest
public class CustomerControllerIT {

    static class MeterConfiguration {
        @org.springframework.context.annotation.Bean
        MeterRegistry meterRegistry() {
            return new SimpleMeterRegistry();
        }
    }

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockitoBean
    CustomerIdGenerator idGenerator;
    @Autowired
    JdbcTemplate jdbcTemplate;
    @PersistenceContext
    EntityManager entityManager;

    @Test
    @Transactional
    void shouldCreateAndModifyAndDeleteCustomer() throws Exception {
        when(idGenerator.next()).thenReturn(TEST_CUSTOMER_ID);
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TEST_CUSTOMER_REQUEST))
                        .header(AUTHORIZATION, TEST_USER_TOKEN))
                .andExpect(status().is(201))
                .andExpect(content().string(TEST_CUSTOMER_ID.toString()));

        entityManager.flush();

        List<CustomerId> persisted = jdbcTemplate.query("select id from customer", (rs, rowNum) ->
                CustomerId.parse(rs.getString("id")));

        assertThat(persisted).containsOnly(TEST_CUSTOMER_ID);

        val request = CustomerRequest.builder().firstName("Bob").lastName("Dylan").build();
        mockMvc.perform(put("/customers/{id}", TEST_CUSTOMER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header(AUTHORIZATION, TEST_USER_TOKEN))
                .andExpect(status().is(204));

        entityManager.flush();

        List<CustomerResponse> all = jdbcTemplate.query("select id, firstname, lastname from customer", (rs, rowNum) ->
                CustomerResponse.builder()
                        .id(rs.getString("id"))
                        .firstName(rs.getString("firstname"))
                        .lastName(rs.getString("lastname"))
                        .build()
        );

        assertThat(all).containsOnly(CustomerResponse.builder()
                .id(TEST_CUSTOMER_ID.toString())
                .firstName("Bob")
                .lastName("Dylan")
                .build());

        mockMvc.perform(delete("/customers/{id}", TEST_CUSTOMER_ID)
                        .header(AUTHORIZATION, TEST_ADMIN_TOKEN))
                .andExpect(status().is(204));

        entityManager.flush();
    }
}
