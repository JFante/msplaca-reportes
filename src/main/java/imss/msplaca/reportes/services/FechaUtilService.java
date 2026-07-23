package imss.msplaca.reportes.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import imss.msplaca.reportes.models.dto.PeriodoFechasDTO;

public interface FechaUtilService {

	Date convertirCadenaFecha(String fecha, String formato);

	String convertirFechaCadena(Date fecha, String formato);

	String convertirLocalDateTimeACadena(LocalDateTime fecha, String formato);

	String convertirLocalDateTimeACadena(LocalDateTime fecha, String formato, Locale locale);

	String convertirLocalDateACadena(LocalDate fecha, String formato);

	String formatearFecha(LocalDate fecha);

	LocalDate calcularMartesDeFecha(LocalDate fecha);

	LocalDate convertirCadenaALocalDate(String fecha, String formato);

	List<String> obtenerFechasEntreDias(String fechaInicio, String fechaFin, String formato);

	List<PeriodoFechasDTO> obtenerPeriodosSemanales(String fechaInicio, String fechaFin, String formato);

	Integer obtenerAnioActual();

}