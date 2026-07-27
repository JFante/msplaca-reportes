package imss.msplaca.reportes.repository.mapper;

import java.util.LinkedHashMap;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import imss.msplaca.reportes.models.dto.GrupoIngredienteDTO;
import imss.msplaca.reportes.models.request.OrdenReporteRequest;

@Mapper
public interface ReporteRequisionInternaMapper {

    @Select("""
            SELECT
                d.id_periodo_dia AS idPeriodo
            FROM planeacion.minuta_variedad me
            
            INNER JOIN planeacion.periodo_dia d ON me.id_periodo_dia = d.id_periodo_dia
            INNER JOIN catalogo.periodo_planeacion pl ON pl.id_periodo_planeacion = d.id_periodo_planeacion
            INNER JOIN catalogo.anio_planeacion pap ON pap.id_anio_planeacion = d.id_anio_planeacion
            LEFT JOIN planeacion.minuta_variedad_platillo pa ON pa.id_minuta_variedad = me.id_minuta_variedad
            INNER JOIN catalogo.servicio s ON s.id_servicio = me.id_servicio
            INNER JOIN catalogo.variedad pv ON pv.id_variedad = me.id_variedad
            INNER JOIN receta.platillo pp ON pa.id_platillo = pp.id_platillo
            WHERE
                d.fecha BETWEEN TO_DATE(#{r.fecha}, 'DD/MM/YYYY') AND TO_DATE(#{r.fecha}, 'DD/MM/YYYY') + INTERVAL '6 days'
                AND me.id_umf = #{r.idUnidad}
                AND me.id_servicio = #{r.idServicio}
                AND pa.ind_activo = true
            GROUP BY
                d.id_periodo_dia,
                d.dia_semana,
                d.fecha,
                d.num_minuta
            ORDER BY
                d.num_minuta ASC
            """)
    List<Long> obtenerPeriodosPorFiltro(@Param("r") OrdenReporteRequest request);

    @Select("""
            SELECT
                d.id_periodo_dia AS idPeriodo
            FROM planeacion.minuta_variedad me
            INNER JOIN planeacion.periodo_dia d ON me.id_periodo_dia = d.id_periodo_dia
            INNER JOIN catalogo.periodo_planeacion pl ON pl.id_periodo_planeacion = d.id_periodo_planeacion
            INNER JOIN catalogo.anio_planeacion pap ON pap.id_anio_planeacion = d.id_anio_planeacion
            LEFT JOIN planeacion.minuta_variedad_platillo pa ON pa.id_minuta_variedad = me.id_minuta_variedad
            INNER JOIN catalogo.servicio s ON s.id_servicio = me.id_servicio
            INNER JOIN catalogo.variedad pv ON pv.id_variedad = me.id_variedad
            INNER JOIN receta.platillo pp ON pa.id_platillo = pp.id_platillo
            WHERE
                d.fecha BETWEEN TO_DATE(#{r.fechaInicio}, 'DD/MM/YYYY') AND TO_DATE(#{r.fechaFin}, 'DD/MM/YYYY')
                AND me.id_umf = #{r.idUnidad}
                AND me.id_servicio = #{r.idServicio}
                AND pa.ind_activo = true
            GROUP BY
                d.id_periodo_dia,
                d.dia_semana,
                d.fecha,
                d.num_minuta
            --ORDER BY d.num_minuta ASC
            ORDER BY d.fecha ASC
            """)
    List<Long> obtenerPeriodosPorRangoFechas(@Param("r") OrdenReporteRequest request);

