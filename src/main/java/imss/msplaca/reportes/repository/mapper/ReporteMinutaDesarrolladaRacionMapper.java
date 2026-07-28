package imss.msplaca.reportes.repository.mapper;

import java.util.LinkedHashMap;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import imss.msplaca.reportes.models.dto.IngredienteRacionRowDTO;
import imss.msplaca.reportes.models.dto.MinutaVariedadDTO;
import imss.msplaca.reportes.models.request.OrdenReporteRequest;

@Mapper
public interface ReporteMinutaDesarrolladaRacionMapper {

    @Select("""
            SELECT
                me.id_minuta_variedad AS idMinutaVariedad,
                me.id_variedad AS idVariedad,
                me.id_servicio AS idServicio,
                d.fecha AS fecha,
                d.num_minuta AS numMinuta
            FROM planeacion.minuta_variedad me
            INNER JOIN catalogo.servicio s ON s.id_servicio = me.id_servicio
            INNER JOIN planeacion.periodo_dia d ON me.id_periodo_dia = d.id_periodo_dia
            INNER JOIN planeacion.minuta_variedad_platillo pa ON pa.id_minuta_variedad = me.id_minuta_variedad
            WHERE 
              d.fecha = TO_DATE(#{r.fecha}, 'DD/MM/YYYY')
              AND me.id_umf = #{r.idUnidad}
              AND (CAST(#{r.idServicio} AS BIGINT) IS NULL OR me.id_servicio = #{r.idServicio})
              AND me.id_variedad IN (1, 2, 3, 4, 5, 6, 7, 8, 11, 13)
            GROUP BY
                me.id_minuta_variedad,
                me.id_variedad,
                me.id_servicio,
                d.fecha,
                d.num_minuta
            """)
    List<MinutaVariedadDTO> obtenerMinutaVariedadPorFecha(@Param("r") OrdenReporteRequest request);

    @Select("""
            SELECT
                pa.id_platillo AS idPlatillo,
                pp.nombre_platillo AS nomPlatillo,

                COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Normal A'), 0) AS "A",
                COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Normal B'), 0) AS "B",
                COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Blanda'), 0) AS "Blanda",
                COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Especial'), 0) AS "Especial",
                COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Modificadas HC'), 0) AS "HC",
                COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Modificadas Na'), 0) AS "NA",
                COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Modificadas Lip'), 0) AS "LIP",
                COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Sin Colesisto'), 0) AS "Sin Colesisto",
                COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Complementaria C'), 0) AS "C",
                COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Complementaria E'), 0) AS "E",
                COALESCE(SUM(pa.num_racion_platillo), 0) AS "TOTAL"

            FROM planeacion.minuta_variedad me
            INNER JOIN planeacion.periodo_dia d ON me.id_periodo_dia = d.id_periodo_dia
            INNER JOIN planeacion.minuta_variedad_platillo pa ON pa.id_minuta_variedad = me.id_minuta_variedad
            INNER JOIN catalogo.variedad pv ON pv.id_variedad = me.id_variedad
            INNER JOIN receta.platillo pp ON pp.id_platillo = pa.id_platillo
            
            WHERE d.fecha = TO_DATE(#{r.fecha}, 'DD/MM/YYYY')
              AND me.id_umf = #{r.idUnidad}
              AND (CAST(#{r.idServicio} AS BIGINT) IS NULL OR me.id_servicio = #{r.idServicio})
              AND pa.ind_activo = TRUE
              AND pv.descripcion_variedad IN (
                  'Normal A', 'Normal B', 'Blanda', 'Especial',
                  'Modificadas HC', 'Modificadas Na', 'Modificadas Lip',
                  'Sin Colesisto', 'Complementaria C', 'Complementaria E'
              )
            GROUP BY pa.id_platillo, pp.nombre_platillo
            ORDER BY pp.nombre_platillo
            """)
    List<LinkedHashMap<String, Object>> obtenerRacionesPlatillos(@Param("r") OrdenReporteRequest request);

