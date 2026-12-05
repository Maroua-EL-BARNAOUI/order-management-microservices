package ma.enset.ordermanagement.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static ma.enset.ordermanagement.security.ApiAccess.*;

@Configuration(proxyBeanMethods = false)
public class ApiSecurity {
    @Bean
    SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        return ServletResourceServer.configure(http)
                .authorizeHttpRequests(access -> access
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.ASYNC).permitAll()
                        .requestMatchers(HttpMethod.GET, HEALTH_PATH, "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, API_PATH).permitAll()
                        .requestMatchers(ADMIN_ACTUATOR_PATH).hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, QUERY_PATH).hasAnyRole(ADMIN, USER)
                        .requestMatchers(HttpMethod.HEAD, QUERY_PATH).hasAnyRole(ADMIN, USER)
                        .requestMatchers(HttpMethod.POST, NEW_ORDER_PATH).hasAnyRole(ADMIN, USER)
                        .requestMatchers(COMMAND_PATH).hasRole(ADMIN)
                        .anyRequest().denyAll())
                .build();
    }
}