    @Select("""
            WITH datos AS (
                SELECT
                    ROW_NUMBER() OVER (ORDER BY d.num_minuta) AS rn,
                    d.dia_semana AS dia_semana,
                    (d.fecha - INTERVAL '1 day')::date AS fecha_surtido,
                    d.fecha::date AS fecha_minuta,
                    d.num_minuta AS num_minuta
                FROM planeacion.minuta_variedad me
                INNER JOIN planeacion.periodo_dia d ON me.id_periodo_dia = d.id_periodo_dia
                LEFT JOIN planeacion.minuta_variedad_platillo pa ON pa.id_minuta_variedad = me.id_minuta_variedad
                WHERE
                    d.fecha BETWEEN TO_DATE(#{r.fechaInicio}, 'DD/MM/YYYY') AND TO_DATE(#{r.fechaFin}, 'DD/MM/YYYY')
                    AND me.id_umf = #{r.idUnidad}
                    AND me.id_servicio = #{r.idServicio}
                    AND pa.ind_activo = TRUE
                GROUP BY
                    d.dia_semana,
                    d.fecha,
                    d.num_minuta
            )
            SELECT
                'DÍA DE LA SEMANA' AS concepto,
                MAX(dia_semana) FILTER (WHERE dia_semana = 'MARTES') AS c1,
                MAX(dia_semana) FILTER (WHERE dia_semana = 'MIERCOLES') AS c2,
                MAX(dia_semana) FILTER (WHERE dia_semana = 'JUEVES') AS c3,
                MAX(dia_semana) FILTER (WHERE dia_semana = 'VIERNES') AS c4,
                CASE
                    WHEN MAX(dia_semana) FILTER (WHERE dia_semana = 'SABADO') IS NOT NULL
                     AND MAX(dia_semana) FILTER (WHERE dia_semana = 'DOMINGO') IS NOT NULL
                    THEN CONCAT(
                        MAX(dia_semana) FILTER (WHERE dia_semana = 'SABADO'), ' ',
                        MAX(dia_semana) FILTER (WHERE dia_semana = 'DOMINGO'), '+LUNES')
                    ELSE ''
                END AS s_d,
                MAX('') FILTER (WHERE dia_semana = 'SABADO') AS c5,
                MAX('') FILTER (WHERE dia_semana = 'DOMINGO') AS c6,
                MAX(dia_semana) FILTER (WHERE dia_semana = 'LUNES') AS c7
            FROM datos

            UNION ALL

            SELECT
                'DÍA DE SURTIDO',
                TO_CHAR(MAX(fecha_surtido) FILTER (WHERE dia_semana = 'MARTES'), 'DD/MM/YYYY'),
                TO_CHAR(MAX(fecha_surtido) FILTER (WHERE dia_semana = 'MIERCOLES'), 'DD/MM/YYYY'),
                TO_CHAR(MAX(fecha_surtido) FILTER (WHERE dia_semana = 'JUEVES'), 'DD/MM/YYYY'),
                TO_CHAR(MAX(fecha_surtido) FILTER (WHERE dia_semana = 'VIERNES'), 'DD/MM/YYYY'),
                CASE
                    WHEN MAX(fecha_surtido) FILTER (WHERE dia_semana = 'SABADO') IS NOT NULL
                     AND MAX(fecha_surtido) FILTER (WHERE dia_semana = 'DOMINGO') IS NOT NULL
                    THEN CONCAT(
                        TO_CHAR(MAX(fecha_surtido) FILTER (WHERE dia_semana = 'SABADO'), 'DD/MM/YYYY'), ' y ',
                        TO_CHAR(MAX(fecha_surtido) FILTER (WHERE dia_semana = 'DOMINGO'), 'DD/MM/YYYY'))
                    ELSE ''
                END,
                TO_CHAR(MAX(fecha_surtido) FILTER (WHERE dia_semana = 'SABADO'), 'DD/MM/YYYY'),
                TO_CHAR(MAX(fecha_surtido) FILTER (WHERE dia_semana = 'DOMINGO'), 'DD/MM/YYYY'),
                TO_CHAR(MAX(fecha_surtido) FILTER (WHERE dia_semana = 'LUNES'), 'DD/MM/YYYY')
            FROM datos

            UNION ALL

            SELECT
                'FECHA DE LA MINUTA',
                TO_CHAR(MAX(fecha_minuta) FILTER (WHERE dia_semana = 'MARTES'), 'DD/MM/YYYY'),
                TO_CHAR(MAX(fecha_minuta) FILTER (WHERE dia_semana = 'MIERCOLES'), 'DD/MM/YYYY'),
                TO_CHAR(MAX(fecha_minuta) FILTER (WHERE dia_semana = 'JUEVES'), 'DD/MM/YYYY'),
                TO_CHAR(MAX(fecha_minuta) FILTER (WHERE dia_semana = 'VIERNES'), 'DD/MM/YYYY'),
                CASE
                    WHEN MAX(fecha_minuta) FILTER (WHERE dia_semana = 'SABADO') IS NOT NULL
                     AND MAX(fecha_minuta) FILTER (WHERE dia_semana = 'DOMINGO') IS NOT NULL
                    THEN CONCAT(
                        TO_CHAR(MAX(fecha_minuta) FILTER (WHERE dia_semana = 'SABADO'), 'DD/MM/YYYY'), ' y ',
                        TO_CHAR(MAX(fecha_minuta) FILTER (WHERE dia_semana = 'DOMINGO'), 'DD/MM/YYYY'))
                    ELSE ''
                END,
                TO_CHAR(MAX(fecha_minuta) FILTER (WHERE dia_semana = 'SABADO'), 'DD/MM/YYYY'),
                TO_CHAR(MAX(fecha_minuta) FILTER (WHERE dia_semana = 'DOMINGO'), 'DD/MM/YYYY'),
                TO_CHAR(MAX(fecha_minuta) FILTER (WHERE dia_semana = 'LUNES'), 'DD/MM/YYYY')
            FROM datos

            UNION ALL

            SELECT
                'MINUTA',
                MAX(num_minuta::text) FILTER (WHERE dia_semana = 'MARTES'),
                MAX(num_minuta::text) FILTER (WHERE dia_semana = 'MIERCOLES'),
                MAX(num_minuta::text) FILTER (WHERE dia_semana = 'JUEVES'),
                MAX(num_minuta::text) FILTER (WHERE dia_semana = 'VIERNES'),
                CASE
                    WHEN MAX(num_minuta::text) FILTER (WHERE dia_semana = 'SABADO') IS NOT NULL
                     AND MAX(num_minuta::text) FILTER (WHERE dia_semana = 'DOMINGO') IS NOT NULL
                    THEN CONCAT(
                        MAX(num_minuta::text) FILTER (WHERE dia_semana = 'SABADO'), ', ',
                        MAX(num_minuta::text) FILTER (WHERE dia_semana = 'DOMINGO'))
                    ELSE ''
                END,
                MAX(num_minuta::text) FILTER (WHERE dia_semana = 'SABADO'),
                MAX(num_minuta::text) FILTER (WHERE dia_semana = 'DOMINGO'),
                MAX(num_minuta::text) FILTER (WHERE dia_semana = 'LUNES')
            FROM datos
            """)
    List<LinkedHashMap<String, Object>> obtenerResumenMinutaSemana(@Param("r") OrdenReporteRequest request);

