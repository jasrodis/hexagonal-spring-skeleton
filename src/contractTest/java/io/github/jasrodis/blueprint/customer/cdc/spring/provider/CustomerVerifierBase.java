package io.github.jasrodis.blueprint.customer.cdc.spring.provider;

import io.github.jasrodis.blueprint.customer.domain.TestCustomer;
import io.github.jasrodis.blueprint.customer.api.TestWebUser;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.customer.api.rest.CustomerController;
import io.micrometer.core.instrument.MeterRegistry;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.cloud.contract.verifier.messaging.boot.AutoConfigureMessageVerifier;
import org.springframework.context.annotation.Import;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.setup.StandaloneMockMvcBuilder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@ActiveProfiles("test")
@AutoConfigureMessageVerifier
@Import(CustomerVerifierContextConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
public abstract class CustomerVerifierBase {

    @Autowired
    CustomerController customerController;
    @Autowired
    FilterChainProxy springSecurityFilterChain;
    @MockitoBean
    CustomerRepository customerRepository;
    @MockitoBean
    MeterRegistry registry;

    @BeforeEach
    void setup() {
        Mockito.when(customerRepository.findById(any())).thenReturn(Optional.of(TestCustomer.testCustomer()));

        StandaloneMockMvcBuilder standaloneMockMvcBuilder = MockMvcBuilders
                .standaloneSetup(customerController)
                .alwaysDo(print())
                .apply(springSecurity(springSecurityFilterChain));
        RestAssuredMockMvc.standaloneSetup(standaloneMockMvcBuilder);
    }

    String uriWithCustomerId() {
        return String.format("/customers/%s", TestCustomer.TEST_CUSTOMER_ID.value());
    }

    String userAuthToken() {
        return TestWebUser.TEST_USER_TOKEN;
    }

    String adminAuthToken() {
        return TestWebUser.TEST_ADMIN_TOKEN;
    }
}
