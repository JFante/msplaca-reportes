package imss.msplaca.reportes.utils;

public class Constantes {
	
	/** Formato fecha: yyyy-MM-dd */
	public static final String FORMATO_YYYY_MM_DD = "yyyy-MM-dd";

	/** Formato fecha: yyyyMMdd */
	public static final String FORMATO_YYYYMMDD = "yyyyMMdd";

	/** Formato fecha: ddMMyyyy */
	public static final String FORMATO_DDMMYYYY = "ddMMyyyy";
	
	
	public static final String FORMATO_DDMMYY = "dd/MM/yy";

	/** Formato fecha: dd/MM/yyyy */
	public static final String FORMATO_DD_MM_YYYY = "dd/MM/yyyy";

	/** Formato fecha y hora: yyyy-MM-dd HH:mm:ss */
	public static final String FORMATO_YYYY_MM_DD_HHMMSS = "yyyy-MM-dd HH:mm:ss";

	/** Formato fecha y hora con milisegundos: dd/MM/yyyy HH:mm:ss.SSS */
	public static final String FORMATO_YYYY_MM_DD_HHMMSS_SSS = "dd/MM/yyyy HH:mm:ss.SSS";
	
	public static final String FORMATO_YYYY= "yyyy";

	public static final String COORDINACION_ALTA_ESPECIALIDAD = "COORDINACIÓN DE UNIDADES MÉDICAS DE ALTA ESPECIALIDAD";

	public static final String COORDINACION_PRIMER_NIVEL = "COORDINACIÓN DE UNIDADES MÉDICAS DE PRIMER NIVEL";

	public static final String COORDINACION_SEGUNDO_NIVEL = "COORDINACIÓN DE UNIDADES MÉDICAS DE SEGUNDO NIVEL";

	// Posiciones fijas de las columnas de día usadas en fechasEntrega y cantidadPorDia
	public static final int INDEX_MARTES = 0;
	public static final int INDEX_MIERCOLES = 1;
	public static final int INDEX_JUEVES = 2;
	public static final int INDEX_VIERNES = 3;
	public static final int INDEX_SABADO_DOMINGO = 4;
	public static final int INDEX_SABADO = 5;
	public static final int INDEX_DOMINGO = 6;
	public static final int INDEX_LUNES = 7;
	public static final int INDEX_SEMANA = 8;
	public static final int NUM_COLUMNAS_CANTIDAD_POR_DIA = 9;
	

	// Valores de la columna "concepto" regresados por obtenerResumenMinutaSemana
	public static final String CONCEPTO_DIA_SEMANA = "DÍA DE LA SEMANA";
	public static final String CONCEPTO_DIA_SURTIDO = "DÍA DE SURTIDO";
	public static final String CONCEPTO_FECHA_MINUTA = "FECHA DE LA MINUTA";
	public static final String CONCEPTO_MINUTA = "MINUTA";

}
