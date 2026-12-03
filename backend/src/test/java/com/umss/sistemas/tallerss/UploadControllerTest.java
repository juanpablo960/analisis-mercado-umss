package com.umss.sistemas.tallerss.controller;

import com.umss.sistemas.tallerss.service.ExcelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UploadControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ExcelService excelService;

    @InjectMocks
    private UploadController uploadController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Inicializamos MockMvc con el controlador real y el servicio simulado
        mockMvc = MockMvcBuilders.standaloneSetup(uploadController).build();
    }

    // ===================================================================
    // PRUEBA 1: Subir Excel de Titulados (Éxito)
    // ===================================================================
    @Test
    void testUploadTituladosExitoso() throws Exception {
        // Simulamos un archivo Excel
        MockMultipartFile file = new MockMultipartFile(
                "file", "titulados.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "data".getBytes()
        );

        // Hacemos la petición POST a /api/upload/titulados
        mockMvc.perform(multipart("/api/upload/titulados").file(file))
                .andExpect(status().isOk()) // Esperamos un HTTP 200
                .andExpect(content().string("Archivo de titulados procesado correctamente."));
    }

    // ===================================================================
    // PRUEBA 2: Subir Excel de Empleadores (Éxito)
    // ===================================================================
    @Test
    void testUploadEmpleadoresExitoso() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "empleadores.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "data".getBytes()
        );

        mockMvc.perform(multipart("/api/upload/empleadores").file(file))
                .andExpect(status().isOk())
                .andExpect(content().string("Archivo de empleadores procesado correctamente."));
    }

    // ===================================================================
    // PRUEBA 3: Manejo de Error (El archivo está corrupto)
    // ===================================================================
    @Test
    void testUploadTituladosConError() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "corrupto.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "data".getBytes()
        );

        // Le decimos a Mockito: "Cuando el servicio intente procesar cualquier archivo, lanza un error"
        doThrow(new Exception("Archivo no válido")).when(excelService).procesarExcelTitulados(any());

        mockMvc.perform(multipart("/api/upload/titulados").file(file))
                .andExpect(status().isBadRequest()) // Esperamos HTTP 400
                .andExpect(content().string("Error: Archivo no válido"));
    }
}