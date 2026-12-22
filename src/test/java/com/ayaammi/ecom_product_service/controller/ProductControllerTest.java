package com.ayaammi.ecomproductservice.controller;

import com.ayaammi.ecomproductservice.config.SecurityConfig;
import com.ayaammi.ecomproductservice.dto.ProductRequest;
import com.ayaammi.ecomproductservice.dto.ProductResponse;
import com.ayaammi.ecomproductservice.exception.GlobalExceptionHandler;
import com.ayaammi.ecomproductservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void shouldReturn401WhenNoTokenProvided() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn200WhenAuthenticatedUserListsProducts() throws Exception {
        when(productService.getAllProducts()).thenReturn(List.of(
                new ProductResponse("1", "CLAV-001", "Clavier", "Desc", new BigDecimal("75.00"), "Cat", LocalDateTime.now())
        ));

        mockMvc.perform(get("/products")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].skuCode").value("CLAV-001"));
    }

    @Test
    void shouldReturn403WhenUserTriesToCreateProduct() throws Exception {
        String payload = """
                {
                  "skuCode": "CLAV-001",
                  "name": "Clavier",
                  "description": "Mécanique",
                  "price": 75.00,
                  "category": "Periph"
                }
                """;

        mockMvc.perform(post("/products")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn201WhenAdminCreatesValidProduct() throws Exception {
        when(productService.createProduct(any(ProductRequest.class)))
                .thenReturn(new ProductResponse("1", "CLAV-001", "Clavier", "Mécanique", new BigDecimal("75.00"), "Periph", LocalDateTime.now()));

        String payload = """
                {
                  "skuCode": "CLAV-001",
                  "name": "Clavier",
                  "description": "Mécanique",
                  "price": 75.00,
                  "category": "Periph"
                }
                """;

        mockMvc.perform(post("/products")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_admin")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.skuCode").value("CLAV-001"));
    }

    @Test
    void shouldReturn400WhenAdminSubmitsNegativePrice() throws Exception {
        String invalidPayload = """
                {
                  "skuCode": "CLAV-001",
                  "name": "Clavier",
                  "description": "Mécanique",
                  "price": -10.00,
                  "category": "Periph"
                }
                """;

        mockMvc.perform(post("/products")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_admin")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());
    }
}
