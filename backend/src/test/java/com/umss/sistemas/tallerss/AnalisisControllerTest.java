package com.umss.sistemas.tallerss.analisis;

import com.umss.sistemas.tallerss.entity.Empleador;
import com.umss.sistemas.tallerss.entity.Titulado;
import com.umss.sistemas.tallerss.repository.EmpleadorRepository;
import com.umss.sistemas.tallerss.repository.TituladoRepository;



import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class AnalisisControllerTest {

    @Mock
    private TituladoRepository tituladoRepository;

    @Mock
    private EmpleadorRepository empleadorRepository;

    @InjectMocks
    private AnalisisController analisisController;

    @BeforeEach
    void setUp() {
        // Inicializa los mocks antes de cada prueba
        MockitoAnnotations.openMocks(this);
    }

    // ===================================================================
    // PRUEBA 1: Endpoint básico de conteo (Pantalla de inicio)
    // ===================================================================
    @Test
    void testGetResumenTotales() {
        when(tituladoRepository.count()).thenReturn(184L); // Simulamos 184 titulados
        when(empleadorRepository.count()).thenReturn(80L);  // Simulamos 80 empleadores

        Map<String, Long> resultado = analisisController.getResumenTotales();

        assertNotNull(resultado);
        assertEquals(184L, resultado.get("total_titulados"));
        assertEquals(80L, resultado.get("total_empleadores"));
    }

    // ===================================================================
    // PRUEBA 2: Guardar Titulado (Método POST)
    // ===================================================================
    @Test
    void testGuardarTituladoExitoso() {
        Map<String, Object> respuestas = new HashMap<>();
        respuestas.put("GÉNERO", "Hombre");
        respuestas.put("EDAD", "27 - 30 años");

        var respuesta = analisisController.guardarTitulado(respuestas);

        assertTrue(respuesta.getStatusCode().is2xxSuccessful());
        assertEquals("Titulado guardado correctamente", respuesta.getBody().get("mensaje"));
    }

    // ===================================================================
    // PRUEBA 3: Lógica del Dashboard de Titulados
    // ===================================================================
    @Test
    void testGetDashboardTitulados() {
        Titulado t1 = crearTituladoFalso("Hombre", "27 - 30 años", "SI", "Actualmente me encuentro trabajando", "IA");
        Titulado t2 = crearTituladoFalso("Mujer", "31 - 34 años", "SI", "Actualmente NO trabajo", "Redes");
        Titulado t3 = crearTituladoFalso("Hombre", "35 años o más", "NO", "Actualmente dedico mi tiempo COMPLETO a un emprendimiento propio", "IA");

        when(tituladoRepository.findAll()).thenReturn(Arrays.asList(t1, t2, t3));

        Map<String, Object> resultado = analisisController.getDashboardTitulados();

        assertNotNull(resultado);
        assertEquals(3, resultado.get("total_titulados"));
        assertEquals(32.67, resultado.get("edad_media")); 
        assertEquals(32.5, resultado.get("edad_mediana"));
        assertEquals(66.67, resultado.get("tasa_interes_posgrado"));
        assertEquals(66.67, resultado.get("tasa_empleo"));
    }

    // ===================================================================
    // PRUEBA 4: Chi-Cuadrado (Análisis Bivariado)
    // ===================================================================
    @Test
    void testCalcularChiCuadradoDinamico() {
        Titulado t1 = crearTituladoFalso("Hombre", "27 - 30 años", "SI", "trabajando", "IA");
        Titulado t2 = crearTituladoFalso("Hombre", "27 - 30 años", "SI", "trabajando", "IA");
        Titulado t3 = crearTituladoFalso("Mujer", "31 - 34 años", "SI", "trabajando", "Redes");
        Titulado t4 = crearTituladoFalso("Mujer", "31 - 34 años", "SI", "trabajando", "Redes");

        when(tituladoRepository.findAll()).thenReturn(Arrays.asList(t1, t2, t3, t4));

        Map<String, Object> resultado = analisisController.calcularChiCuadradoDinamico("GÉNERO", "EN CUÁL DE LAS SIGUIENTES ÁREAS");

        assertNotNull(resultado);
        assertEquals(false, resultado.get("es_independiente")); // Al estar separados, NO son independientes
        assertEquals(3.841, resultado.get("valor_critico"));
        double chiCalculado = (double) resultado.get("chi_calculado");
        assertTrue(chiCalculado > 3.841);
    }

    // ===================================================================
    // PRUEBA 5: Dashboard de Empleadores
    // ===================================================================
    @Test
    void testGetDashboardEmpleadores() {
        Empleador e1 = crearEmpleadorFalso("SI", "Sí, existe una alta probabilidad de contratación", "MAESTRIA");
        Empleador e2 = crearEmpleadorFalso("NO", "No se tiene prevista la contratación", "LICENCIATURA");

        when(empleadorRepository.findAll()).thenReturn(Arrays.asList(e1, e2));

        Map<String, Object> resultado = analisisController.getDashboardEmpleadores();

        assertEquals(2, resultado.get("total_empleadores"));
        assertEquals(50.0, resultado.get("tasa_contratacion"));
        assertEquals(50.0, resultado.get("tasa_alta_probabilidad"));
        assertEquals(50.0, resultado.get("demanda_maestria"));
    }

    // ===================================================================
    // PRUEBA 6: Casos Borde (Base de datos vacía)
    // ===================================================================
    @Test
    void testDashboardTituladosConBaseVacia() {
        when(tituladoRepository.findAll()).thenReturn(Collections.emptyList());

        Map<String, Object> resultado = analisisController.getDashboardTitulados();

        assertEquals(0, resultado.get("total_titulados"));
        assertEquals(0.0, resultado.get("tasa_empleo"));
        assertEquals(0.0, resultado.get("tasa_interes_posgrado"));
    }

    // ===================================================================
    // MÉTODOS AUXILIARES PARA CREAR DATOS FALSOS
    // ===================================================================
    private Titulado crearTituladoFalso(String genero, String edad, String interesPosgrado, String situacion, String area) {
        Titulado t = new Titulado();
        t.setId(1L);
        t.setFechaEncuesta(java.time.LocalDateTime.now());
        
        Map<String, Object> respuestas = new HashMap<>();
        respuestas.put("GÉNERO", genero);
        respuestas.put("EDAD", edad);
        respuestas.put("ESTARÍA INTERESADO", interesPosgrado);
        respuestas.put("SITUACIÓN LABORAL ACTUAL", situacion);
        respuestas.put("EN CUÁL DE LAS SIGUIENTES ÁREAS", area);
        
        t.setRespuestas(respuestas);
        return t;
    }

    private Empleador crearEmpleadorFalso(String contrato, String probabilidad, String nivel) {
        Empleador e = new Empleador();
        e.setId(1L);
        e.setFechaEncuesta(java.time.LocalDateTime.now());
        e.setNombreEmpresa("Empresa Test");

        Map<String, Object> r = new HashMap<>();
        r.put("HA CONTRATADO INGENIEROS", contrato);
        r.put("POSIBILIDAD DE INCORPORAR", probabilidad);
        r.put("NIVEL DE FORMACIÓN ACADÉMICA", nivel);
        e.setRespuestas(r);
        return e;
    }

        // ===================================================================
    // PRUEBA 7: Análisis de Contingencia (Paso a Paso)
    // ===================================================================
    @Test
    void testGetAnalisisContingencia() {
        Titulado t1 = crearTituladoFalso("Hombre", "27 - 30 años", "SI", "trabajando", "IA");
        Titulado t2 = crearTituladoFalso("Mujer", "31 - 34 años", "SI", "trabajando", "Redes");
        
        when(tituladoRepository.findAll()).thenReturn(Arrays.asList(t1, t2));

        Map<String, Object> resultado = analisisController.getAnalisisContingencia("GÉNERO", "EN CUÁL DE LAS SIGUIENTES ÁREAS");

        assertNotNull(resultado);
        assertEquals(2, resultado.get("total_general"));
        assertTrue(resultado.containsKey("pasos_chi")); // Verifica que devuelva el desglose
        assertNotNull(resultado.get("conclusion"));
        assertNotNull(resultado.get("recomendacion"));
    }

    // ===================================================================
    // PRUEBA 8: Análisis Univariado para Empleadores
    // ===================================================================
    @Test
    void testGetUnivariadoEmpleadores() {
        Empleador e1 = crearEmpleadorFalso("SI", "alta probabilidad", "MAESTRIA");
        Empleador e2 = crearEmpleadorFalso("NO", "No se tiene prevista", "LICENCIATURA");
        
        when(empleadorRepository.findAll()).thenReturn(Arrays.asList(e1, e2));

        Map<String, Object> resultado = analisisController.getUnivariadoEmpleadores("NIVEL DE FORMACIÓN ACADÉMICA");

        assertNotNull(resultado);
        assertEquals(2, resultado.get("total"));
        Map<String, Long> frecuencias = (Map<String, Long>) resultado.get("frecuencias");
        assertEquals(1L, frecuencias.get("MAESTRIA"));
        assertEquals(1L, frecuencias.get("LICENCIATURA"));
    }

    // ===================================================================
    // PRUEBA 9: Lista Filtrada (Botón "Ver" de los reportes)
    // ===================================================================
    @Test
    void testGetListaFiltrada() {
        Titulado t1 = crearTituladoFalso("Hombre", "27 - 30 años", "SI", "trabajando", "IA");
        Titulado t2 = crearTituladoFalso("Mujer", "31 - 34 años", "SI", "trabajando", "Redes");
        
        when(tituladoRepository.findAll()).thenReturn(Arrays.asList(t1, t2));

        // Simulamos que el usuario filtró por Género = "Hombre" en la tabla
        List<Map<String, Object>> resultado = analisisController.getListaFiltrada("GÉNERO", "Hombre", "", "");

        assertNotNull(resultado);
        assertEquals(1, resultado.size()); // Solo debe devolver 1 (el hombre)
        assertEquals("Hombre", resultado.get(0).get("genero"));
    }

    // ===================================================================
    // PRUEBA 10: Reportes Dinámicos de Titulados (Con filtros)
    // ===================================================================
    @Test
    void testGetReportesDinamicos() {
        Titulado t1 = crearTituladoFalso("Hombre", "27 - 30 años", "SI", "trabajando", "IA");
        Titulado t2 = crearTituladoFalso("Mujer", "31 - 34 años", "SI", "trabajando", "Redes");
        
        when(tituladoRepository.findAll()).thenReturn(Arrays.asList(t1, t2));

        // Filtramos por Genero = "Mujer"
        Map<String, Object> resultado = analisisController.getReportesDinamicos("Mujer", "");

        assertNotNull(resultado);
        assertEquals(1, resultado.get("total_filtrados")); // Solo 1 cumple el filtro
    }

    // ===================================================================
    // PRUEBA 11: Prueba para la Lista de Titulados
    // ===================================================================
    @Test
    void testGetListaTitulados() {
        Titulado t1 = crearTituladoFalso("Hombre", "27 - 30 años", "SI", "trabajando", "IA");
        when(tituladoRepository.findAll()).thenReturn(Arrays.asList(t1));

        List<Map<String, Object>> resultado = analisisController.getListaTitulados();
        
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Hombre", resultado.get(0).get("genero"));
    }
}
