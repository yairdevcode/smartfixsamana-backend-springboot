package com.smartfixsamana.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de regresión de los ajustes de la evidencia GA11-220501098-AA3-EV01.
 *
 * Cada prueba reproduce uno de los defectos registrados en el informe de
 * resultados (AA2-EV01) y comprueba la respuesta exacta que debe dar el
 * sistema. Las aserciones exigen un solo código HTTP, nunca "401 o 403" ni
 * "sin error 5xx": esa fue la lección L01 del informe de lecciones aprendidas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Regresión - ajustes de calidad AA3")
class AjustesCalidadIntegrationTest {

    private static final long ID_INEXISTENTE = 999999L;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("DEF-001 y DEF-010: sin token responde 401 con la cabecera WWW-Authenticate")
    void sinTokenRespondeNoAutenticado() throws Exception {
        mockMvc.perform(get("/customers/{id}", 1L))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DEF-009: una reparación inexistente responde 404")
    void reparacionInexistenteRespondeNoEncontrado() throws Exception {
        mockMvc.perform(get("/repairs/{id}", ID_INEXISTENTE))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DEF-009: un celular inexistente responde 404")
    void celularInexistenteRespondeNoEncontrado() throws Exception {
        mockMvc.perform(get("/phones/{id}", ID_INEXISTENTE))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DEF-007: el catálogo rechaza precios negativos con 400")
    void catalogoRechazaPreciosNegativos() throws Exception {
        String cuerpo = """
                {"name":"Pantalla de prueba","quantity":1,"minStock":1,
                 "purchasePrice":-5000,"salePrice":-9000}
                """;
        mockMvc.perform(post("/api/parts-catalog")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.purchasePrice").exists())
                .andExpect(jsonPath("$.salePrice").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DEF-008: el registro de reparaciones rechaza mano de obra negativa con 400")
    void reparacionRechazaManoDeObraNegativa() throws Exception {
        String cuerpo = """
                {"fault":"Pantalla rota","state":"Pendiente","laborCost":-50000}
                """;
        mockMvc.perform(post("/repairs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.laborCost").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DEF-008: la edición de mano de obra rechaza valores negativos con 400")
    void edicionDeManoDeObraRechazaNegativos() throws Exception {
        mockMvc.perform(patch("/repairs/{id}/labor-cost", ID_INEXISTENTE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"laborCost\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DEF-011: la edición de un celular valida el cuerpo y responde 400")
    void edicionDeCelularValidaElCuerpo() throws Exception {
        mockMvc.perform(put("/phones/{id}", ID_INEXISTENTE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"brand\":\"\",\"model\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.brand").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DEF-012: una reparación externa con precio negativo responde 400")
    void reparacionExternaRechazaPrecioNegativo() throws Exception {
        String cuerpo = """
                {"clientName":"Cliente de prueba","phoneBrand":"Samsung","solution":"Cambio de pin",
                 "repairPrice":-20000,"status":"REPARADO","date":"2026-12-04"}
                """;
        mockMvc.perform(post("/api/external-repairs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DEF-012: un repuesto cobrado con precio negativo responde 400")
    void repuestoDeReparacionRechazaPrecioNegativo() throws Exception {
        String cuerpo = """
                {"partCatalogId":1,"quantity":1,"priceCharged":-1000}
                """;
        mockMvc.perform(post("/api/repairs/{id}/parts", ID_INEXISTENTE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.priceCharged").exists());
    }
}
