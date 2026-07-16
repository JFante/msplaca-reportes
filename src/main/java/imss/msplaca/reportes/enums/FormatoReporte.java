package imss.msplaca.reportes.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FormatoReporte {

    PDF(1, "application/pdf", "pdf"),
    XLSX(2, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "xlsx");

    private final int id;
    private final String contentType;
    private final String extension;
}
