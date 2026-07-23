/**
 * 
 */
package imss.msplaca.reportes.services.impl;

import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import imss.msplaca.reportes.models.dto.PeriodoFechasDTO;
import imss.msplaca.reportes.services.FechaUtilService;
import imss.msplaca.reportes.utils.Constantes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FechaUtilServiceImpl implements FechaUtilService {

	@Override
	public Date convertirCadenaFecha(String fecha, String formato) {
		try {
			SimpleDateFormat formatoFecha = new SimpleDateFormat(formato);
			return formatoFecha.parse(fecha);
		} catch (Exception e) {
			log.error("error convertirCadenaFecha", e);
			return null;
		}
	}

	@Override
	public String convertirFechaCadena(Date fecha, String formato) {
		String salida = "";
		if (StringUtils.isEmpty(formato)) {
			salida = "";
		} else {
			SimpleDateFormat sdf = new SimpleDateFormat(formato);
			salida = sdf.format(fecha);
		}
		return salida;
	}

	@Override
	public String convertirLocalDateTimeACadena(LocalDateTime fecha, String formato) {
		DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern(formato);
		String salida = "";
		if (StringUtils.isEmpty(formato)) {
			salida = "";
		} else {
			salida = fecha.format(customFormatter);
		}
		return salida;
	}

	@Override
	public String convertirLocalDateTimeACadena(LocalDateTime fecha, String formato, Locale locale) {
	    if (fecha == null) {
	        return "";
	    }
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formato, locale);
	    String resultado = fecha.format(formatter);

	    return resultado;
	}

	@Override
	public String convertirLocalDateACadena(LocalDate fecha, String formato) {
		if (fecha == null || StringUtils.isEmpty(formato)) {
			return "";
		}
		DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern(formato);
		return fecha.format(customFormatter);
	}

	@Override
	public String formatearFecha(LocalDate fecha) {
		return convertirLocalDateACadena(fecha, Constantes.FORMATO_DD_MM_YYYY);
	}

	@Override
	public LocalDate calcularMartesDeFecha(LocalDate fecha) {
		int offsetDesdeMartes = Math.floorMod(fecha.getDayOfWeek().getValue() - DayOfWeek.TUESDAY.getValue(), 7);
		return fecha.minusDays(offsetDesdeMartes);
	}

	@Override
	public LocalDate convertirCadenaALocalDate(String fecha, String formato) {
		if (StringUtils.isEmpty(fecha)) {
			return null;
		}
		return LocalDate.parse(fecha, DateTimeFormatter.ofPattern(formato));
	}

	@Override
	public List<String> obtenerFechasEntreDias(String fechaInicio, String fechaFin, String formato) {
		List<String> fechas = new ArrayList<>();
		if (StringUtils.isEmpty(fechaInicio) || StringUtils.isEmpty(fechaFin) || StringUtils.isEmpty(formato)) {
			return fechas;
		}
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formato);
		LocalDate fechaActual = LocalDate.parse(fechaInicio, formatter);
		LocalDate fechaFinal = LocalDate.parse(fechaFin, formatter);
		while (!fechaActual.isAfter(fechaFinal)) {
			fechas.add(fechaActual.format(formatter));
			fechaActual = fechaActual.plusDays(1);
		}
		return fechas;
	}

	@Override
	public List<PeriodoFechasDTO> obtenerPeriodosSemanales(String fechaInicio, String fechaFin, String formato) {
		List<PeriodoFechasDTO> periodos = new ArrayList<>();
		if (StringUtils.isEmpty(fechaInicio) || StringUtils.isEmpty(fechaFin) || StringUtils.isEmpty(formato)) {
			return periodos;
		}
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formato);
		// si la fecha de inicio no cae en martes, se ajusta al martes de esa misma semana
		LocalDate inicioPeriodo = calcularMartesDeFecha(LocalDate.parse(fechaInicio, formatter));
		LocalDate fechaFinal = LocalDate.parse(fechaFin, formatter);

		while (!inicioPeriodo.isAfter(fechaFinal)) {
			LocalDate finPeriodo = inicioPeriodo.plusDays(6);
			periodos.add(new PeriodoFechasDTO(inicioPeriodo.format(formatter), finPeriodo.format(formatter)));
			inicioPeriodo = inicioPeriodo.plusDays(7);
		}
		return periodos;
	}

	@Override
	public Integer obtenerAnioActual() {
		return LocalDate.now().getYear();
	}

}
