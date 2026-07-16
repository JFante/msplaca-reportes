package imss.msplaca.reportes.services;

import org.springframework.http.ResponseEntity;

import imss.msplaca.reportes.common.response.RespuestaGenerica;
import imss.msplaca.reportes.models.dto.SolicitudProveedorDTO;
import imss.msplaca.reportes.models.request.OrdenReporteRequest;
import imss.msplaca.reportes.security.UsuarioClaims;

public interface ReporteService {

	RespuestaGenerica<SolicitudProveedorDTO> consultarDatosSolicitudExtraordinariaProveedor(Long idSolicitudProveedor);


	byte[] obtenerReporteSolicitudExtraordinariaProveedor(Long idSolicitudProveedor, Integer idFormato);

	byte[] obtenerReporteOrdenCompra(OrdenReporteRequest request, UsuarioClaims usuarioClaims);

	ResponseEntity<RespuestaGenerica<Object>> consultaAnio();

	ResponseEntity<RespuestaGenerica<Object>> consultarFechaPeriodos(Long idPeriodo);

	byte[] obtenerReporteRequisicionInterna(OrdenReporteRequest request, UsuarioClaims usuarioClaims);

	byte[] obtenerReporteMinutasPorRacion(OrdenReporteRequest request, UsuarioClaims usuarioClaims);

}
