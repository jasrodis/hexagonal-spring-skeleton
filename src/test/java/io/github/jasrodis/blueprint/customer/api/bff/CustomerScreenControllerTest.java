package io.github.jasrodis.blueprint.customer.api.bff;

import io.github.jasrodis.blueprint.config.web.ErrorHandlingConfiguration;
import io.github.jasrodis.blueprint.config.security.MethodSecurityConfiguration;
import io.github.jasrodis.blueprint.config.web.WebSecurityConfiguration;
import io.github.jasrodis.blueprint.customer.application.CustomerUseCases;
import io.github.jasrodis.blueprint.customer.application.RegisterCustomerCommand;
import io.github.jasrodis.blueprint.customer.config.web.CustomerApiConfiguration;
import io.github.jasrodis.blueprint.customer.domain.CustomerNotFoundException;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static io.github.jasrodis.blueprint.customer.api.TestWebUser.TEST_ADMIN_TOKEN;
import static io.github.jasrodis.blueprint.customer.api.TestWebUser.TEST_USER_TOKEN;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.testCustomer;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The BFF flavor without a database: the use cases are mocked. */
@ActiveProfiles("test")
@WebMvcTest
@ContextConfiguration(classes = {CustomerApiConfiguration.class, WebSecurityConfiguration.class,
        ErrorHandlingConfiguration.class, MethodSecurityConfiguration.class, CustomerScreenControllerTest.MeterConfiguration.class})
class CustomerScreenControllerTest {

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
    CustomerUseCases useCases;

    @Test
    void should_return_the_list_screen() throws Exception {
        when(useCases.list(any())).thenReturn(List.of(testCustomer()));

        mockMvc.perform(get("/bff/customers").header(AUTHORIZATION, TEST_USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Customers (1)"))
                .andExpect(jsonPath("$.items[0].displayName").value("Doe, John"))
                .andExpect(jsonPath("$.items[0].initials").value("JD"));
    }

    @Test
    void should_let_only_an_admin_delete_on_the_detail_screen() throws Exception {
        when(useCases.get(TEST_CUSTOMER_ID)).thenReturn(testCustomer());

        mockMvc.perform(get("/bff/customers/{id}", TEST_CUSTOMER_ID).header(AUTHORIZATION, TEST_USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canRename").value(true))
                .andExpect(jsonPath("$.canDelete").value(false));
        mockMvc.perform(get("/bff/customers/{id}", TEST_CUSTOMER_ID).header(AUTHORIZATION, TEST_ADMIN_TOKEN))
                .andExpect(jsonPath("$.canDelete").value(true));
    }

    @Test
    void should_register_and_return_the_detail_screen_in_one_call() throws Exception {
        when(useCases.register(any())).thenReturn(TEST_CUSTOMER_ID);
        when(useCases.get(TEST_CUSTOMER_ID)).thenReturn(testCustomer());

        mockMvc.perform(post("/bff/customers").header(AUTHORIZATION, TEST_USER_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"John\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/bff/customers/" + TEST_CUSTOMER_ID))
                .andExpect(jsonPath("$.displayName").value("Doe, John"));
        verify(useCases).register(new RegisterCustomerCommand("John", "Doe"));
    }

    @Test
    void should_map_domain_errors_to_problem_details() throws Exception {
        when(useCases.get(TEST_CUSTOMER_ID)).thenThrow(new CustomerNotFoundException(TEST_CUSTOMER_ID));

        mockMvc.perform(get("/bff/customers/{id}", TEST_CUSTOMER_ID).header(AUTHORIZATION, TEST_USER_TOKEN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Customer not found"));
    }

    @Test
    void should_require_a_token() throws Exception {
        mockMvc.perform(get("/bff/customers")).andExpect(status().isUnauthorized());
    }
}
