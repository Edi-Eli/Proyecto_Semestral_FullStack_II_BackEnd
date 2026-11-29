package com.ferreteria.maestros.contacto.service;

import com.ferreteria.maestros.common.exception.RecursoNoEncontradoException;
import com.ferreteria.maestros.contacto.dto.CrearMensajeContactoRequest;
import com.ferreteria.maestros.contacto.dto.MensajeContactoDTO;
import com.ferreteria.maestros.contacto.entity.EstadoMensaje;
import com.ferreteria.maestros.contacto.entity.MensajeContacto;
import com.ferreteria.maestros.contacto.mapper.MensajeContactoMapper;
import com.ferreteria.maestros.contacto.repository.MensajeContactoRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactoService {

    private static final Logger log = LoggerFactory.getLogger(ContactoService.class);

    private final MensajeContactoRepository mensajeRepository;
    private final MensajeContactoMapper mensajeMapper;

    public ContactoService(MensajeContactoRepository mensajeRepository,
                           MensajeContactoMapper mensajeMapper) {
        this.mensajeRepository = mensajeRepository;
        this.mensajeMapper = mensajeMapper;
    }

    @Transactional
    public MensajeContactoDTO crear(CrearMensajeContactoRequest request) {
        MensajeContacto mensaje = new MensajeContacto();
        mensaje.setNombre(request.nombre().trim());
        mensaje.setCorreo(request.correo().trim());
        mensaje.setMensaje(request.mensaje().trim());
        mensaje.setEstado(EstadoMensaje.NUEVO);
        MensajeContacto guardado = mensajeRepository.save(mensaje);
        log.info("Mensaje de contacto {} recibido de '{}'.", guardado.getId(), guardado.getCorreo());
        return mensajeMapper.aDTO(guardado);
    }

    @Transactional(readOnly = true)
    public List<MensajeContactoDTO> listar(EstadoMensaje estado) {
        List<MensajeContacto> mensajes = estado == null
                ? mensajeRepository.findAllByOrderByFechaCreacionDesc()
                : mensajeRepository.findByEstadoOrderByFechaCreacionDesc(estado);
        return mensajeMapper.aDTOs(mensajes);
    }

    @Transactional(readOnly = true)
    public MensajeContactoDTO obtener(Long id) {
        return mensajeMapper.aDTO(buscar(id));
    }

    @Transactional
    public MensajeContactoDTO cambiarEstado(Long id, EstadoMensaje estado) {
        MensajeContacto mensaje = buscar(id);
        mensaje.setEstado(estado);
        return mensajeMapper.aDTO(mensajeRepository.save(mensaje));
    }

    private MensajeContacto buscar(Long id) {
        return mensajeRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El mensaje de contacto no existe."));
    }
}
