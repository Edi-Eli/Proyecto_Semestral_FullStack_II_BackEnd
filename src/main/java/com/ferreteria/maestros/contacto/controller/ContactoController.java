package com.ferreteria.maestros.contacto.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import com.ferreteria.maestros.contacto.dto.CambiarEstadoMensajeRequest;
import com.ferreteria.maestros.contacto.dto.CrearMensajeContactoRequest;
import com.ferreteria.maestros.contacto.dto.MensajeContactoDTO;
import com.ferreteria.maestros.contacto.entity.EstadoMensaje;
import com.ferreteria.maestros.contacto.service.ContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/contactos")
@Tag(name = "Contacto", description = "Mensajes enviados desde el formulario de contacto de la tienda.")
public class ContactoController {

    private final ContactoService contactoService;

    public ContactoController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Enviar mensaje de contacto",
            description = "Público. Cuerpo: { nombre, correo, mensaje }. Devuelve 201.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mensaje registrado."),
            @ApiResponse(responseCode = "400", description = "Datos inválidos.")
    })
    public ResponseEntity<MensajeContactoDTO> crear(@Valid @RequestBody CrearMensajeContactoRequest request) {
        MensajeContactoDTO creado = contactoService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @GetMapping
    @PreAuthorize("@autorizacion.esAdmin()")
    @Operation(summary = "Listar mensajes", description = "Solo Administrador. Filtro opcional ?estado=.")
    @ApiResponse(responseCode = "200", description = "Lista de mensajes (más recientes primero).")
    public List<MensajeContactoDTO> listar(
            @Parameter(description = "Estado: NUEVO, LEIDO o RESUELTO")
            @RequestParam(required = false) EstadoMensaje estado) {
        return contactoService.listar(estado);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@autorizacion.esAdmin()")
    @Operation(summary = "Detalle de un mensaje", description = "Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mensaje encontrado."),
            @ApiResponse(responseCode = "404", description = "El mensaje no existe.")
    })
    public MensajeContactoDTO obtener(@PathVariable Long id) {
        return contactoService.obtener(id);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("@autorizacion.esAdmin()")
    @Operation(summary = "Cambiar estado de un mensaje",
            description = "Solo Administrador. Cuerpo: { estado: NUEVO | LEIDO | RESUELTO }.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado."),
            @ApiResponse(responseCode = "404", description = "El mensaje no existe.")
    })
    public MensajeContactoDTO cambiarEstado(@PathVariable Long id,
                                            @Valid @RequestBody CambiarEstadoMensajeRequest request) {
        return contactoService.cambiarEstado(id, request.estado());
    }
}
