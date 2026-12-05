package ma.enset.ordermanagement.gateway;

import ma.enset.ordermanagement.security.RealmJwtAuthentication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

import static ma.enset.ordermanagement.security.ApiAccess.*;

@Configuration(proxyBeanMethods = false)
class GatewaySecurity {
    @Bean
    SecurityWebFilterChain gatewaySecurityWebFilterChain(ServerHttpSecurity http) {
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .authorizeExchange(access -> access
                        .pathMatchers(HttpMethod.GET, HEALTH_PATH).permitAll()
                        .pathMatchers(HttpMethod.OPTIONS, API_PATH).permitAll()
                        .pathMatchers(ADMIN_ACTUATOR_PATH).hasRole(ADMIN)
                        .pathMatchers(HttpMethod.GET, QUERY_PATH).hasAnyRole(ADMIN, USER)
                        .pathMatchers(HttpMethod.HEAD, QUERY_PATH).hasAnyRole(ADMIN, USER)
                        .pathMatchers(HttpMethod.POST, NEW_ORDER_PATH).hasAnyRole(ADMIN, USER)
                        .pathMatchers(COMMAND_PATH).hasRole(ADMIN)
                        .anyExchange().denyAll())
                .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(
                        new ReactiveJwtAuthenticationConverterAdapter(RealmJwtAuthentication.converter()))))
                .build();
    }
}
