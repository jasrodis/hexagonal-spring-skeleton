package io.github.jasrodis.blueprint.customer.cdc.pact.provider;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import io.github.jasrodis.blueprint.customer.domain.CustomerIdGenerator;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.testCustomer;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static org.mockito.ArgumentMatchers.any;

@ActiveProfiles({"test"})
@Provider("customerAPI")
@PactFolder("customer/cdc/pact")
@Import(CustomerPactContextConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CustomerPactProviderTest {

    @LocalServerPort
    int port;
    @MockitoBean
    CustomerRepository customerRepository;
    @MockitoBean
    CustomerIdGenerator idGenerator;
    @MockitoBean
    MeterRegistry registry;

    @BeforeEach
    void setUp(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget("localhost", port));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifyPact(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("an existing customer")
    void anExistingCustomerState() {
        Mockito.when(customerRepository.findById(any())).thenReturn(Optional.of(testCustomer()));
    }

    @State("with default customer id")
    void withDefaultCustomerIdState() {
        Mockito.when(idGenerator.next()).thenReturn(TEST_CUSTOMER_ID);
    }
}
