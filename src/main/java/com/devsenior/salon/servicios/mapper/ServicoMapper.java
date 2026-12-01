package com.devsenior.salon.servicios.mapper;

import com.devsenior.salon.servicios.dto.ServicioResponse;
import com.devsenior.salon.servicios.model.Servicio;

public class ServicoMapper {

    public static ServicioResponse toResponse(Servicio servicio) {
        ServicioResponse response = new ServicioResponse();
        response.setId(servicio.getId());
        response.setNombre(servicio.getNombre());
        response.setDescripcion(servicio.getDescripcion());
        response.setEstilistaId(servicio.getEstilista() != null ? servicio.getEstilista().getId() : null);
        response.setPrecio(servicio.getPrecio());
        response.setDuracion(String.valueOf(servicio.getDuracionMinutos()));
        return response;
    }
}
