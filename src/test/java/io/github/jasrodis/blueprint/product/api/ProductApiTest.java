package io.github.jasrodis.blueprint.product.api;

import io.github.jasrodis.blueprint.common.search.Page;
import io.github.jasrodis.blueprint.config.security.MethodSecurityConfiguration;
import io.github.jasrodis.blueprint.config.web.ErrorHandlingConfiguration;
import io.github.jasrodis.blueprint.config.web.WebSecurityConfiguration;
import io.github.jasrodis.blueprint.product.application.command.ChangeProductPriceCommand;
import io.github.jasrodis.blueprint.product.application.command.ProductCommands;
import io.github.jasrodis.blueprint.product.application.command.RegisterProductCommand;
import io.github.jasrodis.blueprint.product.application.query.ProductQueries;
import io.github.jasrodis.blueprint.product.application.query.ProductSearch;
import io.github.jasrodis.blueprint.product.application.query.ProductSort;
import io.github.jasrodis.blueprint.product.application.query.ProductView;
import io.github.jasrodis.blueprint.product.config.web.ProductApiConfiguration;
import io.github.jasrodis.blueprint.product.domain.InvalidProductException;
import io.github.jasrodis.blueprint.product.domain.ProductDiscontinuedException;
import io.github.jasrodis.blueprint.product.domain.ProductNotFoundException;
import io.github.jasrodis.blueprint.product.domain.ProductStatus;
import io.github.jasrodis.blueprint.product.domain.Sku;
import io.github.jasrodis.blueprint.product.domain.SkuAlreadyUsedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static io.github.jasrodis.blueprint.customer.api.TestWebUser.TEST_ADMIN_TOKEN;
import static io.github.jasrodis.blueprint.customer.api.TestWebUser.TEST_USER_TOKEN;
import static io.github.jasrodis.blueprint.product.domain.TestProduct.TEST_PRODUCT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The product API without a database: both sides of the use cases are mocked. */
@ActiveProfiles("test")
@WebMvcTest
@ContextConfiguration(classes = {ProductApiConfiguration.class, WebSecurityConfiguration.class,
        ErrorHandlingConfiguration.class, MethodSecurityConfiguration.class})
class ProductApiTest {

    static final String REGISTER = "{\"sku\":\"BOOK-0001\",\"name\":\"DDD\",\"price\":59.90,\"currency\":\"EUR\"}";
    static final ProductView VIEW = ProductView.builder().id(TEST_PRODUCT_ID.toString()).sku("BOOK-0001")
            .name("Domain-Driven Design").price(new BigDecimal("59.90")).currency("EUR").status("ACTIVE").build();

    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    ProductCommands commands;
    @MockitoBean
    ProductQueries queries;

    @Test
    void should_register_a_product_as_admin() throws Exception {
        when(commands.register(any())).thenReturn(TEST_PRODUCT_ID);

        mockMvc.perform(post("/products").header(AUTHORIZATION, TEST_ADMIN_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON).content(REGISTER))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/products/" + TEST_PRODUCT_ID))
                .andExpect(jsonPath("$.id").value(TEST_PRODUCT_ID.toString()));
        verify(commands).register(new RegisterProductCommand("BOOK-0001", "DDD", new BigDecimal("59.90"), "EUR"));
    }

    @Test
    void should_refuse_every_command_to_a_plain_user() throws Exception {
        mockMvc.perform(post("/products").header(AUTHORIZATION, TEST_USER_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON).content(REGISTER))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/products/{id}/price", TEST_PRODUCT_ID).header(AUTHORIZATION, TEST_USER_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"price\":1,\"currency\":\"EUR\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/products/{id}/discontinue", TEST_PRODUCT_ID).header(AUTHORIZATION, TEST_USER_TOKEN))
                .andExpect(status().isForbidden());
        verifyNoInteractions(commands);
    }

    @Test
    void should_change_the_price_and_discontinue() throws Exception {
        mockMvc.perform(put("/products/{id}/price", TEST_PRODUCT_ID).header(AUTHORIZATION, TEST_ADMIN_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"price\":49.90,\"currency\":\"EUR\"}"))
                .andExpect(status().isNoContent());
        verify(commands).changePrice(new ChangeProductPriceCommand(TEST_PRODUCT_ID, new BigDecimal("49.90"), "EUR"));

        mockMvc.perform(post("/products/{id}/discontinue", TEST_PRODUCT_ID).header(AUTHORIZATION, TEST_ADMIN_TOKEN))
                .andExpect(status().isNoContent());
        verify(commands).discontinue(TEST_PRODUCT_ID);
    }

    @Test
    void should_read_a_product_as_a_plain_user() throws Exception {
        when(queries.get(TEST_PRODUCT_ID)).thenReturn(VIEW);

        mockMvc.perform(get("/products/{id}", TEST_PRODUCT_ID).header(AUTHORIZATION, TEST_USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("BOOK-0001"))
                .andExpect(jsonPath("$.price").value(59.90))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void should_search_with_filters_sort_and_page() throws Exception {
        when(queries.search(any())).thenReturn(new Page<>(List.of(VIEW), 1, 10, 11));

        mockMvc.perform(get("/products?q=ddd&status=ACTIVE&minPrice=10&sort=PRICE_DESC&page=1&size=10")
                        .header(AUTHORIZATION, TEST_USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].name").value("Domain-Driven Design"))
                .andExpect(jsonPath("$.total").value(11))
                .andExpect(jsonPath("$.totalPages").value(2));

        var captor = forClass(ProductSearch.class);
        verify(queries).search(captor.capture());
        assertThat(captor.getValue()).isEqualTo(ProductSearch.builder().nameContains("ddd").status(ProductStatus.ACTIVE)
                .minPrice(BigDecimal.TEN).sort(ProductSort.PRICE_DESC).page(1).size(10).build());
    }

    @Test
    void should_map_domain_errors_to_problem_details() throws Exception {
        when(queries.get(TEST_PRODUCT_ID)).thenThrow(new ProductNotFoundException(TEST_PRODUCT_ID));
        mockMvc.perform(get("/products/{id}", TEST_PRODUCT_ID).header(AUTHORIZATION, TEST_USER_TOKEN))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Product not found"));

        doThrow(new SkuAlreadyUsedException(new Sku("BOOK-0001"))).when(commands).register(any());
        mockMvc.perform(post("/products").header(AUTHORIZATION, TEST_ADMIN_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON).content(REGISTER))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("SKU already used"));

        doThrow(new ProductDiscontinuedException(TEST_PRODUCT_ID)).when(commands).discontinue(TEST_PRODUCT_ID);
        mockMvc.perform(post("/products/{id}/discontinue", TEST_PRODUCT_ID).header(AUTHORIZATION, TEST_ADMIN_TOKEN))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Product discontinued"));

        doThrow(new InvalidProductException("the price must be greater than zero")).when(commands).register(any());
        mockMvc.perform(post("/products").header(AUTHORIZATION, TEST_ADMIN_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON).content(REGISTER))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Invalid product"));
    }

    @Test
    void should_require_a_token() throws Exception {
        mockMvc.perform(get("/products")).andExpect(status().isUnauthorized());
    }
}
