
package ferreteria_backend.Config;

import ferreteria_backend.Security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CorsConfigurationSource corsConfigurationSource
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.corsConfigurationSource = corsConfigurationSource;
    }

    /**
     * Codificador de contraseñas.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Administrador de autenticación.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Configuración principal de seguridad.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // Configuración CORS para el frontend de producción.
                .cors(cors ->
                        cors.configurationSource(corsConfigurationSource)
                )

                // JWT: no utilizamos sesiones ni CSRF.
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Permisos de acceso.
                .authorizeHttpRequests(auth -> auth

                        // Permitir solicitudes OPTIONS (preflight de CORS).
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Autenticación pública: login y demás endpoints de auth.
                        .requestMatchers("/api/auth/**").permitAll()

                        // Solo administradores.
                        .requestMatchers(
                                "/api/usuarios/**",
                                "/api/roles/**",
                                "/api/compras/**",
                                "/api/reportes/**"
                        ).hasRole("ADMIN")

                        // Administradores y vendedores.
                        .requestMatchers(
                                "/api/productos/**",
                                "/api/categorias/**",
                                "/api/ventas/**",
                                "/api/dashboard/**"
                        ).hasAnyRole("ADMIN", "VENDEDOR")

                        // Cualquier otra ruta requiere autenticación.
                        .anyRequest().authenticated()
                )

                // Deshabilitar autenticación por formulario y HTTP Basic.
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                // Agregar filtro JWT antes del filtro de autenticación.
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
