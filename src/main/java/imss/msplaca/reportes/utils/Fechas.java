package imss.msplaca.reportes.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.commons.lang3.StringUtils;

public class Fechas {
	
    public static String getCurrentFormattedDate() {
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yy");
        return currentDate.format(formatter);
    }
    
	public static String convertLocalDateTimeToString(LocalDateTime fecha, String formato) {
		DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern(formato);
		String salida = "";
		if (StringUtils.isEmpty(formato)) {
			salida = "";
		} else {
			salida = fecha.format(customFormatter);
		}
		return salida;
	}
}