    @Select("""
            WITH variedades AS (
                SELECT id_variedad, descripcion_variedad
                FROM catalogo.variedad
                WHERE descripcion_variedad IN (
                    'Normal A', 'Normal B', 'Blanda', 'Especial',
                    'Modificadas HC', 'Modificadas Na', 'Modificadas Lip',
                    'Sin Colesisto', 'Complementaria C', 'Complementaria E'
                )
            ),
            datos AS (
                SELECT
                    pp.nombre_platillo AS "NOM_PLATILLO",
                    t.descripcion_ingrediente AS "DES_INGREDIENTE",
                    UPPER(LEFT(pps.descripcion_presentacion, 1)) AS "U",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Normal A'), 0) AS "NORMAL_A",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Normal B'), 0) AS "NORMAL_B",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Blanda'), 0) AS "BLANDA",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Especial'), 0) AS "ESPECIAL",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Modificadas HC'), 0) AS "MODIFICADAS_HC",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Modificadas Na'), 0) AS "MODIFICADAS_NA",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Modificadas Lip'), 0) AS "MODIFICADAS_LIP",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Sin Colesisto'), 0) AS "SIN_COLESISTO",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Complementaria C'), 0) AS "COMPLEMENTARIA_C",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Complementaria E'), 0) AS "COMPLEMENTARIA_E"
                FROM planeacion.minuta_variedad me
                INNER JOIN planeacion.periodo_dia d ON me.id_periodo_dia = d.id_periodo_dia
                INNER JOIN planeacion.minuta_variedad_platillo pa ON pa.id_minuta_variedad = me.id_minuta_variedad
                INNER JOIN receta.platillo pp ON pa.id_platillo = pp.id_platillo
                INNER JOIN receta.platillo_ingrediente ppi ON pa.id_platillo = ppi.id_platillo
                INNER JOIN receta.umf_ingrediente pui ON ppi.id_umf_ingrediente = pui.id_umf_ingrediente
                INNER JOIN catalogo.ingrediente t ON t.id_ingrediente = pui.id_ingrediente
                INNER JOIN variedades v ON v.id_variedad = me.id_variedad
                INNER JOIN receta.ingrediente_presentacion ppi2 ON ppi2.id_ingrediente = t.id_ingrediente
                INNER JOIN catalogo.presentacion_ingrediente pps ON pps.id_presentacion = ppi2.id_presentacion
                WHERE 
                  pa.id_platillo = #{idPlatillo}
                  AND (CAST(#{r.idServicio} AS BIGINT) IS NULL OR me.id_servicio = #{r.idServicio})
                  AND pa.ind_activo = TRUE
                GROUP BY pp.nombre_platillo, t.descripcion_ingrediente, pps.descripcion_presentacion
            )
            SELECT
                "NOM_PLATILLO",
                "DES_INGREDIENTE",
                "U",
                "NORMAL_A",
                "NORMAL_B",
                "BLANDA",
                "ESPECIAL",
                "MODIFICADAS_HC",
                "MODIFICADAS_NA",
                "MODIFICADAS_LIP",
                "SIN_COLESISTO",
                "COMPLEMENTARIA_C",
                "COMPLEMENTARIA_E",
                COALESCE("NORMAL_A", 0)
                    + COALESCE("NORMAL_B", 0)
                    + COALESCE("BLANDA", 0)
                    + COALESCE("ESPECIAL", 0)
                    + COALESCE("MODIFICADAS_HC", 0)
                    + COALESCE("MODIFICADAS_NA", 0)
                    + COALESCE("MODIFICADAS_LIP", 0)
                    + COALESCE("SIN_COLESISTO", 0)
                    + COALESCE("COMPLEMENTARIA_C", 0)
                    + COALESCE("COMPLEMENTARIA_E", 0) AS "TOTAL"
            FROM datos
            ORDER BY "NOM_PLATILLO" DESC, "DES_INGREDIENTE", "U"
            """)
    List<LinkedHashMap<String, Object>> obtenerIngredientesPorPlatillo(
            @Param("r") OrdenReporteRequest request,
            @Param("idPlatillo") Long idPlatillo);

