package com.ferreteria.maestros.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SeguridadPorRolTest {

    private static final String ADMIN = "sebas@duoc.cl";
    private static final String VENDEDOR = "edi@profesor.duoc.cl";
    private static final String CLIENTE = "maria.torres@gmail.com";

    @Autowired
    private MockMvc mockMvc;

    @Value("${app.demo.password}")
    private String passwordDemo;

    private String token(String correo) throws Exception {
        String cuerpo = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"password\":\"" + passwordDemo + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(cuerpo, "$.token");
    }

    @Test
    void catalogoEsPublico() throws Exception {
        mockMvc.perform(get("/api/v1/productos")).andExpect(status().isOk());
    }

    @Test
    void loginConClaveIncorrectaDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + ADMIN + "\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sinTokenUsuariosDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios").header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido.x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sesionDevuelveElRolDelUsuario() throws Exception {
        mockMvc.perform(get("/api/v1/auth/sesion").header(HttpHeaders.AUTHORIZATION, token(VENDEDOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.correo").value(VENDEDOR));
    }

    @Test
    void clienteNoPuedeListarUsuarios() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios").header(HttpHeaders.AUTHORIZATION, token(CLIENTE)))
                .andExpect(status().isForbidden());
    }

    @Test
    void administradorPuedeListarUsuarios() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios").header(HttpHeaders.AUTHORIZATION, token(ADMIN)))
                .andExpect(status().isOk());
    }

    @Test
    void vendedorNoPuedeCrearProductos() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .header(HttpHeaders.AUTHORIZATION, token(VENDEDOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendedorPuedeListarPedidos() throws Exception {
        mockMvc.perform(get("/api/v1/pedidos").header(HttpHeaders.AUTHORIZATION, token(VENDEDOR)))
                .andExpect(status().isOk());
    }

    @Test
    void clienteNoPuedeListarTodosLosPedidos() throws Exception {
        mockMvc.perform(get("/api/v1/pedidos").header(HttpHeaders.AUTHORIZATION, token(CLIENTE)))
                .andExpect(status().isForbidden());
    }

    @Test
    void clientePuedeVerSusPedidos() throws Exception {
        mockMvc.perform(get("/api/v1/pedidos/mios").header(HttpHeaders.AUTHORIZATION, token(CLIENTE)))
                .andExpect(status().isOk());
    }

    @Test
    void contactoEsPublicoYSoloElAdministradorLoLee() throws Exception {
        mockMvc.perform(post("/api/v1/contactos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"correo\":\"ana@correo.cl\",\"mensaje\":\"Hola\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/v1/contactos").header(HttpHeaders.AUTHORIZATION, token(VENDEDOR)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/contactos").header(HttpHeaders.AUTHORIZATION, token(ADMIN)))
                .andExpect(status().isOk());
    }

    @Test
    void productoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/v1/productos/999999")).andExpect(status().isNotFound());
    }

    @Test
    void vendedorNoPuedeVerReportes() throws Exception {
        mockMvc.perform(get("/api/v1/reportes/resumen").header(HttpHeaders.AUTHORIZATION, token(VENDEDOR)))
                .andExpect(status().isForbidden());
    }
}
