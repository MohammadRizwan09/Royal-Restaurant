
package restaurant_backend.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig implements WebMvcConfigurer {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
            List.of(
    "http://127.0.0.1:5500",
    "https://royal-restaurant-a5nz.onrender.com"
)
        );

        config.setAllowedMethods(
            List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(new HandlerInterceptor() {

            @Override
            public boolean preHandle(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    Object handler) {

                String path = request.getRequestURI();
                String method = request.getMethod();

                boolean adminOnly =
                    (path.equals("/api/menu") && method.equals("POST"))
                    || (path.matches("/api/menu/\\d+") && method.equals("PUT"))
                    || (path.equals("/api/orders") && method.equals("GET"))
                    || (path.matches("/api/orders/\\d+/status") && method.equals("PUT"))
                    || (path.matches("/api/orders/\\d+") && method.equals("DELETE"));

                if (adminOnly) {
                    var session = request.getSession(false);

                    if (session == null ||
                        !"ADMIN".equals(session.getAttribute("role"))) {

                        response.setStatus(
                            HttpServletResponse.SC_UNAUTHORIZED
                        );
                        return false;
                    }
                }

                return true;
            }
        });
    }
}


