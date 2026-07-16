package imss.msplaca.reportes.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TipoReporte {

    REPORTE_REQUISICION_INTERNA(1L, "REPREQI", "Requisición interna"),
    REPORTE_ORDEN_COMPRA(2L, "REPORCO", "Orden de compra"),
    REPORTE_MINUTAS_DESARROLLADAS_POR_RACION(3L, "REPMDPA", "Minutas desarrolladas por ración"),
    REPORTE_SOLICITUD_PROVEEDOR(6L, "REPSPRO", "Solicitud extraordinario al proveedor");

    private final Long idTipoReporte;
    private final String cveReporte;
    private final String desTipoReporte;
}
