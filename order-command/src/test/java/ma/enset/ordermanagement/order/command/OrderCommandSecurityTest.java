package ma.enset.ordermanagement.order.command;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderCommandController.class, properties = {
        "spring.config.location=optional:classpath:/mvc-slice.yml",
        "spring.cloud.config.enabled=false"
})
class OrderCommandSecurityTest {
    private static final String ID = "00000000-0000-0000-0000-000000000001";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CommandGateway commandGateway;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void userCanCreateOrder() throws Exception {
        tokenWithRoles("USER");
        when(commandGateway.send(any())).thenReturn(CompletableFuture.completedFuture(null));
        var result = mvc.perform(post("/api/command/orders").header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"customerId":"%s","deliveryAddress":"Test address",
                                 "lines":[{"productId":"%s","quantity":1,"discountPercent":0}]}
                                """.formatted(ID, ID)))
                .andExpect(authenticated().withRoles("USER"))
                .andExpect(request().asyncStarted())
                .andReturn();
        mvc.perform(asyncDispatch(result)).andExpect(status().isCreated());
    }

    @Test
    void userCannotChangeStatusOrAbandon() throws Exception {
        tokenWithRoles("USER");
        mvc.perform(patch("/api/command/orders/{id}/status", ID).header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ACTIVATED\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/command/orders/{id}/abandon", ID).header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(commandGateway);
    }

    @Test
    void adminCanChangeStatus() throws Exception {
        tokenWithRoles("ADMIN");
        when(commandGateway.send(any())).thenReturn(CompletableFuture.completedFuture(null));
        var result = mvc.perform(patch("/api/command/orders/{id}/status", ID).header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ACTIVATED\"}"))
                .andExpect(request().asyncStarted()).andReturn();
        mvc.perform(asyncDispatch(result)).andExpect(status().isNoContent());
    }

    private void tokenWithRoles(String role) {
        when(jwtDecoder.decode("test-token")).thenReturn(Jwt.withTokenValue("test-token")
                .header("alg", "RS256").subject("test-subject")
                .claim("realm_access", Map.of("roles", List.of(role))).build());
    }
}
