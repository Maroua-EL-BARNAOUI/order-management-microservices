package ma.enset.ordermanagement.discovery;

import jakarta.servlet.DispatcherType;
import ma.enset.ordermanagement.security.ServletResourceServer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static ma.enset.ordermanagement.security.ApiAccess.ADMIN;
import static ma.enset.ordermanagement.security.ApiAccess.HEALTH_PATH;

@Configuration(proxyBeanMethods = false)
class DiscoverySecurity {
    @Bean
    SecurityFilterChain discoverySecurityFilterChain(HttpSecurity http) throws Exception {
        return ServletResourceServer.configure(http)
                .authorizeHttpRequests(access -> access
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, HEALTH_PATH, "/", "/lastn").permitAll()
                        .requestMatchers("/eureka/**").permitAll()
                        .anyRequest().hasRole(ADMIN))
                .build();
    }
}
