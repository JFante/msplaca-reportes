package imss.msplaca.reportes.services.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import imss.msplaca.reportes.models.dto.IngredienteDTO;
import imss.msplaca.reportes.models.dto.IngredienteRacionDTO;
import imss.msplaca.reportes.models.dto.OrdenCompraDTO;
import imss.msplaca.reportes.models.dto.SolicitudIngredienteDTO;
import imss.msplaca.reportes.services.FechaUtilService;
import imss.msplaca.reportes.services.ReporteUtilService;
import imss.msplaca.reportes.utils.Constantes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReporteUtilServiceImpl implements ReporteUtilService {

	private final FechaUtilService fechaUtilService;

	@Override
	public List<SolicitudIngredienteDTO> obtenerDatosPruebaSolicitudExtraordinaria() {
		List<SolicitudIngredienteDTO> ingredientesDummy = List.of(
			// ACEITES
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").desIngrediente("ACEITE DE AJONJOLI").cveIngrediente("2").desPresentacion("L").numCantidad(BigDecimal.valueOf(3)).numCantidadPorDia(cantidadPorDiaDummy(3)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").desIngrediente("ACEITE DE CARTAMO").cveIngrediente("3").desPresentacion("L").numCantidad(BigDecimal.valueOf(2)).numCantidadPorDia(cantidadPorDiaDummy(2)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").desIngrediente("ACEITE DE GIRASOL").cveIngrediente("4").desPresentacion("L").numCantidad(BigDecimal.valueOf(5)).numCantidadPorDia(cantidadPorDiaDummy(5)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").desIngrediente("ACEITE DE MAIZ").cveIngrediente("7").desPresentacion("L").numCantidad(BigDecimal.valueOf(7)).numCantidadPorDia(cantidadPorDiaDummy(7)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").desIngrediente("ACEITE DE OLIVA").cveIngrediente("8").desPresentacion("L").numCantidad(BigDecimal.valueOf(3)).numCantidadPorDia(cantidadPorDiaDummy(3)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").desIngrediente("ACEITE PURO DE CANOLA").cveIngrediente("8").desPresentacion("L").numCantidad(BigDecimal.valueOf(6)).numCantidadPorDia(cantidadPorDiaDummy(6)).build(),
			// LÁCTEOS
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(2L).desGrupoIngrediente("LÁCTEOS").desIngrediente("LECHE ENTERA").cveIngrediente("1").desPresentacion("L").numCantidad(BigDecimal.valueOf(10)).numCantidadPorDia(cantidadPorDiaDummy(10)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(2L).desGrupoIngrediente("LÁCTEOS").desIngrediente("LECHE DESCREMADA").cveIngrediente("2").desPresentacion("L").numCantidad(BigDecimal.valueOf(5)).numCantidadPorDia(cantidadPorDiaDummy(5)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(2L).desGrupoIngrediente("LÁCTEOS").desIngrediente("YOGURT NATURAL").cveIngrediente("3").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(8)).numCantidadPorDia(cantidadPorDiaDummy(8)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(2L).desGrupoIngrediente("LÁCTEOS").desIngrediente("QUESO FRESCO").cveIngrediente("4").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(4)).numCantidadPorDia(cantidadPorDiaDummy(4)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(2L).desGrupoIngrediente("LÁCTEOS").desIngrediente("CREMA").cveIngrediente("5").desPresentacion("L").numCantidad(BigDecimal.valueOf(3)).numCantidadPorDia(cantidadPorDiaDummy(3)).build(),
			// CEREALES
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(3L).desGrupoIngrediente("CEREALES").desIngrediente("ARROZ").cveIngrediente("1").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(20)).numCantidadPorDia(cantidadPorDiaDummy(20)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(3L).desGrupoIngrediente("CEREALES").desIngrediente("AVENA").cveIngrediente("2").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(15)).numCantidadPorDia(cantidadPorDiaDummy(15)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(3L).desGrupoIngrediente("CEREALES").desIngrediente("PASTA").cveIngrediente("3").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(12)).numCantidadPorDia(cantidadPorDiaDummy(12)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(3L).desGrupoIngrediente("CEREALES").desIngrediente("HARINA DE TRIGO").cveIngrediente("4").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(10)).numCantidadPorDia(cantidadPorDiaDummy(10)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(3L).desGrupoIngrediente("CEREALES").desIngrediente("PAN BLANCO").cveIngrediente("5").desPresentacion("Pieza").numCantidad(BigDecimal.valueOf(50)).numCantidadPorDia(cantidadPorDiaDummy(50)).build(),
			// CARNES
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(4L).desGrupoIngrediente("CARNES").desIngrediente("POLLO ENTERO").cveIngrediente("1").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(30)).numCantidadPorDia(cantidadPorDiaDummy(30)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(4L).desGrupoIngrediente("CARNES").desIngrediente("RES MOLIDA").cveIngrediente("2").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(25)).numCantidadPorDia(cantidadPorDiaDummy(25)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(4L).desGrupoIngrediente("CARNES").desIngrediente("CERDO LOMO").cveIngrediente("3").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(15)).numCantidadPorDia(cantidadPorDiaDummy(15)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(4L).desGrupoIngrediente("CARNES").desIngrediente("ATUN EN LATA").cveIngrediente("4").desPresentacion("Pieza").numCantidad(BigDecimal.valueOf(20)).numCantidadPorDia(cantidadPorDiaDummy(20)).build(),
			// VERDURAS
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(5L).desGrupoIngrediente("VERDURAS").desIngrediente("TOMATE ROJO").cveIngrediente("1").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(18)).numCantidadPorDia(cantidadPorDiaDummy(18)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(5L).desGrupoIngrediente("VERDURAS").desIngrediente("CEBOLLA").cveIngrediente("2").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(12)).numCantidadPorDia(cantidadPorDiaDummy(12)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(5L).desGrupoIngrediente("VERDURAS").desIngrediente("ZANAHORIA").cveIngrediente("3").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(10)).numCantidadPorDia(cantidadPorDiaDummy(10)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(5L).desGrupoIngrediente("VERDURAS").desIngrediente("PAPA").cveIngrediente("4").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(22)).numCantidadPorDia(cantidadPorDiaDummy(22)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(5L).desGrupoIngrediente("VERDURAS").desIngrediente("CHILE POBLANO").cveIngrediente("5").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(8)).numCantidadPorDia(cantidadPorDiaDummy(8)).build(),
			// FRUTAS
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").desIngrediente("MANZANA ROJA").cveIngrediente("1").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(15)).numCantidadPorDia(cantidadPorDiaDummy(15)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").desIngrediente("PLATANO TABASCO").cveIngrediente("2").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(20)).numCantidadPorDia(cantidadPorDiaDummy(20)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").desIngrediente("NARANJA").cveIngrediente("3").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(18)).numCantidadPorDia(cantidadPorDiaDummy(18)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").desIngrediente("MELON").cveIngrediente("4").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(12)).numCantidadPorDia(cantidadPorDiaDummy(12)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").desIngrediente("PAPAYA").cveIngrediente("5").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(10)).numCantidadPorDia(cantidadPorDiaDummy(10)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").desIngrediente("PERA").cveIngrediente("6").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(8)).numCantidadPorDia(cantidadPorDiaDummy(8)).build(),
			// LEGUMINOSAS
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(7L).desGrupoIngrediente("LEGUMINOSAS").desIngrediente("FRIJOL NEGRO").cveIngrediente("1").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(25)).numCantidadPorDia(cantidadPorDiaDummy(25)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(7L).desGrupoIngrediente("LEGUMINOSAS").desIngrediente("LENTEJA").cveIngrediente("2").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(15)).numCantidadPorDia(cantidadPorDiaDummy(15)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(7L).desGrupoIngrediente("LEGUMINOSAS").desIngrediente("GARBANZO").cveIngrediente("3").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(10)).numCantidadPorDia(cantidadPorDiaDummy(10)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(7L).desGrupoIngrediente("LEGUMINOSAS").desIngrediente("HABA SECA").cveIngrediente("4").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(8)).numCantidadPorDia(cantidadPorDiaDummy(8)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(7L).desGrupoIngrediente("LEGUMINOSAS").desIngrediente("SOYA EN GRANO").cveIngrediente("5").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(5)).numCantidadPorDia(cantidadPorDiaDummy(5)).build(),
			// CONDIMENTOS
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(8L).desGrupoIngrediente("CONDIMENTOS").desIngrediente("SAL DE MESA").cveIngrediente("1").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(6)).numCantidadPorDia(cantidadPorDiaDummy(6)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(8L).desGrupoIngrediente("CONDIMENTOS").desIngrediente("PIMIENTA NEGRA").cveIngrediente("2").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(2)).numCantidadPorDia(cantidadPorDiaDummy(2)).build(),
			SolicitudIngredienteDTO.builder().idGrupoIngrediente(8L).desGrupoIngrediente("CONDIMENTOS").desIngrediente("COMINO").cveIngrediente("3").desPresentacion("Kg").numCantidad(BigDecimal.valueOf(1)).numCantidadPorDia(cantidadPorDiaDummy(1)).build()
		);
		return ingredientesDummy;
	}

	@Override
	public OrdenCompraDTO obtenerDatosPruebaOrdenCompra() {
		return OrdenCompraDTO.builder()
			.desFolio("REPORCOAAA00100001")
			.unidad("HGO 001 - UMF 1")
			.coordinacion("COORDINACION DE ABASTO Y EQUIPAMIENTO")
			.fechaInicio("01/07/2026")
			.fechaFin("07/07/2026")
			.numeroMinuta(1)
			.fechaMinuta("04/05/2026")
			.descServicio("DESAYUNO")
			.build();
	}

	@Override
	public List<IngredienteDTO> obtenerDatosPruebaIngredientesOrdenCompra() {
		List<IngredienteDTO> ingredientesDummy = List.of(
			// ACEITES
			IngredienteDTO.builder().idIngrediente(1L).cveIngrediente("2").desIngrediente("ACEITE DE AJONJOLI").idPresentacion(1L).desPresentacion("L").letraPresentacion("L").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").letraGrupoIngrediente("A").numCantidadPorDia(cantidadPorDiaDummy(3)).build(),
			IngredienteDTO.builder().idIngrediente(2L).cveIngrediente("3").desIngrediente("ACEITE DE CARTAMO").idPresentacion(1L).desPresentacion("L").letraPresentacion("L").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").letraGrupoIngrediente("A").numCantidadPorDia(cantidadPorDiaDummy(2)).build(),
			IngredienteDTO.builder().idIngrediente(3L).cveIngrediente("4").desIngrediente("ACEITE DE GIRASOL").idPresentacion(1L).desPresentacion("L").letraPresentacion("L").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").letraGrupoIngrediente("A").numCantidadPorDia(cantidadPorDiaDummy(5)).build(),
			IngredienteDTO.builder().idIngrediente(4L).cveIngrediente("7").desIngrediente("ACEITE DE MAIZ").idPresentacion(1L).desPresentacion("L").letraPresentacion("L").fecEntrega(LocalDate.of(2026, 7, 7)).idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").letraGrupoIngrediente("A").numCantidadPorDia(cantidadPorDiaDummy(7)).build(),
			IngredienteDTO.builder().idIngrediente(5L).cveIngrediente("8").desIngrediente("ACEITE DE OLIVA").idPresentacion(1L).desPresentacion("L").letraPresentacion("L").fecEntrega(LocalDate.of(2026, 7, 7)).idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").letraGrupoIngrediente("A").numCantidadPorDia(cantidadPorDiaDummy(3)).build(),
			IngredienteDTO.builder().idIngrediente(6L).cveIngrediente("8").desIngrediente("ACEITE PURO DE CANOLA").idPresentacion(1L).desPresentacion("L").letraPresentacion("L").fecEntrega(LocalDate.of(2026, 7, 7)).idGrupoIngrediente(1L).desGrupoIngrediente("ACEITES").letraGrupoIngrediente("A").numCantidadPorDia(cantidadPorDiaDummy(6)).build(),
			// LÁCTEOS
			IngredienteDTO.builder().idIngrediente(7L).cveIngrediente("1").desIngrediente("LECHE ENTERA").idPresentacion(1L).desPresentacion("L").letraPresentacion("L").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(2L).desGrupoIngrediente("LÁCTEOS").letraGrupoIngrediente("B").numCantidadPorDia(cantidadPorDiaDummy(10)).build(),
			IngredienteDTO.builder().idIngrediente(8L).cveIngrediente("2").desIngrediente("LECHE DESCREMADA").idPresentacion(1L).desPresentacion("L").letraPresentacion("L").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(2L).desGrupoIngrediente("LÁCTEOS").letraGrupoIngrediente("B").numCantidadPorDia(cantidadPorDiaDummy(5)).build(),
			IngredienteDTO.builder().idIngrediente(9L).cveIngrediente("3").desIngrediente("YOGURT NATURAL").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(2L).desGrupoIngrediente("LÁCTEOS").letraGrupoIngrediente("B").numCantidadPorDia(cantidadPorDiaDummy(8)).build(),
			IngredienteDTO.builder().idIngrediente(10L).cveIngrediente("4").desIngrediente("QUESO FRESCO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 7)).idGrupoIngrediente(2L).desGrupoIngrediente("LÁCTEOS").letraGrupoIngrediente("B").numCantidadPorDia(cantidadPorDiaDummy(4)).build(),
			IngredienteDTO.builder().idIngrediente(11L).cveIngrediente("5").desIngrediente("CREMA").idPresentacion(1L).desPresentacion("L").letraPresentacion("L").fecEntrega(LocalDate.of(2026, 7, 7)).idGrupoIngrediente(2L).desGrupoIngrediente("LÁCTEOS").letraGrupoIngrediente("B").numCantidadPorDia(cantidadPorDiaDummy(3)).build(),
			// CEREALES
			IngredienteDTO.builder().idIngrediente(12L).cveIngrediente("1").desIngrediente("ARROZ").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 8)).idGrupoIngrediente(3L).desGrupoIngrediente("CEREALES").letraGrupoIngrediente("C").numCantidadPorDia(cantidadPorDiaDummy(20)).build(),
			IngredienteDTO.builder().idIngrediente(13L).cveIngrediente("2").desIngrediente("AVENA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 8)).idGrupoIngrediente(3L).desGrupoIngrediente("CEREALES").letraGrupoIngrediente("C").numCantidadPorDia(cantidadPorDiaDummy(15)).build(),
			IngredienteDTO.builder().idIngrediente(14L).cveIngrediente("3").desIngrediente("PASTA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 8)).idGrupoIngrediente(3L).desGrupoIngrediente("CEREALES").letraGrupoIngrediente("C").numCantidadPorDia(cantidadPorDiaDummy(12)).build(),
			IngredienteDTO.builder().idIngrediente(15L).cveIngrediente("4").desIngrediente("HARINA DE TRIGO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 9)).idGrupoIngrediente(3L).desGrupoIngrediente("CEREALES").letraGrupoIngrediente("C").numCantidadPorDia(cantidadPorDiaDummy(10)).build(),
			IngredienteDTO.builder().idIngrediente(16L).cveIngrediente("5").desIngrediente("PAN BLANCO").idPresentacion(3L).desPresentacion("Pieza").letraPresentacion("P").fecEntrega(LocalDate.of(2026, 7, 9)).idGrupoIngrediente(3L).desGrupoIngrediente("CEREALES").letraGrupoIngrediente("C").numCantidadPorDia(cantidadPorDiaDummy(50)).build(),
			// CARNES
			IngredienteDTO.builder().idIngrediente(17L).cveIngrediente("1").desIngrediente("POLLO ENTERO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(4L).desGrupoIngrediente("CARNES").letraGrupoIngrediente("D").numCantidadPorDia(cantidadPorDiaDummy(30)).build(),
			IngredienteDTO.builder().idIngrediente(18L).cveIngrediente("2").desIngrediente("RES MOLIDA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(4L).desGrupoIngrediente("CARNES").letraGrupoIngrediente("D").numCantidadPorDia(cantidadPorDiaDummy(25)).build(),
			IngredienteDTO.builder().idIngrediente(19L).cveIngrediente("3").desIngrediente("CERDO LOMO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 7)).idGrupoIngrediente(4L).desGrupoIngrediente("CARNES").letraGrupoIngrediente("D").numCantidadPorDia(cantidadPorDiaDummy(15)).build(),
			IngredienteDTO.builder().idIngrediente(20L).cveIngrediente("4").desIngrediente("ATUN EN LATA").idPresentacion(3L).desPresentacion("Pieza").letraPresentacion("P").fecEntrega(LocalDate.of(2026, 7, 7)).idGrupoIngrediente(4L).desGrupoIngrediente("CARNES").letraGrupoIngrediente("D").numCantidadPorDia(cantidadPorDiaDummy(20)).build(),
			// VERDURAS
			IngredienteDTO.builder().idIngrediente(21L).cveIngrediente("1").desIngrediente("TOMATE ROJO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(5L).desGrupoIngrediente("VERDURAS").letraGrupoIngrediente("E").numCantidadPorDia(cantidadPorDiaDummy(18)).build(),
			IngredienteDTO.builder().idIngrediente(22L).cveIngrediente("2").desIngrediente("CEBOLLA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(5L).desGrupoIngrediente("VERDURAS").letraGrupoIngrediente("E").numCantidadPorDia(cantidadPorDiaDummy(12)).build(),
			IngredienteDTO.builder().idIngrediente(23L).cveIngrediente("3").desIngrediente("ZANAHORIA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 7)).idGrupoIngrediente(5L).desGrupoIngrediente("VERDURAS").letraGrupoIngrediente("E").numCantidadPorDia(cantidadPorDiaDummy(10)).build(),
			IngredienteDTO.builder().idIngrediente(24L).cveIngrediente("4").desIngrediente("PAPA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 7)).idGrupoIngrediente(5L).desGrupoIngrediente("VERDURAS").letraGrupoIngrediente("E").numCantidadPorDia(cantidadPorDiaDummy(22)).build(),
			IngredienteDTO.builder().idIngrediente(25L).cveIngrediente("5").desIngrediente("CHILE POBLANO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 8)).idGrupoIngrediente(5L).desGrupoIngrediente("VERDURAS").letraGrupoIngrediente("E").numCantidadPorDia(cantidadPorDiaDummy(8)).build(),
			// FRUTAS
			IngredienteDTO.builder().idIngrediente(26L).cveIngrediente("1").desIngrediente("MANZANA ROJA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").letraGrupoIngrediente("F").numCantidadPorDia(cantidadPorDiaDummy(15)).build(),
			IngredienteDTO.builder().idIngrediente(27L).cveIngrediente("2").desIngrediente("PLATANO TABASCO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 6)).idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").letraGrupoIngrediente("F").numCantidadPorDia(cantidadPorDiaDummy(20)).build(),
			IngredienteDTO.builder().idIngrediente(28L).cveIngrediente("3").desIngrediente("NARANJA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 7)).idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").letraGrupoIngrediente("F").numCantidadPorDia(cantidadPorDiaDummy(18)).build(),
			IngredienteDTO.builder().idIngrediente(29L).cveIngrediente("4").desIngrediente("MELON").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 8)).idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").letraGrupoIngrediente("F").numCantidadPorDia(cantidadPorDiaDummy(12)).build(),
			IngredienteDTO.builder().idIngrediente(30L).cveIngrediente("5").desIngrediente("PAPAYA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 8)).idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").letraGrupoIngrediente("F").numCantidadPorDia(cantidadPorDiaDummy(10)).build(),
			IngredienteDTO.builder().idIngrediente(31L).cveIngrediente("6").desIngrediente("PERA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 9)).idGrupoIngrediente(6L).desGrupoIngrediente("FRUTAS").letraGrupoIngrediente("F").numCantidadPorDia(cantidadPorDiaDummy(8)).build(),
			// LEGUMINOSAS
			IngredienteDTO.builder().idIngrediente(32L).cveIngrediente("1").desIngrediente("FRIJOL NEGRO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 9)).idGrupoIngrediente(7L).desGrupoIngrediente("LEGUMINOSAS").letraGrupoIngrediente("G").numCantidadPorDia(cantidadPorDiaDummy(25)).build(),
			IngredienteDTO.builder().idIngrediente(33L).cveIngrediente("2").desIngrediente("LENTEJA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 9)).idGrupoIngrediente(7L).desGrupoIngrediente("LEGUMINOSAS").letraGrupoIngrediente("G").numCantidadPorDia(cantidadPorDiaDummy(15)).build(),
			IngredienteDTO.builder().idIngrediente(34L).cveIngrediente("3").desIngrediente("GARBANZO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 10)).idGrupoIngrediente(7L).desGrupoIngrediente("LEGUMINOSAS").letraGrupoIngrediente("G").numCantidadPorDia(cantidadPorDiaDummy(10)).build(),
			IngredienteDTO.builder().idIngrediente(35L).cveIngrediente("4").desIngrediente("HABA SECA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 10)).idGrupoIngrediente(7L).desGrupoIngrediente("LEGUMINOSAS").letraGrupoIngrediente("G").numCantidadPorDia(cantidadPorDiaDummy(8)).build(),
			IngredienteDTO.builder().idIngrediente(36L).cveIngrediente("5").desIngrediente("SOYA EN GRANO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 10)).idGrupoIngrediente(7L).desGrupoIngrediente("LEGUMINOSAS").letraGrupoIngrediente("G").numCantidadPorDia(cantidadPorDiaDummy(5)).build(),
			// CONDIMENTOS
			IngredienteDTO.builder().idIngrediente(37L).cveIngrediente("1").desIngrediente("SAL DE MESA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 10)).idGrupoIngrediente(8L).desGrupoIngrediente("CONDIMENTOS").letraGrupoIngrediente("H").numCantidadPorDia(cantidadPorDiaDummy(6)).build(),
			IngredienteDTO.builder().idIngrediente(38L).cveIngrediente("2").desIngrediente("PIMIENTA NEGRA").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 11)).idGrupoIngrediente(8L).desGrupoIngrediente("CONDIMENTOS").letraGrupoIngrediente("H").numCantidadPorDia(cantidadPorDiaDummy(2)).build(),
			IngredienteDTO.builder().idIngrediente(39L).cveIngrediente("3").desIngrediente("COMINO").idPresentacion(2L).desPresentacion("Kg").letraPresentacion("K").fecEntrega(LocalDate.of(2026, 7, 11)).idGrupoIngrediente(8L).desGrupoIngrediente("CONDIMENTOS").letraGrupoIngrediente("H").numCantidadPorDia(cantidadPorDiaDummy(1)).build()
		);
		return ingredientesDummy;
	}

	@Override
	public List<String> obtenerDatosPruebaFechasSurtido() {
		return List.of(
			"07/07/2026", // MARTES
			"08/07/2026", // MIÉRCOLES
			"09/07/2026", // JUEVES
			"10/07/2026", // VIERNES
			"11/07/2026 y 13/07/2026", // SÁBADO+DOM+LUN
			"11/07/2026", // sin nombre 1 (SÁBADO)
			"12/07/2026", // sin nombre 2 (DOMINGO)
			"13/07/2026", // LUNES
			"" // SEMANA
		);
	}

	@Override
	public List<String> obtenerDatosPruebaFechasMinuta() {
		return List.of(
			"01/07/2026", // MARTES
			"01/07/2026", // MIÉRCOLES
			"01/07/2026", // JUEVES
			"01/07/2026", // VIERNES
			"01/07/2026 y 01/07/2026", // SÁBADO+DOM+LUN
			"01/07/2026", // sin nombre 1 (SÁBADO)
			"01/07/2026", // sin nombre 2 (DOMINGO)
			"01/07/2026", // LUNES
			"" // SEMANA
		);
	}

	@Override
	public List<String> obtenerDatosPruebaMinutas() {
		return List.of(
			"1", // MARTES
			"2", // MIÉRCOLES
			"3", // JUEVES
			"4", // VIERNES
			"5 y 7", // SÁBADO+DOM+LUN
			"5", // sin nombre 1 (SÁBADO)
			"6", // sin nombre 2 (DOMINGO)
			"7", // LUNES
			"" // SEMANA
		);
	}

	/***
	 * Arma las fechas de entrega por columna, en el mismo orden fijo de las 9
	 * columnas del reporte: MARTES, MIÉRCOLES, JUEVES, VIERNES, SÁBADO+DOM
	 * (combinado), SÁBADO (individual, columna sin nombre), DOMINGO (individual,
	 * columna sin nombre), LUNES, SEMANA. Se parte de la fecha de entrega más
	 * baja de los ingredientes de la solicitud y se calcula el martes de esa
	 * semana (Tue→Mon); el resto de los días se suman de forma consecutiva a
	 * partir de ese martes. SEMANA siempre va vacío (no es una fecha).
	 *
	 * @param ingredientes
	 * @return
	 */
	@Override
	public List<String> obtenerFechasEntrega(List<SolicitudIngredienteDTO> ingredientes) {

		LocalDate fechaMasBaja = ingredientes.stream().map(SolicitudIngredienteDTO::getFecEntrega)
				.filter(Objects::nonNull).min(LocalDate::compareTo).orElse(null);

		if (fechaMasBaja == null) {
			return Arrays.asList("", "", "", "", "", "", "", "", "");
		}

		LocalDate martes = fechaUtilService.calcularMartesDeFecha(fechaMasBaja);

		LocalDate fecMiercoles = martes.plusDays(1);
		LocalDate fecJueves = martes.plusDays(2);
		LocalDate fecViernes = martes.plusDays(3);
		LocalDate fecSabado = martes.plusDays(4);
		LocalDate fecDomingo = martes.plusDays(5);
		LocalDate fecLunes = martes.plusDays(6);

		return List.of(
			fechaUtilService.convertirLocalDateACadena(martes, Constantes.FORMATO_DD_MM_YYYY), // MARTES
			fechaUtilService.convertirLocalDateACadena(fecMiercoles, Constantes.FORMATO_DD_MM_YYYY), // MIÉRCOLES
			fechaUtilService.convertirLocalDateACadena(fecJueves, Constantes.FORMATO_DD_MM_YYYY), // JUEVES
			fechaUtilService.convertirLocalDateACadena(fecViernes, Constantes.FORMATO_DD_MM_YYYY), // VIERNES
			fechaUtilService.convertirLocalDateACadena(fecSabado, Constantes.FORMATO_DD_MM_YYYY) + " y " + fechaUtilService.convertirLocalDateACadena(fecDomingo, Constantes.FORMATO_DD_MM_YYYY), // SÁBADO+DOM
			fechaUtilService.convertirLocalDateACadena(fecSabado, Constantes.FORMATO_DD_MM_YYYY), // sin nombre 1 (SÁBADO)
			fechaUtilService.convertirLocalDateACadena(fecDomingo, Constantes.FORMATO_DD_MM_YYYY), // sin nombre 2 (DOMINGO)
			fechaUtilService.convertirLocalDateACadena(fecLunes, Constantes.FORMATO_DD_MM_YYYY), // LUNES
			"" // SEMANA
		);
	}

	/***
	 * Agrupa las filas de la solicitud por ingrediente+presentación (puede haber
	 * varias filas para el mismo ingrediente si tiene entregas en distintas
	 * fechas) y calcula, para cada uno, la cantidad solicitada por columna de
	 * día, validando contra las fechas exactas de {@code fechasEntrega}
	 * (obtenidas con {@link #obtenerFechasEntrega(List)}).
	 *
	 * @param ingredientes
	 * @param fechasEntrega
	 * @return
	 */
	@Override
	public List<SolicitudIngredienteDTO> obtenerIngredientesPorDia(List<SolicitudIngredienteDTO> ingredientes, List<String> fechasEntrega) {

		if (CollectionUtils.isEmpty(ingredientes)) {
			return List.of();
		}

		Map<List<Long>, List<SolicitudIngredienteDTO>> mapIngredientesUnicos = ingredientes.stream()
				.collect(Collectors.groupingBy(
						fila -> List.of(fila.getIdIngrediente(), fila.getIdPresentacion()),
						LinkedHashMap::new,
						Collectors.toList()));

		List<SolicitudIngredienteDTO> ingredientesReporte= new ArrayList<>();

		for (List<SolicitudIngredienteDTO> ingrediente : mapIngredientesUnicos.values()) {
			SolicitudIngredienteDTO fila = ingrediente.get(0);

			ingredientesReporte.add(SolicitudIngredienteDTO.builder()
					.idSolicitudIngrediente(fila.getIdSolicitudIngrediente())
					.idIngrediente(fila.getIdIngrediente())
					.cveIngrediente(fila.getCveIngrediente())
					.desIngrediente(fila.getDesIngrediente())
					.idPresentacion(fila.getIdPresentacion())
					.desPresentacion(fila.getDesPresentacion())
					.letraPresentacion(fila.getLetraPresentacion())

					.numCantidad(fila.getNumCantidad())

					.fecEntrega(null)

					.idGrupoIngrediente(fila.getIdGrupoIngrediente())
					.desGrupoIngrediente(fila.getDesGrupoIngrediente())
					.letraGrupoIngrediente(fila.getLetraGrupoIngrediente())

					.numCantidadPorDia(calcularCantidadPorDia(ingrediente, fechasEntrega))
					.build());
		}

		return ingredientesReporte;
	}

	/***
	 * Suma, por fecha exacta de entrega, la cantidad solicitada en las filas de
	 * un mismo ingrediente+presentación y arma la lista en el orden fijo de las
	 * 9 columnas de cantidad del reporte: MARTES, MIÉRCOLES, JUEVES, VIERNES,
	 * SÁBADO+DOM, (sin nombre 1), (sin nombre 2), LUNES, SEMANA. Se valida
	 * contra las fechas de {@code fechasEntrega} (la misma lista devuelta por
	 * {@link #obtenerFechasEntrega(List)}) en lugar de solo el día de la
	 * semana, para no mezclar fechas de semanas distintas. SÁBADO+DOM suma
	 * lo entregado en sábado y domingo (igual que la fecha combinada
	 * que se muestra en esa columna). Las 2 columnas sin nombre (índices 5 y
	 * 6) reciben, respectivamente, lo entregado solo en sábado y solo en
	 * domingo. SEMANA (índice 8) es la suma de MARTES+MIÉRCOLES+JUEVES+
	 * VIERNES+SÁBADO+DOMINGO+LUNES (índices 0,1,2,3,5,6,7), sin contar el
	 * combinado especial del índice 4 para no duplicar sábado/domingo.
	 *
	 * @param filasIngrediente
	 * @param fechasEntrega
	 * @return
	 */
	private List<Integer> calcularCantidadPorDia(List<SolicitudIngredienteDTO> filasIngrediente, List<String> fechasEntrega) {
		List<Integer> cantidadPorDia = new ArrayList<>(Collections.nCopies(Constantes.NUM_COLUMNAS_CANTIDAD_POR_DIA, 0));

		LocalDate fecLunes = fechaUtilService.convertirCadenaALocalDate(fechasEntrega.get(Constantes.INDEX_LUNES), Constantes.FORMATO_DD_MM_YYYY);
		LocalDate fecDomingo = fecLunes != null ? fecLunes.minusDays(1) : null;
		LocalDate fecSabado = fecLunes != null ? fecLunes.minusDays(2) : null;

		Map<LocalDate, Integer> indicePorFecha = new HashMap<>();
		indicePorFecha.put(fechaUtilService.convertirCadenaALocalDate(fechasEntrega.get(Constantes.INDEX_MARTES), Constantes.FORMATO_DD_MM_YYYY), Constantes.INDEX_MARTES);
		indicePorFecha.put(fechaUtilService.convertirCadenaALocalDate(fechasEntrega.get(Constantes.INDEX_MIERCOLES), Constantes.FORMATO_DD_MM_YYYY), Constantes.INDEX_MIERCOLES);
		indicePorFecha.put(fechaUtilService.convertirCadenaALocalDate(fechasEntrega.get(Constantes.INDEX_JUEVES), Constantes.FORMATO_DD_MM_YYYY), Constantes.INDEX_JUEVES);
		indicePorFecha.put(fechaUtilService.convertirCadenaALocalDate(fechasEntrega.get(Constantes.INDEX_VIERNES), Constantes.FORMATO_DD_MM_YYYY), Constantes.INDEX_VIERNES);
		indicePorFecha.put(fecSabado, Constantes.INDEX_SABADO); // sin nombre 1 (SÁBADO individual)
		indicePorFecha.put(fecDomingo, Constantes.INDEX_DOMINGO); // sin nombre 2 (DOMINGO individual)
		indicePorFecha.put(fecLunes, Constantes.INDEX_LUNES);
		indicePorFecha.remove(null);

		for (SolicitudIngredienteDTO fila : filasIngrediente) {
			if (fila.getFecEntrega() == null) {
				continue;
			}
			int cantidad = fila.getNumCantidad() != null ? fila.getNumCantidad().intValue() : 0;

			Integer indice = indicePorFecha.get(fila.getFecEntrega());
			if (indice != null) {
				cantidadPorDia.set(indice, cantidadPorDia.get(indice) + cantidad);
			}

			if (fila.getFecEntrega().equals(fecSabado) || fila.getFecEntrega().equals(fecDomingo)) {
				cantidadPorDia.set(Constantes.INDEX_SABADO_DOMINGO, cantidadPorDia.get(Constantes.INDEX_SABADO_DOMINGO) + cantidad);
			}
		}

		int semana = cantidadPorDia.get(Constantes.INDEX_MARTES) + cantidadPorDia.get(Constantes.INDEX_MIERCOLES) + cantidadPorDia.get(Constantes.INDEX_JUEVES) + cantidadPorDia.get(Constantes.INDEX_VIERNES)
				+ cantidadPorDia.get(Constantes.INDEX_SABADO) + cantidadPorDia.get(Constantes.INDEX_DOMINGO) + cantidadPorDia.get(Constantes.INDEX_LUNES);
		cantidadPorDia.set(Constantes.INDEX_SEMANA, semana); // suma de todos los días sin contar el combinado especial (INDEX_SABADO_DOMINGO)

		return cantidadPorDia;
	}

	/***
	 * @param base
	 * @return
	 */
	private List<Integer> cantidadPorDiaDummy(int base) {
		List<Integer> cantidadPorDia = new ArrayList<>();
		for (int i = 0; i < 9; i++) {
			cantidadPorDia.add(base + i);
		}
		return cantidadPorDia;
	}

	@Override
	public List<IngredienteRacionDTO> obtenerDatosPruebaIngredientesRacion() {
		// folios reales, uno por platillo
		String folioManzanaCocida = "0101010121510029";
		String folioFrutaFrescaNaranja = "CA00010101012151017";
		String folioFrutaFrescaPina = "BEB001010101012151002";
		String folioFrutaFrescaManzana = "BEB001010101012151003";
		String folioNaranjaEnMedallon = "BEB001010101012151004";
		String folioPapayaEnAbanico = "BEB001010101012151005";
		String folioNaranjaEnFlor = "BEB001010101012151006";
		String folioAguaDeLimon = "BEB001010101012151007";
		String folioAtoleSinLechePiloncillo = "BA00010101012151009";
		String folioPanTostado = "0101010121510031";
		return List.of(
			// MANZANA COCIDA (Sin colesisto = 28)
			IngredienteRacionDTO.builder().idPlatillo(1L).desFolio(folioManzanaCocida).nomPlatillo("MANZANA COCIDA")
				.idIngrediente(1L).cveIngrediente("1").desIngrediente("AZUCAR REFINADA (R)").letraPresentacion("K").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 0, 0, 0, 0, 0, 0, 28, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(3, 3, 3, 3, 3, 3, 3, 0.14, 3, 3))
				.build(),
			IngredienteRacionDTO.builder().idPlatillo(1L).desFolio(folioManzanaCocida).nomPlatillo("MANZANA COCIDA")
				.idIngrediente(2L).cveIngrediente("2").desIngrediente("MANZANA STARKING (R)").letraPresentacion("P").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 0, 0, 0, 0, 0, 0, 28, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(2, 2, 2, 2, 2, 2, 2, 5.6, 2, 2))
				.build(),
			// FRUTA FRESCA NARANJA (A = 90)
			IngredienteRacionDTO.builder().idPlatillo(2L).desFolio(folioFrutaFrescaNaranja).nomPlatillo("FRUTA FRESCA NARANJA")
				.idIngrediente(3L).cveIngrediente("1").desIngrediente("NARANJA PARA JUGO").letraPresentacion("P").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(90, 0, 0, 0, 0, 0, 0, 0, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(18, 0, 0, 0, 0, 0, 0, 0, 0, 0))
				.build(),
			// FRUTA FRESCA PIÑA (B = 25)
			IngredienteRacionDTO.builder().idPlatillo(3L).desFolio(folioFrutaFrescaPina).nomPlatillo("FRUTA FRESCA PIÑA")
				.idIngrediente(4L).cveIngrediente("1").desIngrediente("PIÑA").letraPresentacion("P").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 25, 0, 0, 0, 0, 0, 0, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(0, 6.25, 0, 0, 0, 0, 0, 0, 0, 0))
				.build(),
			// FRUTA FRESCA MANZANA (Especial = 21)
			IngredienteRacionDTO.builder().idPlatillo(4L).desFolio(folioFrutaFrescaManzana).nomPlatillo("FRUTA FRESCA MANZANA")
				.idIngrediente(5L).cveIngrediente("1").desIngrediente("MANZANA STARKING (R)").letraPresentacion("P").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 0, 0, 21, 0, 0, 0, 0, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(0, 0, 0, 4.2, 0, 0, 0, 0, 0, 0))
				.build(),
			// NARANJA EN MEDALLON (HC = 16)
			IngredienteRacionDTO.builder().idPlatillo(5L).desFolio(folioNaranjaEnMedallon).nomPlatillo("NARANJA EN MEDALLON")
				.idIngrediente(6L).cveIngrediente("1").desIngrediente("NARANJA PARA JUGO").letraPresentacion("P").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 0, 0, 0, 16, 0, 0, 0, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(0, 0, 0, 0, 3.2, 0, 0, 0, 0, 0))
				.build(),
			// PAPAYA EN ABANICO (Blanda = 32, LIP = 3)
			IngredienteRacionDTO.builder().idPlatillo(6L).desFolio(folioPapayaEnAbanico).nomPlatillo("PAPAYA EN ABANICO")
				.idIngrediente(7L).cveIngrediente("1").desIngrediente("PAPAYA ROJA").letraPresentacion("P").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 0, 32, 0, 0, 0, 3, 0, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(0, 0, 8, 0, 0, 0, 0.75, 0, 0, 0))
				.build(),
			// NARANJA EN FLOR (A = 2)
			IngredienteRacionDTO.builder().idPlatillo(7L).desFolio(folioNaranjaEnFlor).nomPlatillo("NARANJA EN FLOR")
				.idIngrediente(8L).cveIngrediente("1").desIngrediente("NARANJA PARA JUGO").letraPresentacion("P").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(2, 0, 0, 0, 0, 0, 0, 0, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(0.4, 0, 0, 0, 0, 0, 0, 0, 0, 0))
				.build(),
			// AGUA DE LIMON (A = 90)
			IngredienteRacionDTO.builder().idPlatillo(8L).desFolio(folioAguaDeLimon).nomPlatillo("AGUA DE LIMON")
				.idIngrediente(9L).cveIngrediente("1").desIngrediente("AGUA").letraPresentacion("L").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(90, 0, 0, 0, 0, 0, 0, 0, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(18, 0, 0, 0, 0, 0, 0, 0, 0, 0))
				.build(),
			IngredienteRacionDTO.builder().idPlatillo(8L).desFolio(folioAguaDeLimon).nomPlatillo("AGUA DE LIMON")
				.idIngrediente(10L).cveIngrediente("2").desIngrediente("JARABE CON. NO CONG. LIMON").letraPresentacion("L").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(90, 0, 0, 0, 0, 0, 0, 0, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(1.8, 0, 0, 0, 0, 0, 0, 0, 0, 0))
				.build(),
			// ATOLE SIN LECHE CON PILONCILLO (Sin colesisto = 28)
			IngredienteRacionDTO.builder().idPlatillo(9L).desFolio(folioAtoleSinLechePiloncillo).nomPlatillo("ATOLE SIN LECHE CON PILONCILLO")
				.idIngrediente(11L).cveIngrediente("1").desIngrediente("AGUA").letraPresentacion("L").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 0, 0, 0, 0, 0, 0, 28, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(0, 0, 0, 0, 0, 0, 0, 5.6, 0, 0))
				.build(),
			IngredienteRacionDTO.builder().idPlatillo(9L).desFolio(folioAtoleSinLechePiloncillo).nomPlatillo("ATOLE SIN LECHE CON PILONCILLO")
				.idIngrediente(12L).cveIngrediente("2").desIngrediente("HARINA DE MAIZ NIXTAMALIZADA").letraPresentacion("K").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 0, 0, 0, 0, 0, 0, 28, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(0, 0, 0, 0, 0, 0, 0, 0.224, 0, 0))
				.build(),
			IngredienteRacionDTO.builder().idPlatillo(9L).desFolio(folioAtoleSinLechePiloncillo).nomPlatillo("ATOLE SIN LECHE CON PILONCILLO")
				.idIngrediente(13L).cveIngrediente("3").desIngrediente("PILONCILLO").letraPresentacion("K").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 0, 0, 0, 0, 0, 0, 28, 0, 0))
				.cantidadIngredientePorDieta(porDietaDummy(0, 0, 0, 0, 0, 0, 0, 0.28, 0, 0))
				.build(),
			// PAN TOSTADO (Sin colesisto = 28, C = 30)
			IngredienteRacionDTO.builder().idPlatillo(10L).desFolio(folioPanTostado).nomPlatillo("PAN TOSTADO")
				.idIngrediente(14L).cveIngrediente("1").desIngrediente("MARGARINA S/SAL INDIV. 10G").letraPresentacion("P").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 0, 0, 0, 0, 0, 0, 28, 30, 0))
				.cantidadIngredientePorDieta(porDietaDummy(0, 0, 0, 0, 0, 0, 0, 0, 0.3, 0))
				.build(),
			IngredienteRacionDTO.builder().idPlatillo(10L).desFolio(folioPanTostado).nomPlatillo("PAN TOSTADO")
				.idIngrediente(15L).cveIngrediente("2").desIngrediente("PAN TOSTADO DE CAJA (R)").letraPresentacion("P").columnaP("L")
				.racionesPorDieta(racionesDietaDummy(0, 0, 0, 0, 0, 0, 0, 28, 30, 0))
				.cantidadIngredientePorDieta(porDietaDummy(0, 0, 0, 0, 0, 0, 0, 1.12, 1.2, 0))
				.build()
		);
	}

	/**
	 * Orden fijo de las 11 columnas del reporte: A, B, Blanda, Especial, HC, NA, LIP, Sin colesisto, C, E, Total.
	 * Las raciones por dieta son siempre enteras (número de raciones), por eso no usa BigDecimal ni tipos flotantes.
	 */
	private List<Integer> racionesDietaDummy(int a, int b, int blanda, int especial,
			int hc, int na, int lip, int sinColesisto, int c, int e) {
		int total = a + b + blanda + especial + hc + na + lip + sinColesisto + c + e;
		return List.of(a, b, blanda, especial, hc, na, lip, sinColesisto, c, e, total);
	}

	/**
	 * Orden fijo de las 11 columnas del reporte: A, B, Blanda, Especial, HC, NA, LIP, Sin colesisto, C, E, Total.
	 */
	private List<BigDecimal> porDietaDummy(double a, double b, double blanda, double especial,
			double hc, double na, double lip, double sinColesisto, double c, double e) {
		BigDecimal total = BigDecimal.valueOf(a).add(BigDecimal.valueOf(b))
				.add(BigDecimal.valueOf(blanda)).add(BigDecimal.valueOf(especial)).add(BigDecimal.valueOf(hc))
				.add(BigDecimal.valueOf(na)).add(BigDecimal.valueOf(lip)).add(BigDecimal.valueOf(sinColesisto))
				.add(BigDecimal.valueOf(c)).add(BigDecimal.valueOf(e));
		return Stream.of(a, b, blanda, especial, hc, na, lip, sinColesisto, c, e, total.doubleValue())
				.map(valor -> BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP))
				.collect(Collectors.toList());
	}

}