    @Select("""
            SELECT
                DISTINCT
                pgi.id_grupo_ingrediente AS idGrupoIngrediente,
                pgi.descripcion_grupo AS desGrupoIngrediente,
                UPPER(LEFT(ppi2.descripcion_unidad, 1)) AS letraUnidadGrupoIngrediente,
                UPPER(LEFT(pei.descripcion_presentacion, 1)) AS letraPresentacionGrupoIngrediente
            FROM planeacion.minuta_variedad me
            INNER JOIN planeacion.periodo_dia d ON me.id_periodo_dia = d.id_periodo_dia
            INNER JOIN catalogo.periodo_planeacion pl ON pl.id_periodo_planeacion = d.id_periodo_planeacion
            INNER JOIN catalogo.anio_planeacion pap ON pap.id_anio_planeacion = d.id_anio_planeacion
            INNER JOIN planeacion.minuta_variedad_platillo pa ON pa.id_minuta_variedad = me.id_minuta_variedad
            INNER JOIN catalogo.servicio s ON s.id_servicio = me.id_servicio
            INNER JOIN catalogo.variedad pv ON pv.id_variedad = me.id_variedad
            INNER JOIN receta.platillo pp ON pa.id_platillo = pp.id_platillo
            INNER JOIN receta.platillo_ingrediente ppi ON ppi.id_platillo = pp.id_platillo
            INNER JOIN receta.umf_ingrediente pui ON pui.id_umf_ingrediente = ppi.id_umf_ingrediente
            INNER JOIN catalogo.ingrediente t ON t.id_ingrediente = pui.id_ingrediente
            INNER JOIN receta.ingrediente_presentacion ppi2 ON ppi2.id_ingrediente = t.id_ingrediente
            INNER JOIN catalogo.grupo_ingrediente pgi ON ppi2.id_grupo_ingrediente = pgi.id_grupo_ingrediente
            INNER JOIN catalogo.presentacion_ingrediente pei ON ppi2.id_presentacion = pei.id_presentacion
            WHERE
                d.fecha BETWEEN TO_DATE(#{r.fechaInicio}, 'DD/MM/YYYY') AND TO_DATE(#{r.fechaFin}, 'DD/MM/YYYY')
                AND me.id_umf = #{r.idUnidad}
                AND (CAST(#{r.idServicio} AS BIGINT) IS NULL OR me.id_servicio = #{r.idServicio})
                AND pa.ind_activo = true
            GROUP BY
                pgi.id_grupo_ingrediente,
                UPPER(LEFT(ppi2.descripcion_unidad, 1)),
                UPPER(LEFT(pei.descripcion_presentacion, 1))
            ORDER BY
                UPPER(LEFT(ppi2.descripcion_unidad, 1)) ASC
            """)
    List<GrupoIngredienteDTO> obtenerGruposIngrediente(@Param("r") OrdenReporteRequest request);

