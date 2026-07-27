package imss.msplaca.reportes.repository.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import imss.msplaca.reportes.models.dto.ReporteDto;

@Mapper
public interface ReporteMapper {

    @Insert("""
            INSERT INTO reporte.reporte (
                id_umf, id_servicio, id_tipo_reporte, id_periodo, folio, cve_grupo,
                num_consecutivo, num_anio, fecha_minuta, fecha_inicio, fecha_fin,
                stp_generacion, ind_activo, cve_usuario_alta, stp_alta
            )
            VALUES (
                #{r.idUmf}, #{r.idServicio}, #{r.idTipoReporte}, #{r.idPeriodo}, #{r.desFolio}, #{r.cveGrupo},
                #{r.numConsecutivo}, #{r.numAnio}, #{r.fecMinuta},
                TO_DATE(#{r.fechaInicio}, 'DD/MM/YYYY'), TO_DATE(#{r.fechaFin}, 'DD/MM/YYYY'),
                NOW(), #{r.indActivo}, #{r.idUsuarioAlta}, NOW()
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "r.idReporte", keyColumn = "id_reporte")
    int insert(@Param("r") ReporteDto reporte);

    @Select("""
            SELECT COALESCE(MAX(num_consecutivo), 0) + 1
            FROM reporte.reporte
            WHERE id_tipo_reporte = #{idTipoReporte}
            AND SUBSTRING(folio, 16, 2) = #{anioActual}
            """)
    Long obtenerSiguienteConsecutivo(@Param("idTipoReporte") Long idTipoReporte, @Param("anioActual") String anioActual);

    @Select("""
            SELECT id_reporte AS idReporte, id_umf AS idUmf, id_servicio AS idServicio,
                   id_tipo_reporte AS idTipoReporte, id_periodo AS idPeriodo, folio AS desFolio,
                   num_consecutivo AS numConsecutivo, num_anio AS numAnio
            FROM reporte.reporte
            WHERE id_tipo_reporte = #{r.idTipoReporte}
            AND id_umf = #{r.idUmf}
            AND id_servicio = #{r.idServicio}
            AND num_anio = #{r.numAnio}::varchar
            AND fecha_inicio = TO_DATE(#{r.fechaInicio}, 'DD/MM/YYYY')
            AND fecha_fin = TO_DATE(#{r.fechaFin}, 'DD/MM/YYYY')
            AND ind_activo = TRUE
            ORDER BY id_reporte DESC
            LIMIT 1
            """)
    ReporteDto buscarReporteExistente(@Param("r") ReporteDto reporte);

    @Select("""
            SELECT COALESCE(MAX(num_consecutivo), 0) + 1
            FROM reporte.reporte
            WHERE id_tipo_reporte = #{idTipoReporte}
            AND cve_grupo = #{cveGrupo}
            AND num_anio = #{anioActual}::varchar
            """)
    Long obtenerSiguienteConsecutivoOrdenCompra(@Param("idTipoReporte") Long idTipoReporte,
            @Param("cveGrupo") String cveGrupo, @Param("anioActual") Integer anioActual);

    @Select("""
            SELECT id_reporte AS idReporte, id_umf AS idUmf, id_servicio AS idServicio,
                   id_tipo_reporte AS idTipoReporte, id_periodo AS idPeriodo, folio AS desFolio,
                   cve_grupo AS cveGrupo, num_consecutivo AS numConsecutivo, num_anio AS numAnio
            FROM reporte.reporte
            WHERE id_tipo_reporte = #{r.idTipoReporte}
            AND id_umf = #{r.idUmf}
            AND cve_grupo = #{r.cveGrupo}
            AND num_anio = #{r.numAnio}::varchar
            AND fecha_inicio = TO_DATE(#{r.fechaInicio}, 'DD/MM/YYYY')
            AND fecha_fin = TO_DATE(#{r.fechaFin}, 'DD/MM/YYYY')
            AND ind_activo = TRUE
            ORDER BY id_reporte DESC
            LIMIT 1
            """)
    ReporteDto buscarReporteExistenteOrdenCompra(@Param("r") ReporteDto reporte);

}
