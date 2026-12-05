package ma.enset.ordermanagement.customer.command;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CustomerCommandController.class, properties = {
        "spring.config.location=optional:classpath:/mvc-slice.yml",
        "spring.cloud.config.enabled=false"
})
class CustomerCommandSecurityTest {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    CommandGateway commandGateway;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void rejectsUnauthenticatedWrite() throws Exception {
        mvc.perform(createCustomer()).andExpect(status().isUnauthorized());
        verifyNoInteractions(commandGateway);
    }

    @Test
    void rejectsUserWrite() throws Exception {
        tokenWithRoles("USER");
        mvc.perform(createCustomer().header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(commandGateway);
    }

    @Test
    void acceptsAdminWrite() throws Exception {
        tokenWithRoles("ADMIN");
        when(commandGateway.send(any())).thenReturn(CompletableFuture.completedFuture(null));
        var result = mvc.perform(createCustomer().header("Authorization", "Bearer test-token"))
                .andExpect(authenticated().withRoles("ADMIN"))
                .andExpect(request().asyncStarted())
                .andReturn();
        mvc.perform(asyncDispatch(result)).andExpect(status().isCreated());
    }

    private void tokenWithRoles(String role) {
        when(jwtDecoder.decode("test-token")).thenReturn(Jwt.withTokenValue("test-token")
                .header("alg", "RS256").subject("test-subject")
                .claim("realm_access", Map.of("roles", List.of(role))).build());
    }

    private static MockHttpServletRequestBuilder createCustomer() {
        return post("/api/command/customers").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Demo","address":"Test address","email":"demo@example.test","phone":"0102030405"}
                """);
    }
}
