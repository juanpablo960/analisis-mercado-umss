package com.umss.sistemas.tallerss.service;

import com.umss.sistemas.tallerss.entity.Empleador;
import com.umss.sistemas.tallerss.entity.Titulado;
import com.umss.sistemas.tallerss.repository.EmpleadorRepository;
import com.umss.sistemas.tallerss.repository.TituladoRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

class ExcelServiceTest {

    @Mock
    private TituladoRepository tituladoRepository;

    @Mock
    private EmpleadorRepository empleadorRepository;

    @InjectMocks
    private ExcelService excelService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ===================================================================
    // PRUEBA 1: Procesar Excel de Titulados (Éxito)
    // ===================================================================
    @Test
    void testProcesarExcelTitulados() throws Exception {
        // 1. Creamos un Excel falso en memoria
        MockMultipartFile file = crearExcelFalsoParaTitulados();

        // 2. Ejecutamos el método
        excelService.procesarExcelTitulados(file);

        // 3. Verificamos que se haya llamado a saveAll() exactamente 1 vez
        ArgumentCaptor<List<Titulado>> captor = ArgumentCaptor.forClass(List.class);
        verify(tituladoRepository, times(1)).saveAll(captor.capture());

        // 4. Verificamos que los datos se leyeron bien
        List<Titulado> guardados = captor.getValue();
        assertEquals(1, guardados.size()); // Le pusimos 1 fila en el excel falso
        assertEquals("Hombre", guardados.get(0).getRespuestas().get("Género"));
        assertEquals("27 - 30 años", guardados.get(0).getRespuestas().get("Edad"));
    }

    // ===================================================================
    // PRUEBA 2: Procesar Excel de Empleadores (Éxito)
    // ===================================================================
    @Test
    void testProcesarExcelEmpleadores() throws Exception {
        // 1. Creamos un Excel falso en memoria
        MockMultipartFile file = crearExcelFalsoParaEmpleadores();

        // 2. Ejecutamos el método
        excelService.procesarExcelEmpleadores(file);

        // 3. Verificamos que se haya llamado a saveAll()
        ArgumentCaptor<List<Empleador>> captor = ArgumentCaptor.forClass(List.class);
        verify(empleadorRepository, times(1)).saveAll(captor.capture());

        // 4. Verificamos los datos
        List<Empleador> guardados = captor.getValue();
        assertEquals(1, guardados.size());
        // Verificamos que el nombre de la empresa se haya extraído correctamente
        assertEquals("Tech Corp", guardados.get(0).getNombreEmpresa());
        assertEquals("Privado", guardados.get(0).getRespuestas().get("Tipo de organización"));
    }

    // ===================================================================
    // PRUEBA 3: Manejo de error si el archivo no es un Excel
    // ===================================================================
    @Test
    void testProcesarExcelInvalido() {
        // Simulamos un archivo de texto plano en lugar de un Excel
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "Esto no es un Excel".getBytes()
        );

        // Verificamos que lance una excepción
        assertThrows(Exception.class, () -> {
            excelService.procesarExcelTitulados(file);
        });
    }

    // ===================================================================
    // MÉTODOS AUXILIARES PARA CREAR EXCEL FALSOS
    // ===================================================================
    private MockMultipartFile crearExcelFalsoParaTitulados() throws Exception {
        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Titulados");

        // Fila de cabecera (índice 0)
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Edad");
        headerRow.createCell(1).setCellValue("Género");

        // Fila de datos (índice 1)
        Row dataRow = sheet.createRow(1);
        dataRow.createCell(0).setCellValue("27 - 30 años");
        dataRow.createCell(1).setCellValue("Hombre");

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        workbook.write(bos);
        workbook.close();

        return new MockMultipartFile(
                "file", "titulados.xlsx", 
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", 
                bos.toByteArray()
        );
    }

    private MockMultipartFile crearExcelFalsoParaEmpleadores() throws Exception {
        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Empleadores");

        // Fila de cabecera (índice 0)
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Nombre de la Empresa");
        headerRow.createCell(1).setCellValue("Tipo de organización");

        // Fila de datos (índice 1)
        Row dataRow = sheet.createRow(1);
        dataRow.createCell(0).setCellValue("Tech Corp");
        dataRow.createCell(1).setCellValue("Privado");

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        workbook.write(bos);
        workbook.close();

        return new MockMultipartFile(
                "file", "empleadores.xlsx", 
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", 
                bos.toByteArray()
        );
    }
}