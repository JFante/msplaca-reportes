package imss.msplaca.reportes.controllers;


import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import imss.msplaca.reportes.common.response.RespuestaGenerica;
import imss.msplaca.reportes.enums.FormatoReporte;
import imss.msplaca.reportes.models.dto.SolicitudProveedorDTO;
import imss.msplaca.reportes.models.request.OrdenReporteRequest;
import imss.msplaca.reportes.security.UsuarioClaims;
import imss.msplaca.reportes.services.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequestMapping("/api/v1/reportes")
@RequiredArgsConstructor
public class ReportesController {

	private final ReporteService reporteService;


	@GetMapping("/consulta-solicitud-extraordinaria/{idSolicitudProveedor}")
	@Operation(summary = "consultar los Datos para el reporte de Solicitud Extraordinaria Proveedor")
	public ResponseEntity<RespuestaGenerica<SolicitudProveedorDTO>> consultarDatosSolicitudExtraordinariaProveedor(
			@PathVariable Long idSolicitudProveedor) {
		log.info("Buscando solicitud extraordinaria por id: {}", idSolicitudProveedor);
		var response = reporteService.consultarDatosSolicitudExtraordinariaProveedor(idSolicitudProveedor);
		if (null == response || !response.isExito()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
		}
		return ResponseEntity.ok(response);
	}

	@GetMapping("/solicitud-extraordinaria/{idSolicitudProveedor}")
	@Operation(summary = "Descargar reporte de Solicitud Extraordinaria Proveedor (1=PDF, 2=XLSX)")
	public ResponseEntity<byte[]> descargarReporteSolicitudExtraordinariaProveedor(
			@PathVariable Long idSolicitudProveedor, 
			@RequestParam(defaultValue = "1") Integer idFormato) {
		log.info("Descargando reporte solicitud extraordinaria por id: {} formato: {}", idSolicitudProveedor, idFormato);
		byte[] reporteBytes = reporteService.obtenerReporteSolicitudExtraordinariaProveedor(idSolicitudProveedor, idFormato);
		HttpHeaders headers = new HttpHeaders();
		if (FormatoReporte.XLSX.getId() == idFormato) {
			headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
			headers.setContentDispositionFormData("attachment", "solicitudExtraordinaria.xlsx");
		} else if (FormatoReporte.PDF.getId() == idFormato) {
			headers.setContentType(MediaType.APPLICATION_PDF);
			headers.setContentDispositionFormData("attachment", "solicitudExtraordinaria.pdf");
		}
		headers.setContentLength(reporteBytes.length);
		return new ResponseEntity<>(reporteBytes, headers, HttpStatus.OK);
	}
	
	

	@PostMapping("/orden-compra")
	@Operation(summary = "Descargar reporte de Orden de Compra (1=PDF, 2=XLSX)")
	public ResponseEntity<byte[]> descargarReporteOrdenCompra(@RequestBody OrdenReporteRequest request,
			@AuthenticationPrincipal UsuarioClaims usuarioClaims) {
		log.info("Descargando reporte orden de compra: {}", request);
		byte[] reporteBytes = reporteService.obtenerReporteOrdenCompra(request, usuarioClaims);
		HttpHeaders headers = new HttpHeaders();
		if (FormatoReporte.XLSX.getId() == request.getIdFormato().intValue()) {
			headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
			headers.setContentDispositionFormData("attachment", "ordenCompra.xlsx");
		} else {
			headers.setContentType(MediaType.APPLICATION_PDF);
			headers.setContentDispositionFormData("attachment", "ordenCompra.pdf");
		}
		headers.setContentLength(reporteBytes.length);
		return new ResponseEntity<>(reporteBytes, headers, HttpStatus.OK);
	}

	@PostMapping("/requisicion-interna")
	@Operation(summary = "Descargar reporte de Requisicion Interna (1=PDF, 2=XLSX)")
	public ResponseEntity<byte[]> descargarReporteRequisicionInterna(@RequestBody OrdenReporteRequest request,
			@AuthenticationPrincipal UsuarioClaims usuarioClaims) {
		log.info("Descargando reporte requisición interna: {}", request);
		byte[] reporteBytes = reporteService.obtenerReporteRequisicionInterna(request, usuarioClaims);
		HttpHeaders headers = new HttpHeaders();
		if (FormatoReporte.XLSX.getId() == request.getIdFormato().intValue()) {
			headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
			headers.setContentDispositionFormData("attachment", "requisicionInterna.xlsx");
		} else {
			headers.setContentType(MediaType.APPLICATION_PDF);
			headers.setContentDispositionFormData("attachment", "requisicionInterna.pdf");
		}
		headers.setContentLength(reporteBytes.length);
		return new ResponseEntity<>(reporteBytes, headers, HttpStatus.OK);
	}

	@PostMapping("/minutas-por-racion")
	@Operation(summary = "Descargar reporte de Minutas Desarrolladas por Ración (1=PDF, 2=XLSX)")
	public ResponseEntity<byte[]> descargarReporteMinutasPorRacion(@RequestBody OrdenReporteRequest request,
			@AuthenticationPrincipal UsuarioClaims usuarioClaims) {
		log.info("Descargando reporte minutas desarrolladas por ración: {}", request);
		byte[] reporteBytes = reporteService.obtenerReporteMinutasPorRacion(request, usuarioClaims);
		HttpHeaders headers = new HttpHeaders();
		if (FormatoReporte.XLSX.getId() == request.getIdFormato().intValue()) {
			headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
			headers.setContentDispositionFormData("attachment", "minutasPorRacion.xlsx");
		} else {
			headers.setContentType(MediaType.APPLICATION_PDF);
			headers.setContentDispositionFormData("attachment", "minutasPorRacion.pdf");
		}
		headers.setContentLength(reporteBytes.length);
		return new ResponseEntity<>(reporteBytes, headers, HttpStatus.OK);
	}


	@Operation(summary = "Consultar anos de minuta", description = "Obtiene el listado de los anos disponibles para la captura y consulta de minutas.")
	@GetMapping("/consultar-anios")
	public ResponseEntity<RespuestaGenerica<Object>> consultaAnio() {
		return reporteService.consultaAnio();
	}

	@Operation(summary = "Consultar fechas de un periodo", description = "Obtiene las fechas del periodo correspondientes al ano seleccionado.")
	@GetMapping("/consultar-fechas-periodos")
	public ResponseEntity<RespuestaGenerica<Object>> consultarFechaPeriodos(
			@Parameter(description = "Identificador del anio", example = "1", required = true) @RequestParam Long idPeriodo) {

		return reporteService.consultarFechaPeriodos(idPeriodo);
	}
}
