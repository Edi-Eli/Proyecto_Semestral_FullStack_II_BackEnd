package com.ferreteria.maestros.contacto.mapper;

import com.ferreteria.maestros.contacto.dto.MensajeContactoDTO;
import com.ferreteria.maestros.contacto.entity.MensajeContacto;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MensajeContactoMapper {

    @Mapping(target = "estado", expression = "java(mensaje.getEstado().name())")
    MensajeContactoDTO aDTO(MensajeContacto mensaje);

    List<MensajeContactoDTO> aDTOs(List<MensajeContacto> mensajes);
}
