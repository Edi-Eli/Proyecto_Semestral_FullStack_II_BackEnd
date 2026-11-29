package com.ferreteria.maestros.pedido;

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
class PedidoFlujoTest {

    @Autowired
    private MockMvc mockMvc;

    @Value("${app.demo.password}")
    private String passwordDemo;

    private String token(String correo) throws Exception {
        String cuerpo = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"password\":\"" + passwordDemo + "\"}"))
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(cuerpo, "$.token");
    }

    private Integer crear(String ruta, String token, String json) throws Exception {
        String cuerpo = mockMvc.perform(post(ruta)
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cuerpo, "$.id");
    }

    @Test
    void losListadosDePedidosIncluyenItemsYCliente() throws Exception {
        String admin = token("sebas@duoc.cl");
        String cliente = token("carlos.rojas@duoc.cl");
        String vendedor = token("edi@profesor.duoc.cl");

        Integer categoria = crear("/api/v1/categorias", admin, "{\"nombre\":\"Flujo pedidos\"}");
        Integer subcategoria = crear("/api/v1/subcategorias", admin,
                "{\"categoriaId\":" + categoria + ",\"nombre\":\"Martillos flujo\"}");
        Integer producto = crear("/api/v1/productos", admin,
                "{\"codigo\":\"FLU001\",\"subcategoriaId\":" + subcategoria + ",\"nombre\":\"Martillo flujo\","
                        + "\"marca\":\"X\",\"unidad\":\"Unidad\",\"precioCompra\":100,\"precio\":200,"
                        + "\"stock\":10,\"stockCritico\":1}");
        crear("/api/v1/pedidos", cliente,
                "{\"items\":[{\"productoId\":" + producto + ",\"cantidad\":2}],"
                        + "\"direccion\":{\"calle\":\"C1\",\"region\":\"R\",\"comuna\":\"Co\"},"
                        + "\"tipoEntrega\":\"DESPACHO\",\"metodoPago\":\"CONTADO\"}");

        mockMvc.perform(get("/api/v1/pedidos/mios").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.pedidoResumenDTOList[0].items[0].cantidad").value(2))
                .andExpect(jsonPath("$._embedded.pedidoResumenDTOList[0].cliente.correo").value("carlos.rojas@duoc.cl"));

        mockMvc.perform(get("/api/v1/pedidos").header(HttpHeaders.AUTHORIZATION, vendedor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.pedidoResumenDTOList[0].items[0].nombre").value("Martillo flujo"))
                .andExpect(jsonPath("$._embedded.pedidoResumenDTOList[0].cliente.nombre").exists());
    }
}
