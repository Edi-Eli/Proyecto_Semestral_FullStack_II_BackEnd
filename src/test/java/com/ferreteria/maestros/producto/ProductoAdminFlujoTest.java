package com.ferreteria.maestros.producto;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.concurrent.atomic.AtomicInteger;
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
class ProductoAdminFlujoTest {

    private static final String ADMIN = "sebas@duoc.cl";
    private static final AtomicInteger SECUENCIA = new AtomicInteger();

    @Autowired
    private MockMvc mockMvc;

    @Value("${app.demo.password}")
    private String passwordDemo;

    private String token() throws Exception {
        String cuerpo = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + ADMIN + "\",\"password\":\"" + passwordDemo + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(cuerpo, "$.token");
    }

    private static String sufijo() {
        return System.currentTimeMillis() % 100000 + "" + SECUENCIA.incrementAndGet();
    }

    private long crear(String token, String ruta, String json) throws Exception {
        String cuerpo = mockMvc.perform(post(ruta)
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(cuerpo, "$.id")).longValue();
    }

    private long nuevaSubcategoria(String token) throws Exception {
        String s = sufijo();
        long categoriaId = crear(token, "/api/v1/categorias", "{\"nombre\":\"Categoria test " + s + "\"}");
        return crear(token, "/api/v1/subcategorias",
                "{\"categoriaId\":" + categoriaId + ",\"nombre\":\"Subcategoria test " + s + "\"}");
    }

    @Test
    void crearSinSubcategoriaNiPrecioCompraDevuelve400ConElDetalle() throws Exception {
        String json = "{\"codigo\":\"T" + sufijo() + "\",\"nombre\":\"Sin subcategoria\","
                + "\"precio\":1000,\"stock\":5,\"stockCritico\":1}";

        mockMvc.perform(post("/api/v1/productos")
                        .header(HttpHeaders.AUTHORIZATION, token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("subcategoriaId")))
                .andExpect(jsonPath("$.mensaje", containsString("precioCompra")));
    }

    @Test
    void crearConSubcategoriaYPrecioCompraDevuelve201() throws Exception {
        String token = token();
        long subcategoriaId = nuevaSubcategoria(token);
        String json = "{\"codigo\":\"T" + sufijo() + "\",\"nombre\":\"Producto completo\","
                + "\"subcategoriaId\":" + subcategoriaId + ",\"precioCompra\":700,\"precio\":1000,"
                + "\"stock\":5,\"stockCritico\":1}";

        mockMvc.perform(post("/api/v1/productos")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subcategoriaId").value(subcategoriaId))
                .andExpect(jsonPath("$.precioCompra").value(700));
    }

    @Test
    void editarEnviandoLosDatosDeOfertaLosConserva() throws Exception {
        String token = token();
        long subcategoriaId = nuevaSubcategoria(token);
        String codigo = "T" + sufijo();
        long productoId = crear(token, "/api/v1/productos",
                "{\"codigo\":\"" + codigo + "\",\"nombre\":\"En oferta\",\"marca\":\"Bosch\","
                        + "\"subcategoriaId\":" + subcategoriaId + ",\"precioCompra\":700,\"precio\":1000,"
                        + "\"enOferta\":true,\"precioOferta\":800,\"stock\":5,\"stockCritico\":1}");

        mockMvc.perform(put("/api/v1/productos/" + productoId)
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"" + codigo + "\",\"nombre\":\"En oferta editado\",\"marca\":\"Bosch\","
                                + "\"subcategoriaId\":" + subcategoriaId + ",\"precioCompra\":700,\"precio\":1000,"
                                + "\"enOferta\":true,\"precioOferta\":800,\"stock\":5,\"stockCritico\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("En oferta editado"))
                .andExpect(jsonPath("$.enOferta").value(true))
                .andExpect(jsonPath("$.precioOferta").value(800))
                .andExpect(jsonPath("$.marca").value("Bosch"));
    }
}
