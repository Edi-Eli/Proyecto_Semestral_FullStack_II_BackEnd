package com.ferreteria.maestros.config;

import com.ferreteria.maestros.auth.service.JwtService;
import com.ferreteria.maestros.usuario.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración única de seguridad del monolito (JWT + roles, sin sesión de servidor).
 *
 * <p>Matriz de rutas: ver el comentario de {@code authorizeHttpRequests}. Los módulos
 * carrito/pedidos/cuentas quedan como {@code authenticated()} y se afinarán en las Fases 5–7.</p>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;

    public SecurityConfig(JwtService jwtService,
                          UsuarioRepository usuarioRepository,
                          RestAuthenticationEntryPoint restAuthenticationEntryPoint,
                          RestAccessDeniedHandler restAccessDeniedHandler) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.restAuthenticationEntryPoint = restAuthenticationEntryPoint;
        this.restAccessDeniedHandler = restAccessDeniedHandler;
    }

    /** Codificador de contraseñas (BCrypt). Se usa en el login, el registro y el seed. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthenticationFilter jwtAuthenticationFilter =
                new JwtAuthenticationFilter(jwtService, usuarioRepository);

        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable())
                .httpBasic(basico -> basico.disable())
                .logout(salir -> salir.disable())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        // --- Infraestructura / documentación (públicas) ---
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()

                        // --- Públicas de negocio ---
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/registro").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/productos/**", "/api/v1/categorias/**", "/api/v1/subcategorias/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/contactos").permitAll()

                        // --- Solo Administrador ---
                        .requestMatchers("/api/v1/roles/**").hasRole("ADMINISTRADOR")
                        // Usuarios: el control fino (Administrador o el propio dueño) se hace con
                        // @PreAuthorize en UsuarioController; aquí solo se exige estar autenticado.
                        .requestMatchers("/api/v1/usuarios/**").authenticated()
                        .requestMatchers("/api/v1/reportes/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/v1/productos/**", "/api/v1/categorias/**", "/api/v1/subcategorias/**")
                        .hasRole("ADMINISTRADOR")

                        // --- Mantención de catálogo y mensajes: solo Administrador ---
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/productos/**", "/api/v1/categorias/**", "/api/v1/subcategorias/**")
                        .hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/v1/productos/**", "/api/v1/categorias/**", "/api/v1/subcategorias/**")
                        .hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/v1/productos/**", "/api/v1/categorias/**", "/api/v1/subcategorias/**")
                        .hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET, "/api/v1/contactos/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/contactos/**").hasRole("ADMINISTRADOR")

                        // --- Resto: cualquier usuario autenticado ---
                        // (carrito, pedidos, cuentas y /api/v1/auth/sesion | /logout; se afinan en Fases 5–7)
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
