package com.vidacruz.asistente.domain.model;

import java.util.List;

public record ConsultaClinica(String respuesta, List<FuenteProtocolo> fuentes) {
    public static ConsultaClinica sinProtocolo() {
        return new ConsultaClinica("No existe protocolo disponible para esta pregunta.", List.of());
    }
}
