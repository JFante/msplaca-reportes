package imss.msplaca.reportes.services.impl;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import imss.msplaca.reportes.common.response.RespuestaGenerica;
import imss.msplaca.reportes.enums.FormatoReporte;
import imss.msplaca.reportes.enums.TipoReporte;
import imss.msplaca.reportes.models.dto.GrupoIngredienteDTO;
import imss.msplaca.reportes.models.dto.IngredienteDTO;
import imss.msplaca.reportes.models.dto.IngredienteRacionDTO;
import imss.msplaca.reportes.models.dto.IngredienteRacionRowDTO;
import imss.msplaca.reportes.models.dto.MinutaVariedadDTO;
import imss.msplaca.reportes.models.dto.PeriodoFechasDTO;
import imss.msplaca.reportes.models.dto.ReporteDto;
import imss.msplaca.reportes.models.dto.SolicitudIngredienteDTO;
import imss.msplaca.reportes.models.dto.SolicitudProveedorDTO;
import imss.msplaca.reportes.models.request.OrdenReporteRequest;
import imss.msplaca.reportes.repository.mapper.CatalogoMapper;
import imss.msplaca.reportes.repository.mapper.ReporteMapper;
import imss.msplaca.reportes.repository.mapper.ReporteMinutaDesarrolladaRacionMapper;
import imss.msplaca.reportes.repository.mapper.ReporteOrdenCompraMapper;
import imss.msplaca.reportes.repository.mapper.ReporteRequisionInternaMapper;
import imss.msplaca.reportes.repository.mapper.SolicitudProveedorMapper;
import imss.msplaca.reportes.security.UsuarioClaims;
import imss.msplaca.reportes.services.FechaUtilService;
import imss.msplaca.reportes.services.ReporteService;
import imss.msplaca.reportes.utils.Constantes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.engine.type.BandTypeEnum;
import net.sf.jasperreports.export.ExporterInputItem;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleExporterInputItem;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import net.sf.jasperreports.pdf.JRPdfExporter;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {

	private final ReporteMapper reporteMapper;
	private final SolicitudProveedorMapper solicitudProveedorMapper;
	private final CatalogoMapper catalogoMapper;
	private final FechaUtilService fechaUtilService;
	private final ReporteRequisionInternaMapper reporteRequisionInternaMapper;
	private final ReporteOrdenCompraMapper reporteOrdenCompraMapper;
	private final ReporteMinutaDesarrolladaRacionMapper reporteMinutaDesarrolladaRacionMapper;
	
	@Override
	public RespuestaGenerica<SolicitudProveedorDTO> consultarDatosSolicitudExtraordinariaProveedor(Long idSolicitudProveedor) {
		log.info("consultarDatosSolicitudExtraordinariaProveedor {} ", idSolicitudProveedor);
		var solicitudProveedor = solicitudProveedorMapper.buscarSolicitudDetallePorId(idSolicitudProveedor);
		if (solicitudProveedor == null) {
			return new RespuestaGenerica<>(false, "Solicitud no encontrada", null);
		}
		
		var ingredientesSolicitud = solicitudProveedorMapper.obtenerIngredientesPorSolicitud(idSolicitudProveedor);
		List<SolicitudIngredienteDTO> ingredientesRepote = this.obtenerIngredientesTotales(ingredientesSolicitud);
		solicitudProveedor.setIngredientesSolicitud(ingredientesSolicitud);

		solicitudProveedor.setIngredientesSolicitudReporte(ingredientesRepote);
		solicitudProveedor.setCoordinacion(this.obtenerCoordinacionUnidadMedica(solicitudProveedor.getIdUmf()));
		return new RespuestaGenerica<>(true, "Solicitud encontrada", solicitudProveedor);
	}

	/***
	 *
	 * @param request
	 * @param usuarioClaims
	 * @return
	 */
	private ReporteDto guardarDatosReporte(OrdenReporteRequest request, UsuarioClaims usuarioClaims) {
		Long consecutivo = reporteMapper.obtenerSiguienteConsecutivo(request.getIdReporte(), String.format("%02d", LocalDate.now().getYear() % 100));
		Long idUsuarioSesion = usuarioClaims.getIdUsuario();
		Integer numAnio = fechaUtilService.obtenerAnioActual();
		ReporteDto reporte = ReporteDto.builder()
				.desFolio(generarFolio(request.getIdReporte(), request.getIdUnidad(), request.getIdServicio(), consecutivo))
				.idUmf(request.getIdUnidad())
				.idServicio(request.getIdServicio())
				.idTipoReporte(request.getIdReporte())
				.numConsecutivo(consecutivo)
				.numAnio(numAnio)
				.idPeriodo(request.getIdPeriodo())
				.fechaInicio(request.getFechaInicio())
				.fechaFin(request.getFechaFin())
				.indActivo(true)
				.idUsuarioAlta(idUsuarioSesion)
				.build();

		reporteMapper.insert(reporte);
		return reporte;
	}

	/***
	 * Busca si ya existe un reporte con la misma combinación de tipo de
	 * reporte, umf, servicio, año y periodo (fechaInicio/fechaFin), para
	 * reutilizar su folio en vez de generar uno nuevo.
	 *
	 * @param request
	 * @return el reporte ya existente, o null si no hay coincidencia
	 */
	private ReporteDto obtenerReporteExistente(OrdenReporteRequest request) {
		Integer numAnio = fechaUtilService.obtenerAnioActual();
		ReporteDto filtro = ReporteDto.builder()
				.idTipoReporte(request.getIdReporte())
				.idUmf(request.getIdUnidad())
				.idServicio(request.getIdServicio())
				.numAnio(numAnio)
				.fechaInicio(request.getFechaInicio())
				.fechaFin(request.getFechaFin())
				.build();
		return reporteMapper.buscarReporteExistente(filtro);
	}

	/***
	 * @param idTipoReporte
	 * @return
	 */
	private TipoReporte obtenerTipoReporte(Long idTipoReporte) {
		return Arrays.stream(TipoReporte.values())
				.filter(t -> t.getIdTipoReporte().equals(idTipoReporte))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Tipo de reporte no encontrado para id: " + idTipoReporte));
	}

	/***
	 * Folio = clave del reporte (3) + clave presupuestal de la unidad (12) +
	 * año actual (2) + consecutivo (2).
	 *
	 * Para requisición interna se agrega además la clave de servicio (2), ya
	 * que ese reporte asigna un folio por cada ciclo semanal + servicio.
	 *
	 * @param idReporte
	 * @param idUnidad
	 * @param idServicio
	 * @param consecutivo
	 * @return
	 */
	private String generarFolio(Long idReporte, Long idUnidad, Long idServicio, Long consecutivo) {

		TipoReporte tipoReporte = obtenerTipoReporte(idReporte);

		var unidad = catalogoMapper.buscarUmfPorId(idUnidad);
		if (unidad == null || StringUtils.isBlank(unidad.clave())) {
			throw new IllegalArgumentException("Unidad no encontrada para id: " + idUnidad);
		}

		String cveReporteCompleto = tipoReporte.getCveReporte();
		String cveReporte = cveReporteCompleto.substring(cveReporteCompleto.length() - 3);
		String cveUnidad = unidad.clave();
		String anioActual = String.format("%02d", LocalDate.now().getYear() % 100);
		String cveConsecutivo = String.format("%02d", consecutivo);

		String folio = cveReporte + cveUnidad + anioActual + cveConsecutivo;

		if (TipoReporte.REPORTE_REQUISICION_INTERNA.equals(tipoReporte)) {
			var servicio = catalogoMapper.buscarServicioPorId(idServicio);
			if (servicio == null || StringUtils.isBlank(servicio.clave())) {
				throw new IllegalArgumentException("Servicio no encontrado para id: " + idServicio);
			}
			folio += servicio.clave();
		}

		return folio;
	}


	private String generarFolioOrdenCompra(Long idReporte, Long idUnidad, String cveGrupo, Long consecutivo) {

		TipoReporte tipoReporte = obtenerTipoReporte(idReporte);

		var unidad = catalogoMapper.buscarUmfPorId(idUnidad);
		if (unidad == null || StringUtils.isBlank(unidad.clave())) {
			throw new IllegalArgumentException("Unidad no encontrada para id: " + idUnidad);
		}
		if (StringUtils.isBlank(cveGrupo)) {
			throw new IllegalArgumentException("Grupo de ingrediente sin clave para folio de orden de compra");
		}

		String cveReporteCompleto = tipoReporte.getCveReporte();
		String cveReporte = cveReporteCompleto.substring(cveReporteCompleto.length() - 2);
		String cveGrupoFolio = cveGrupo.substring(0, Math.min(2, cveGrupo.length()));
		String cveUnidad = unidad.clave();
		String anioActual = String.format("%02d", LocalDate.now().getYear() % 100);
		String cveConsecutivo = String.format("%04d", consecutivo);

		return cveReporte + cveGrupoFolio + cveUnidad + anioActual + cveConsecutivo;
	}

	/***
	 * Busca si ya existe un reporte de orden de compra con la misma
	 * combinación de tipo de reporte, umf, grupo de ingrediente, año y
	 * periodo (fechaInicio/fechaFin), para reutilizar su folio en vez de
	 * generar uno nuevo.
	 *
	 * @param request
	 * @param cveGrupo
	 * @return el reporte ya existente, o null si no hay coincidencia
	 */
	private ReporteDto obtenerReporteExistenteOrdenCompra(OrdenReporteRequest request, String cveGrupo) {
		Integer numAnio = fechaUtilService.obtenerAnioActual();
		ReporteDto filtro = ReporteDto.builder()
				.idTipoReporte(request.getIdReporte())
				.idUmf(request.getIdUnidad())
				.cveGrupo(cveGrupo)
				.numAnio(numAnio)
				.fechaInicio(request.getFechaInicio())
				.fechaFin(request.getFechaFin())
				.build();
		return reporteMapper.buscarReporteExistenteOrdenCompra(filtro);
	}

	/***
	 * Guarda el reporte de orden de compra para el grupo de ingrediente
	 * indicado, asignándole folio (RN063) y consecutivo propios de ese
	 * grupo.
	 *
	 * @param request
	 * @param usuarioClaims
	 * @param grupoIngrediente
	 * @return
	 */
	private ReporteDto guardarDatosReporteOrdenCompra(OrdenReporteRequest request, UsuarioClaims usuarioClaims,
			GrupoIngredienteDTO grupoIngrediente) {
		Integer numAnio = fechaUtilService.obtenerAnioActual();
		String cveGrupo = grupoIngrediente.getCveGrupo();
		Long consecutivo = reporteMapper.obtenerSiguienteConsecutivoOrdenCompra(request.getIdReporte(), cveGrupo, numAnio);
		Long idUsuarioSesion = usuarioClaims.getIdUsuario();

		ReporteDto reporte = ReporteDto.builder()
				.desFolio(generarFolioOrdenCompra(request.getIdReporte(), request.getIdUnidad(), cveGrupo, consecutivo))
				.cveGrupo(cveGrupo)
				.idUmf(request.getIdUnidad())
				.idServicio(request.getIdServicio())
				.idTipoReporte(request.getIdReporte())
				.numConsecutivo(consecutivo)
				.numAnio(numAnio)
				.idPeriodo(request.getIdPeriodo())
				.fechaInicio(request.getFechaInicio())
				.fechaFin(request.getFechaFin())
				.indActivo(true)
				.idUsuarioAlta(idUsuarioSesion)
				.build();

		reporteMapper.insert(reporte);
		return reporte;
	}

	@Override
	public byte[] obtenerReporteSolicitudExtraordinariaProveedor(Long idSolicitudProveedor,Integer idFormato) {
		log.info("obtenerReporteSolicitudExtraordinariaProveedor {}  {} ", idSolicitudProveedor, idFormato);

		var solicitudProveedor = solicitudProveedorMapper.buscarSolicitudDetallePorId(idSolicitudProveedor);
		var ingredientesSolicitud = solicitudProveedorMapper.obtenerIngredientesPorSolicitud(idSolicitudProveedor);
		solicitudProveedor.setCoordinacion(this.obtenerCoordinacionUnidadMedica(solicitudProveedor.getIdUmf()));

		byte[] bytesReporte = null;
		try {
			InputStream jasperStream = getClass().getResourceAsStream("/reportes/solicitudExtraordinariaProveedor/solicitudExtraordinariaProveedor.jasper");
			if (jasperStream == null) {
				throw new IllegalStateException("No se encontró la plantilla del reporte");
			}
			Map<String, Object> parameters = new HashMap<>();
			InputStream logoImss = getClass().getResourceAsStream("/reportes/img/logoImss.png");
			if (logoImss == null) {
				log.warn("No se encontró el logo del IMSS en /reportes/img/logoImss.png");
			}
			parameters.put("logoImss", logoImss);
			parameters.put("desFolio", solicitudProveedor.getDesFolio());
			parameters.put("unidad", solicitudProveedor.getUnidad());
			parameters.put("coordinacion", solicitudProveedor.getCoordinacion());
			parameters.put("nomUsuarioResponsable", solicitudProveedor.getNomUsuarioResponsable());
			parameters.put("matriculaResponsable", solicitudProveedor.getMatriculaResponsable());
			parameters.put("rolResponsable", solicitudProveedor.getRolResponsable());
			
			parameters.put("nomUsuarioAutorizado", solicitudProveedor.getNomUsuarioAutorizado());
			parameters.put("matriculaAutorizado", solicitudProveedor.getMatriculaAutorizado());
			parameters.put("rolAutorizado", solicitudProveedor.getRolAutorizado());
			parameters.put("esExcel", FormatoReporte.XLSX.getId() == idFormato);

			parameters.put("fechaRegistro", solicitudProveedor.getFechaRegistro());
			parameters.put("fechaEntrega", solicitudProveedor.getFechaEntrega());

			List<SolicitudIngredienteDTO> ingredientesReporte = this.obtenerIngredientesTotales(ingredientesSolicitud);
			JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(ingredientesReporte);
			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperStream, parameters, dataSource);
			bytesReporte=exportarReporte(jasperPrint, idFormato);
			return bytesReporte;
		} catch (Exception e) {
			log.error("Error al generar el reporte de solicitud extraordinaria proveedor", e);
			throw new RuntimeException("Error al generar el reporte", e);
			
		}
	}


	/***
	 * @param ingredientes
	 * @return
	 */
	private List<SolicitudIngredienteDTO> obtenerIngredientesTotales(List<SolicitudIngredienteDTO> ingredientes) {
		List<SolicitudIngredienteDTO> ingredientesTotales = new ArrayList<>();

		if (CollectionUtils.isEmpty(ingredientes)) {
			return List.of();
		}

		Map<List<Long>, List<SolicitudIngredienteDTO>> mapIngredientesUnicos = ingredientes.stream()
				.collect(Collectors.groupingBy(
						fila -> List.of(fila.getIdIngrediente(), fila.getIdPresentacion()),
						LinkedHashMap::new,
						Collectors.toList()));

		for (List<SolicitudIngredienteDTO> ingrediente : mapIngredientesUnicos.values()) {
			SolicitudIngredienteDTO fila = ingrediente.getFirst();
			BigDecimal cantidadTotalIngrediente = ingrediente.stream()
					.map(f -> f.getNumCantidad() == null ? BigDecimal.ZERO : f.getNumCantidad())
					.reduce(BigDecimal.ZERO, BigDecimal::add);

			ingredientesTotales.add(SolicitudIngredienteDTO.builder()
					.idSolicitudIngrediente(fila.getIdSolicitudIngrediente())
					.idIngrediente(fila.getIdIngrediente())
					.cveIngrediente(fila.getCveIngrediente())
					.desIngrediente(fila.getDesIngrediente())
					.idPresentacion(fila.getIdPresentacion())
					.desPresentacion(fila.getDesPresentacion())
					.letraPresentacion(fila.getLetraPresentacion())
					.idGrupoIngrediente(fila.getIdGrupoIngrediente())
					.desGrupoIngrediente(fila.getDesGrupoIngrediente())
					.letraGrupoIngrediente(fila.getLetraGrupoIngrediente())
					.numCantidad(cantidadTotalIngrediente)
					.descUnidad(fila.getDescUnidad())
					.build());
		}
		return ingredientesTotales;
	}

    @Override
    public ResponseEntity<RespuestaGenerica<Object>> consultaAnio() {
            return ResponseEntity.ok(
                new RespuestaGenerica<>(true,
                        "Consulta exitosa",
                        catalogoMapper.consultarAnios()));
    }

    @Override
    public ResponseEntity<RespuestaGenerica<Object>> consultarFechaPeriodos(Long idPeriodo) {
          return ResponseEntity.ok(
                new RespuestaGenerica<>(true,
                        "Consulta exitosa",
                        catalogoMapper.consultarFechasPeriodo(idPeriodo)));
    }

	@Override
	@Transactional
	public byte[] obtenerReporteOrdenCompra(OrdenReporteRequest request, UsuarioClaims usuarioClaims) {
		log.info("obtenerReporteOrdenCompra {}", request);

		//calculo de periodos en base a fecha inicio y fecha fin
		List<PeriodoFechasDTO> periodosSemanales = fechaUtilService.obtenerPeriodosSemanales(request.getFechaInicio(),request.getFechaFin(), Constantes.FORMATO_DD_MM_YYYY);
		log.info("periodosSemanales: {}", periodosSemanales);
		try {
			List<JasperPrint> jasperPrints = new ArrayList<>();
			for (PeriodoFechasDTO periodo : periodosSemanales) {
				
				request.setFechaInicio(periodo.getFechaInicio());
				request.setFechaFin(periodo.getFechaFin());

				// datos del periodo, compartidos por todos los grupos de ese periodo
				List<LinkedHashMap<String, Object>> resumenMinutaSemana = reporteOrdenCompraMapper.obtenerResumenMinutaSemana(request);
				List<GrupoIngredienteDTO> gruposIngredientes = reporteOrdenCompraMapper.obtenerGruposIngrediente(request);

				List<String> fechasSurtido = obtenerColumnasPorConcepto(resumenMinutaSemana, Constantes.CONCEPTO_DIA_SURTIDO);
				List<String> fechasMinuta = obtenerColumnasPorConcepto(resumenMinutaSemana, Constantes.CONCEPTO_FECHA_MINUTA);
				List<String> minutas = obtenerColumnasPorConcepto(resumenMinutaSemana, Constantes.CONCEPTO_MINUTA);

				// 1 reporte (1 folio) por cada grupo de alimentos dentro del periodo
				for (GrupoIngredienteDTO grupoIngrediente : gruposIngredientes) {
					jasperPrints.add(generarJasperPrintOrdenCompra(request, usuarioClaims, grupoIngrediente,fechasSurtido, fechasMinuta, minutas));
				}
			}

			List<ExporterInputItem> exporterItems = jasperPrints.stream()
					.map(SimpleExporterInputItem::new)
					.collect(Collectors.toList());

			JRPdfExporter exporter = new JRPdfExporter();
			exporter.setExporterInput(new SimpleExporterInput(exporterItems));
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(baos));
			exporter.exportReport();
			return baos.toByteArray();
		} catch (Exception e) {
			log.error("Error al generar el reporte de orden de compra", e);
			throw new RuntimeException("Error al generar el reporte", e);
		}
	}

	/**
	 * Genera el JasperPrint de la orden de compra para un grupo de alimentos
	 * dentro del periodo semanal (fechaInicio/fechaFin) 
	 *
	 * @param request request con fechaInicio/fechaFin del periodo ya seteados
	 * @param grupoIngrediente grupo de alimentos a incluir en este reporte
	 * @param fechasSurtido/fechasMinuta/minutas datos del periodo, ya calculados una vez y reutilizados por cada grupo
	 * @return JasperPrint con el reporte llenado para ese periodo+grupo
	 */
	private JasperPrint generarJasperPrintOrdenCompra(OrdenReporteRequest request, UsuarioClaims usuarioClaims,
			GrupoIngredienteDTO grupoIngrediente, List<String> fechasSurtido, List<String> fechasMinuta,
			List<String> minutas) throws JRException {
		
		log.info("generarJasperPrintOrdenCompra {} grupoIngrediente={}", request, grupoIngrediente.getIdGrupoIngrediente());

		// folio por periodo+grupo (RN063); se reutiliza si ya existe uno para esta combinación
		ReporteDto reporte = obtenerReporteExistenteOrdenCompra(request, grupoIngrediente.getCveGrupo());
		if (reporte == null) {
			reporte = guardarDatosReporteOrdenCompra(request, usuarioClaims, grupoIngrediente);
		}

		var ingredientes = reporteOrdenCompraMapper.obtenerIngredientesPorGrupo(request,grupoIngrediente.getIdGrupoIngrediente());
		List<IngredienteDTO> ingredientesOrdenCompra = mapearIngredientesPorGrupo(ingredientes, grupoIngrediente);

		InputStream jasperStream = getClass().getResourceAsStream("/reportes/ordenCompra/ordenCompra.jasper");
		if (jasperStream == null) {
			throw new IllegalStateException("No se encontró la plantilla del reporte");
		}
		Map<String, Object> parameters = new HashMap<>();
		InputStream logoImss = getClass().getResourceAsStream("/reportes/img/logoImss.png");
		if (logoImss == null) {
			log.warn("No se encontró el logo del IMSS en /reportes/img/logoImss.png");
		}
		parameters.put("logoImss", logoImss);
		parameters.put("desFolio", reporte.getDesFolio());
		parameters.put("unidad", this.obtenerDescUnidad(request.getIdUnidad()));
		parameters.put("coordinacion", this.obtenerCoordinacionUnidadMedica(request.getIdUnidad()));
		parameters.put("esExcel", FormatoReporte.XLSX.getId() == request.getIdFormato());
		
		parameters.put("fechaInicio", request.getFechaInicio());
		parameters.put("fechaFin", request.getFechaFin());

		parameters.put("fechasSurtido", fechasSurtido);
		parameters.put("fechasMinuta", fechasMinuta);
		parameters.put("minutas", minutas);
		JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(ingredientesOrdenCompra);
		return JasperFillManager.fillReport(jasperStream, parameters, dataSource);
	}

	@Override
	@Transactional
	public byte[] obtenerReporteRequisicionInterna(OrdenReporteRequest request, UsuarioClaims usuarioClaims) {
		log.info("obtenerReporteRequisicionInterna {}", request);

		//calculo de periodos en base a fecha inicio y fecha fin
		List<PeriodoFechasDTO> periodosSemanales = fechaUtilService.obtenerPeriodosSemanales(request.getFechaInicio(), request.getFechaFin(), Constantes.FORMATO_DD_MM_YYYY);
		log.info("periodosSemanales: {}", periodosSemanales);

		try {
			List<JasperPrint> jasperPrints = new ArrayList<>();
			for (PeriodoFechasDTO periodo : periodosSemanales) {
				request.setFechaInicio(periodo.getFechaInicio());
				request.setFechaFin(periodo.getFechaFin());
				jasperPrints.add(generarJasperPrintRequisicionInterna(request, usuarioClaims));
			}

			List<ExporterInputItem> exporterItems = jasperPrints.stream()
					.map(SimpleExporterInputItem::new)
					.collect(Collectors.toList());

			JRPdfExporter exporter = new JRPdfExporter();
			exporter.setExporterInput(new SimpleExporterInput(exporterItems));
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(baos));
			exporter.exportReport();
			return baos.toByteArray();
		} catch (Exception e) {
			log.error("Error al generar el reporte de requisición interna", e);
			throw new RuntimeException("Error al generar el reporte", e);
		}
	}

	/**
	 * Genera el JasperPrint de la requisición interna para el periodo semanal
	 * (fechaInicio/fechaFin) actualmente seteado en el request.
	 *
	 * Si ya existe un reporte con la misma combinación de tipo de reporte,
	 * umf, servicio, año y periodo, se reutiliza su folio en vez de generar
	 * uno nuevo.
	 *
	 * @param request request con fechaInicio/fechaFin del periodo ya seteados
	 * @return JasperPrint con el reporte llenado para ese periodo
	 */
	private JasperPrint generarJasperPrintRequisicionInterna(OrdenReporteRequest request,UsuarioClaims usuarioClaims) throws JRException {
		log.info("generarJasperPrintRequisicionInterna {} ", request);

		ReporteDto reporte = obtenerReporteExistente(request);
		if (reporte == null) {
			reporte = this.guardarDatosReporte(request, usuarioClaims);
		}

		List<LinkedHashMap<String, Object>> resumenMinutaSemana = reporteRequisionInternaMapper.obtenerResumenMinutaSemana(request);
		List<GrupoIngredienteDTO> gruposIngredientes = reporteRequisionInternaMapper.obtenerGruposIngrediente(request);

		List<String> fechasSurtido = obtenerColumnasPorConcepto(resumenMinutaSemana, Constantes.CONCEPTO_DIA_SURTIDO);
		List<String> fechasMinuta = obtenerColumnasPorConcepto(resumenMinutaSemana, Constantes.CONCEPTO_FECHA_MINUTA);
		List<String> minutas = obtenerColumnasPorConcepto(resumenMinutaSemana, Constantes.CONCEPTO_MINUTA);

		//por cada grupo , sacamos su ingredientes
		List<IngredienteDTO> ingredientesRequisicion = new ArrayList<>();
		for (GrupoIngredienteDTO grupoIngrediente : gruposIngredientes) {
			var ingredientes = reporteRequisionInternaMapper.obtenerIngredientesPorGrupo(request, grupoIngrediente.getIdGrupoIngrediente());
			ingredientesRequisicion.addAll(mapearIngredientesPorGrupo(ingredientes, grupoIngrediente));
		}

		InputStream jasperStream = getClass().getResourceAsStream("/reportes/requisicionInterna/requisicionInterna.jasper");
		if (jasperStream == null) {
			throw new IllegalStateException("No se encontró la plantilla del reporte");
		}
		Map<String, Object> parameters = new HashMap<>();
		InputStream logoImss = getClass().getResourceAsStream("/reportes/img/logoImss.png");
		if (logoImss == null) {
			log.warn("No se encontró el logo del IMSS en /reportes/img/logoImss.png");
		}
		parameters.put("logoImss", logoImss);
		parameters.put("desFolio", reporte.getDesFolio());
		parameters.put("unidad", this.obtenerDescUnidad(request.getIdUnidad()));
		parameters.put("coordinacion", this.obtenerCoordinacionUnidadMedica(request.getIdUnidad()));
		parameters.put("descServicio", this.obtenerDescServicio(request.getIdServicio()));
		parameters.put("esExcel", FormatoReporte.XLSX.getId() == request.getIdFormato());

		parameters.put("fechaInicio", request.getFechaInicio());
		parameters.put("fechaFin", request.getFechaFin());

		parameters.put("fechasSurtido", fechasSurtido);
		parameters.put("fechasMinuta", fechasMinuta);
		parameters.put("minutas", minutas);

		JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(ingredientesRequisicion);
		return JasperFillManager.fillReport(jasperStream, parameters, dataSource);
	}

	@Override
	public byte[] obtenerReporteMinutasPorRacion(OrdenReporteRequest request, UsuarioClaims usuarioClaims) {
		log.info("obtenerReporteMinutasPorRacion {}", request);
		List<String> fechas = fechaUtilService.obtenerFechasEntreDias(request.getFechaInicio(), request.getFechaFin(),Constantes.FORMATO_DD_MM_YYYY);

		//se genera una por fecha
		try {
			List<JasperPrint> jasperPrints = new ArrayList<>();
			for (String fecha : fechas) {
				request.setFecha(fecha);
				jasperPrints.add(generarJasperPrintMinutasPorRacion(request));
			}
			List<ExporterInputItem> exporterItems = jasperPrints.stream().map(SimpleExporterInputItem::new).collect(Collectors.toList());
			JRPdfExporter exporter = new JRPdfExporter();
			exporter.setExporterInput(new SimpleExporterInput(exporterItems));
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(baos));
			exporter.exportReport();
			return baos.toByteArray();
		} catch (Exception e) {
			log.error("Error al generar el reporte de minutas desarrolladas por ración", e);
			throw new RuntimeException("Error al generar el reporte", e);
		}
	}

	/**
	 * Genera el JasperPrint de minutas desarrolladas por ración para la fecha
	 * actualmente seteada en el request.
	 *
	 * @param request request con la fecha ya seteada
	 * @return JasperPrint con el reporte llenado para esa fecha
	 */
	private JasperPrint generarJasperPrintMinutasPorRacion(OrdenReporteRequest request) throws JRException {
		List<IngredienteRacionDTO> ingredientesPlatilloReporte = new ArrayList<>();
		
		List<MinutaVariedadDTO> minutaVariedades = reporteMinutaDesarrolladaRacionMapper.obtenerMinutaVariedadPorFecha(request);
		// ahora se obtienen las variedades por el filtro
		List<IngredienteRacionRowDTO> ingredientesPlatillo = reporteMinutaDesarrolladaRacionMapper.buscarIngredientesPlatillo(request);

        Long idPlatilloActual = null;
        String nomPlatilloActual = null;
        List<Integer> racionesActuales = null;

		for (IngredienteRacionRowDTO row : ingredientesPlatillo) {

			if (row.esPlatillo()) {
				idPlatilloActual = parseLong(row.getColumna1());
				nomPlatilloActual = row.getColumna4();
				racionesActuales = toIntegerList(row);
				continue;
			}

			if (row.esIngrediente() && idPlatilloActual != null) {
				IngredienteRacionDTO dto = new IngredienteRacionDTO();

				dto.setIdPlatillo(idPlatilloActual);
				dto.setDesFolio(null);
				dto.setNomPlatillo(nomPlatilloActual);

				dto.setIdIngrediente(null);
				dto.setCveIngrediente(null);
				dto.setDesIngrediente(row.getColumna4());
				dto.setLetraPresentacion(row.getColumna2());
				dto.setColumnaP(row.getColumnaP());

				dto.setRacionesPorDieta(racionesActuales);
				dto.setCantidadIngredientePorDieta(toBigDecimalList(row));

				ingredientesPlatilloReporte.add(dto);
			}
		}

		InputStream jasperStream = getClass().getResourceAsStream("/reportes/minutaDesarrolladaRacion/minutaDesarrolladaRacion.jasper");
		if (jasperStream == null) {
			throw new IllegalStateException("No se encontró la plantilla del reporte");
		}
		Map<String, Object> parameters = new HashMap<>();
		InputStream logoImss = getClass().getResourceAsStream("/reportes/img/logoImss.png");
		if (logoImss == null) {
			log.warn("No se encontró el logo del IMSS en /reportes/img/logoImss.png");
		}
		parameters.put("logoImss", logoImss);
		
		
		parameters.put("unidad", this.obtenerDescUnidad(request.getIdUnidad()));
		parameters.put("coordinacion", this.obtenerCoordinacionUnidadMedica(request.getIdUnidad()));
		parameters.put("fechaInicio", request.getFechaInicio());
		parameters.put("fechaFin", request.getFechaFin());

		//solo para sacar la fehca y num
		MinutaVariedadDTO primeraMinuta = minutaVariedades.isEmpty() ? null : minutaVariedades.get(0);
		parameters.put("numeroMinuta", primeraMinuta == null || primeraMinuta.getNumMinuta() == null ? null : primeraMinuta.getNumMinuta().intValue());
		parameters.put("fechaMinuta", request.getFecha());

		parameters.put("esExcel", FormatoReporte.XLSX.getId() == request.getIdFormato());
		JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(ingredientesPlatilloReporte);
		return JasperFillManager.fillReport(jasperStream, parameters, dataSource);
	}

	/***
	 * Exporta un {@link JasperPrint} ya generado al formato solicitado. Para
	 * XLSX, antes de exportar quita las bandas de pageHeader/columnHeader de
	 * las páginas 2+ y el pageFooter de todas las páginas, para que el Excel
	 * resultante no repita encabezados/pies de página entre hojas.
	 *
	 * @param jasperPrint
	 * @param idFormato
	 * @return
	 */
	private byte[] exportarReporte(JasperPrint jasperPrint, Integer idFormato) throws JRException {
		if (FormatoReporte.XLSX.getId() == idFormato) {
			var pages = jasperPrint.getPages();

			for (int i = 0; i < pages.size(); i++) {
				final int idx = i;
				pages.get(i).getElements().removeIf(el -> {
					if (el.getOrigin() == null) return false;
					BandTypeEnum band = el.getOrigin().getBandType();
					return band == BandTypeEnum.PAGE_FOOTER
							|| (band == BandTypeEnum.PAGE_HEADER && idx > 0)
							|| (band == BandTypeEnum.COLUMN_HEADER && idx > 0);
				});
			}

			JRXlsxExporter exporter = new JRXlsxExporter();
			exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(baos));

			SimpleXlsxReportConfiguration xlsxConfig = new SimpleXlsxReportConfiguration();
			xlsxConfig.setRemoveEmptySpaceBetweenRows(true);
			xlsxConfig.setRemoveEmptySpaceBetweenColumns(true);
			xlsxConfig.setIgnorePageMargins(true);
			xlsxConfig.setOnePagePerSheet(false);
			xlsxConfig.setWhitePageBackground(false);
			xlsxConfig.setDetectCellType(true);
			exporter.setConfiguration(xlsxConfig);

			exporter.exportReport();
			return baos.toByteArray();
		}

		return JasperExportManager.exportReportToPdf(jasperPrint);
	}
	
	
	/***
	 * @param idUmf
	 * @return
	 */
	private String obtenerCoordinacionUnidadMedica(Long idUmf) {
		var unidad = catalogoMapper.buscarUmfPorId(idUmf);
		if (unidad == null || StringUtils.isBlank(unidad.clave())) {
			return "";
		}
		String clave = unidad.clave();
		if (clave.endsWith("2110")) {
			return Constantes.COORDINACION_PRIMER_NIVEL;
		}
		if (clave.endsWith("2151")) {
			return Constantes.COORDINACION_SEGUNDO_NIVEL;
		}
		if (clave.endsWith("2153")) {
			return Constantes.COORDINACION_ALTA_ESPECIALIDAD;
		}
		return "";
	}

	/***
	 * @param idUmf
	 * @return
	 */
	private String obtenerDescUnidad(Long idUmf) {
		var unidad = catalogoMapper.buscarUmfPorId(idUmf);
		if (unidad == null || StringUtils.isBlank(unidad.value())) {
			return "";
		}
		return unidad.value();
	}

	/***
	 * @param idServicio
	 * @return
	 */
	private String obtenerDescServicio(Long idServicio) {
		var servicio = catalogoMapper.buscarServicioPorId(idServicio);
		if (servicio == null || StringUtils.isBlank(servicio.value())) {
			return "";
		}
		return servicio.value();
	}
	
	/**
	 * Extrae los valores de la fila cuyo "concepto" coincide, en el mismo
	 * orden en el que la consulta los regresa (c1, c2, c3, c4, sD, c5, c6, c7).
	 *
	 * @param resumenMinutaSemana filas obtenidas de obtenerResumenMinutaSemana
	 * @param concepto            valor de la columna "concepto" a buscar
	 */
	private List<String> obtenerColumnasPorConcepto(List<LinkedHashMap<String, Object>> resumenMinutaSemana, String concepto) {
		Map<String, Object> fila = resumenMinutaSemana.stream()
				.filter(f -> concepto.equals(f.get("concepto")))
				.findFirst()
				.orElseGet(LinkedHashMap::new);

		return fila.values().stream()
				.skip(1) // omite la columna "concepto"
				.map(v -> (String) v)
				.collect(Collectors.toList());
	}

	/***
	 * Convierte las filas regresadas por
	 * {@link ReporteRequisionInternaMapper#obtenerIngredientesPorGrupo} en
	 * {@link IngredienteDTO} para un grupo de ingrediente en particular.
	 *
	 * @param ingredientes
	 * @param grupoIngrediente
	 * @return
	 */
	private List<IngredienteDTO> mapearIngredientesPorGrupo(List<LinkedHashMap<String, Object>> ingredientes,GrupoIngredienteDTO grupoIngrediente) {
		List<IngredienteDTO> ingredientesPorGrupo = new ArrayList<>();
		if (!CollectionUtils.isEmpty(ingredientes)) {
			for (LinkedHashMap<String, Object> fila : ingredientes) {
				Object idIngrediente = fila.get("id_ingrediente");

				ingredientesPorGrupo.add(
						IngredienteDTO.builder()
								.idIngrediente(idIngrediente == null ? null : ((Number) idIngrediente).longValue())
								.desIngrediente((String) fila.get("ingrediente"))
								.letraPresentacion((String) fila.get("presentacion"))
								.idGrupoIngrediente(grupoIngrediente.getIdGrupoIngrediente())
								.desGrupoIngrediente(grupoIngrediente.getDesGrupoIngrediente())
								.cveGrupo(grupoIngrediente.getCveGrupo())
								.letraGrupoIngrediente(grupoIngrediente.getLetraGrupoIngrediente())
								.presentacionGrupo(grupoIngrediente.getPresentacionGrupo())
								.unidadIngrediente((String) fila.get("unidadIngrediente"))
								.letraUnidadGrupoIngrediente(grupoIngrediente.getLetraUnidadGrupoIngrediente())
								.letraPresentacionGrupoIngrediente(grupoIngrediente.getLetraPresentacionGrupoIngrediente())
								.numCantidadPorDia(Stream.of("martes", "miercoles", "jueves", "viernes", "sabado_domingo","sabado", "domingo", "lunes", "total")
								.map(fila::get)
								.map(valor -> valor == null ? 0 : ((Number) valor).intValue())
								.collect(Collectors.toList()))
						.build());

			}

		}

		return ingredientesPorGrupo;
	}

	
	private List<Integer> toIntegerList(IngredienteRacionRowDTO row) {
		return List.of(parseInteger(row.getA()), parseInteger(row.getB()), parseInteger(row.getBlanda()),
				parseInteger(row.getEspecial()), parseInteger(row.getHc()), parseInteger(row.getNa()),
				parseInteger(row.getLip()), parseInteger(row.getSinColesisto()), parseInteger(row.getC()),
				parseInteger(row.getE()), parseInteger(row.getTotal()));
	}

	private List<BigDecimal> toBigDecimalList(IngredienteRacionRowDTO row) {
		return List.of(parseBigDecimal(row.getA()), parseBigDecimal(row.getB()), parseBigDecimal(row.getBlanda()),
				parseBigDecimal(row.getEspecial()), parseBigDecimal(row.getHc()), parseBigDecimal(row.getNa()),
				parseBigDecimal(row.getLip()), parseBigDecimal(row.getSinColesisto()), parseBigDecimal(row.getC()),
				parseBigDecimal(row.getE()), parseBigDecimal(row.getTotal()));
	}

	private Integer parseInteger(String value) {
		if (value == null || value.isBlank()) {
			return 0;
		}

		return new BigDecimal(value.trim()).setScale(0, RoundingMode.DOWN).intValue();
	}

	private BigDecimal parseBigDecimal(String value) {
		if (value == null || value.isBlank()) {
			return BigDecimal.ZERO.setScale(2);
		}

		return new BigDecimal(value.trim()).setScale(2, RoundingMode.HALF_UP);
	}

	private Long parseLong(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}

		return Long.valueOf(value.trim());
	}

}
