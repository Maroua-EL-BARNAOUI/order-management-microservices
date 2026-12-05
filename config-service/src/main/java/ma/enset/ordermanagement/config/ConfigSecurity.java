package ma.enset.ordermanagement.config;

import jakarta.servlet.DispatcherType;
import ma.enset.ordermanagement.security.ServletResourceServer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;

import static ma.enset.ordermanagement.security.ApiAccess.ADMIN;
import static ma.enset.ordermanagement.security.ApiAccess.HEALTH_PATH;

@Configuration(proxyBeanMethods = false)
class ConfigSecurity {
    @Bean
    SecurityFilterChain configSecurityFilterChain(HttpSecurity http) throws Exception {
        var applicationConfig = RegexRequestMatcher.regexMatcher(HttpMethod.GET,
                "^/[a-z][a-z-]*-(command|query|service)/[a-zA-Z0-9,-]+(?:\\?.*)?$");
        return ServletResourceServer.configure(http)
                .authorizeHttpRequests(access -> access
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, HEALTH_PATH).permitAll()
                        .requestMatchers(applicationConfig).permitAll()
                        .anyRequest().hasRole(ADMIN))
                .build();
    }
}