    @Select("""
            WITH resumen AS (
                SELECT
                    pa.id_platillo,
                    pp.nombre_platillo,
                    COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Normal A'), 0) AS "A",
                    COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Normal B'), 0) AS "B",
                    COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Blanda'), 0) AS "BLANDA",
                    COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Especial'), 0) AS "ESPECIAL",
                    COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Modificadas HC'), 0) AS "HC",
                    COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Modificadas Na'), 0) AS "NA",
                    COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Modificadas Lip'), 0) AS "LIP",
                    COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Sin Colesisto'), 0) AS "SIN_COLESISTO",
                    COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Complementaria C'), 0) AS "C",
                    COALESCE(SUM(pa.num_racion_platillo) FILTER (WHERE pv.descripcion_variedad = 'Complementaria E'), 0) AS "E",
                    COALESCE(SUM(pa.num_racion_platillo), 0) AS "TOTAL"
                FROM planeacion.minuta_variedad me
                INNER JOIN planeacion.periodo_dia d ON d.id_periodo_dia = me.id_periodo_dia
                INNER JOIN planeacion.minuta_variedad_platillo pa ON pa.id_minuta_variedad = me.id_minuta_variedad
                INNER JOIN catalogo.variedad pv ON pv.id_variedad = me.id_variedad
                INNER JOIN receta.platillo pp ON pp.id_platillo = pa.id_platillo
                WHERE d.fecha = TO_DATE(#{r.fecha}, 'DD/MM/YYYY')
                  AND me.id_umf = #{r.idUnidad}
                  AND (CAST(#{r.idServicio} AS BIGINT) IS NULL OR me.id_servicio = #{r.idServicio})
                  AND pa.ind_activo = TRUE
                  AND pv.descripcion_variedad IN (
                      'Normal A', 'Normal B', 'Blanda', 'Especial',
                      'Modificadas HC', 'Modificadas Na', 'Modificadas Lip',
                      'Sin Colesisto', 'Complementaria C', 'Complementaria E'
                  )
                GROUP BY pa.id_platillo, pp.nombre_platillo
            ),
            ingredientes AS (
                SELECT
                    r.id_platillo,
                    t.descripcion_ingrediente,
                    ppi2.num_gramaje,
                    UPPER(LEFT(pps.descripcion_presentacion, 1)) AS "U",
                    UPPER(LEFT(ppi2.descripcion_unidad, 1)) AS "P",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Normal A'), 0) AS "A",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Normal B'), 0) AS "B",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Blanda'), 0) AS "BLANDA",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Especial'), 0) AS "ESPECIAL",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Modificadas HC'), 0) AS "HC",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Modificadas Na'), 0) AS "NA",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Modificadas Lip'), 0) AS "LIP",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Sin Colesisto'), 0) AS "SIN_COLESISTO",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Complementaria C'), 0) AS "C",
                    COALESCE(SUM(pui.num_porcion * pa.num_racion_platillo) FILTER (WHERE v.descripcion_variedad = 'Complementaria E'), 0) AS "E"
                FROM resumen r
                INNER JOIN planeacion.minuta_variedad_platillo pa ON pa.id_platillo = r.id_platillo
                INNER JOIN planeacion.minuta_variedad me ON me.id_minuta_variedad = pa.id_minuta_variedad
                INNER JOIN planeacion.periodo_dia d ON d.id_periodo_dia = me.id_periodo_dia
                INNER JOIN catalogo.variedad v ON v.id_variedad = me.id_variedad
                INNER JOIN receta.platillo_ingrediente ppi ON ppi.id_platillo = pa.id_platillo
                INNER JOIN receta.umf_ingrediente pui ON pui.id_umf_ingrediente = ppi.id_umf_ingrediente
                INNER JOIN catalogo.ingrediente t ON t.id_ingrediente = pui.id_ingrediente
                INNER JOIN receta.ingrediente_presentacion ppi2 ON ppi2.id_ingrediente = t.id_ingrediente
                INNER JOIN catalogo.presentacion_ingrediente pps ON pps.id_presentacion = ppi2.id_presentacion
                
                WHERE d.fecha = TO_DATE(#{r.fecha}, 'DD/MM/YYYY')
                  AND me.id_umf = #{r.idUnidad}
                  AND (CAST(#{r.idServicio} AS BIGINT) IS NULL OR me.id_servicio = #{r.idServicio})
                  AND pa.ind_activo = TRUE
                  AND v.descripcion_variedad IN (
                      'Normal A', 'Normal B', 'Blanda', 'Especial',
                      'Modificadas HC', 'Modificadas Na', 'Modificadas Lip',
                      'Sin Colesisto', 'Complementaria C', 'Complementaria E'
                  )
                GROUP BY r.id_platillo, t.descripcion_ingrediente, ppi2.num_gramaje, ppi2.descripcion_unidad, pps.descripcion_presentacion
            ),
            salida AS (
                SELECT
                    r.id_platillo,
                    1 AS orden_tipo,
                    r.nombre_platillo AS orden_nombre,
                    r.id_platillo::text AS "columna1",
                    NULL::text AS "columna2",
                    NULL::text AS "columnaP",
                    r.nombre_platillo::text AS "columna4",
                    r."A"::text AS "a",
                    r."B"::text AS "b",
                    r."BLANDA"::text AS "blanda",
                    r."ESPECIAL"::text AS "especial",
                    r."HC"::text AS "hc",
                    r."NA"::text AS "na",
                    r."LIP"::text AS "lip",
                    r."SIN_COLESISTO"::text AS "sinColesisto",
                    r."C"::text AS "c",
                    r."E"::text AS "e",
                    r."TOTAL"::text AS "total"
                FROM resumen r

                UNION ALL

                SELECT
                    i.id_platillo,
                    2 AS orden_tipo,
                    i.descripcion_ingrediente AS orden_nombre,
                    NULL::text AS "columna1",
                    i."U"::text AS "columna2",
                    i."P"::text AS "columnaP",
                    i.descripcion_ingrediente::text AS "columna4",
                    TO_CHAR(i."A", 'FM9999999990.0') AS "a",
                    TO_CHAR(i."B", 'FM9999999990.0') AS "b",
                    TO_CHAR(i."BLANDA", 'FM9999999990.0') AS "blanda",
                    TO_CHAR(i."ESPECIAL", 'FM9999999990.0') AS "especial",
                    TO_CHAR(i."HC", 'FM9999999990.0') AS "hc",
                    TO_CHAR(i."NA", 'FM9999999990.0') AS "na",
                    TO_CHAR(i."LIP", 'FM9999999990.0') AS "lip",
                    TO_CHAR(i."SIN_COLESISTO", 'FM9999999990.0') AS "sinColesisto",
                    TO_CHAR(i."C", 'FM9999999990.0') AS "c",
                    TO_CHAR(i."E", 'FM9999999990.0') AS "e",
                    TO_CHAR(
                        (
                            i."A" + i."B" + i."BLANDA" + i."ESPECIAL" + i."HC"
                            + i."NA" + i."LIP" + i."SIN_COLESISTO" + i."C" + i."E"
                        )
                        / NULLIF(i.num_gramaje, 0),
                        'FM9999999990.00'
                    ) AS "total"
                FROM ingredientes i
            )
            SELECT
                "columna1",
                "columna4",
                "columna2",
                "columnaP",
                "a",
                "b",
                "blanda",
                "especial",
                "hc",
                "na",
                "lip",
                "sinColesisto",
                "c",
                "e",
                "total"
            FROM salida
            ORDER BY id_platillo, orden_tipo, orden_nombre
            """)
    List<IngredienteRacionRowDTO> buscarIngredientesPlatillo(@Param("r") OrdenReporteRequest request);

}