    @Select("""
            WITH platillos AS (
                SELECT
                    t.id_ingrediente AS id_ingrediente,
                    t.descripcion_ingrediente AS ingrediente,
                    t.ind_sin_redondeo,
                    UPPER(ppi2.descripcion_unidad) AS "unidadIngrediente",
                    UPPER(ppi3.descripcion_presentacion) AS presentacion,
                    d.dia_semana AS dia,
                    pui.num_porcion AS num_porcion,
                    COALESCE((
                        SELECT SUM(pa2.num_racion_platillo)
                        FROM planeacion.minuta_variedad me1
                        LEFT JOIN planeacion.minuta_variedad_platillo pa2 ON pa2.id_minuta_variedad = me1.id_minuta_variedad
                        INNER JOIN receta.platillo_ingrediente ppi_sub ON ppi_sub.id_platillo = pa2.id_platillo
                        INNER JOIN receta.umf_ingrediente pui1 ON pui1.id_umf_ingrediente = ppi_sub.id_umf_ingrediente
                        WHERE me1.id_periodo_dia = me.id_periodo_dia
                          AND me1.id_umf = me.id_umf
                          AND me1.id_servicio = me.id_servicio
                          AND pa2.ind_activo = TRUE
                          AND pui1.id_ingrediente = t.id_ingrediente
                    ), 0) AS suma_racion_platillo
                FROM planeacion.minuta_variedad me
                INNER JOIN planeacion.periodo_dia d ON me.id_periodo_dia = d.id_periodo_dia
                LEFT JOIN planeacion.minuta_variedad_platillo pa ON pa.id_minuta_variedad = me.id_minuta_variedad
                INNER JOIN receta.platillo pp ON pa.id_platillo = pp.id_platillo
                INNER JOIN receta.platillo_ingrediente ppi ON ppi.id_platillo = pp.id_platillo
                INNER JOIN receta.umf_ingrediente pui ON pui.id_umf_ingrediente = ppi.id_umf_ingrediente
                INNER JOIN catalogo.ingrediente t ON t.id_ingrediente = pui.id_ingrediente
                INNER JOIN receta.ingrediente_presentacion ppi2 ON ppi2.id_ingrediente = t.id_ingrediente
                INNER JOIN catalogo.presentacion_ingrediente ppi3 ON ppi2.id_presentacion = ppi3.id_presentacion
                WHERE ppi2.id_grupo_ingrediente = #{idGrupoIngrediente}
                  AND d.fecha BETWEEN TO_DATE(#{r.fechaInicio}, 'DD/MM/YYYY') AND TO_DATE(#{r.fechaFin}, 'DD/MM/YYYY')
                  AND me.id_umf = #{r.idUnidad}
                  AND (CAST(#{r.idServicio} AS BIGINT) IS NULL OR me.id_servicio = #{r.idServicio})
                  AND pa.ind_activo = TRUE
                GROUP BY
                    t.id_ingrediente,
                    t.descripcion_ingrediente,
                    t.ind_sin_redondeo,
                    ppi2.descripcion_unidad,
                    ppi3.descripcion_presentacion,
                    d.id_periodo_dia,
                    d.dia_semana,
                    pui.num_porcion,
                    me.id_periodo_dia,
                    me.id_umf,
                    me.id_servicio
            ),
            totales AS (
                SELECT
                    id_ingrediente,
                    ingrediente,
                    "unidadIngrediente",
                    presentacion,
                    dia,
                    CASE
                        WHEN COALESCE(ind_sin_redondeo, FALSE) = TRUE
                            THEN suma_racion_platillo * num_porcion
                        ELSE ROUND(suma_racion_platillo * num_porcion)
                    END AS total
                FROM platillos
            )
            SELECT
                id_ingrediente,
                ingrediente,
                "unidadIngrediente",
                presentacion,
                COALESCE(SUM(total) FILTER (WHERE dia = 'MARTES'), 0) AS martes,
                COALESCE(SUM(total) FILTER (WHERE dia = 'MIERCOLES'), 0) AS miercoles,
                COALESCE(SUM(total) FILTER (WHERE dia = 'JUEVES'), 0) AS jueves,
                COALESCE(SUM(total) FILTER (WHERE dia = 'VIERNES'), 0) AS viernes,
                COALESCE(SUM(total) FILTER (WHERE dia = 'SABADO'), 0) AS sabado,
                COALESCE(SUM(total) FILTER (WHERE dia = 'DOMINGO'), 0) AS domingo,
                COALESCE(SUM(total) FILTER (WHERE dia = 'LUNES'), 0) AS lunes,
                (COALESCE(SUM(total) FILTER (WHERE dia = 'MARTES'), 0) +
                COALESCE(SUM(total) FILTER (WHERE dia = 'MIERCOLES'), 0) +
                COALESCE(SUM(total) FILTER (WHERE dia = 'JUEVES'), 0) +
                COALESCE(SUM(total) FILTER (WHERE dia = 'VIERNES'), 0) +
                COALESCE(SUM(total) FILTER (WHERE dia = 'SABADO'), 0) +
                COALESCE(SUM(total) FILTER (WHERE dia = 'DOMINGO'), 0) +
                COALESCE(SUM(total) FILTER (WHERE dia = 'LUNES'), 0)
                ) AS total
            FROM totales
            GROUP BY
                id_ingrediente,
                ingrediente,
                "unidadIngrediente",
                presentacion
            ORDER BY ingrediente
            """)
	List<LinkedHashMap<String, Object>> obtenerIngredientesPorGrupo(@Param("r") OrdenReporteRequest request,
			@Param("idGrupoIngrediente") Long idGrupoIngrediente);

}
