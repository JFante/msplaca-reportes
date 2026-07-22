package imss.msplaca.reportes.services;

import java.util.List;

import imss.msplaca.reportes.models.dto.IngredienteDTO;
import imss.msplaca.reportes.models.dto.IngredienteRacionDTO;
import imss.msplaca.reportes.models.dto.OrdenCompraDTO;
import imss.msplaca.reportes.models.dto.SolicitudIngredienteDTO;

public interface ReporteUtilService {

	List<SolicitudIngredienteDTO> obtenerDatosPruebaSolicitudExtraordinaria();

	OrdenCompraDTO obtenerDatosPruebaOrdenCompra();

	List<IngredienteDTO> obtenerDatosPruebaIngredientesOrdenCompra();

	List<IngredienteRacionDTO> obtenerDatosPruebaIngredientesRacion();

	List<String> obtenerDatosPruebaFechasSurtido();

	List<String> obtenerDatosPruebaFechasMinuta();

	List<String> obtenerDatosPruebaMinutas();

	List<String> obtenerFechasEntrega(List<SolicitudIngredienteDTO> ingredientes);

	List<SolicitudIngredienteDTO> obtenerIngredientesPorDia(List<SolicitudIngredienteDTO> ingredientes, List<String> fechasEntrega);

}
