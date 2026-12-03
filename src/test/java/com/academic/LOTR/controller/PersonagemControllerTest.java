package com.academic.LOTR.controller;

import com.academic.LOTR.dto.PersonagemPatchRequest;
import com.academic.LOTR.dto.PersonagemRequest;
import com.academic.LOTR.dto.PersonagemResponse;
import com.academic.LOTR.service.PersonagemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PersonagemController.class)
class PersonagemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PersonagemService personagemService;

    @Test
    void putAtualizaPersonagemEDevolveResposta() throws Exception {
        PersonagemResponse response = new PersonagemResponse();
        response.setId(7L);
        response.setNome("Aragorn");
        when(personagemService.atualizar(eq(7L), any(PersonagemRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/personagem/7")
                        .contentType("application/json")
                        .content("""
                                {"nome":"Aragorn","idade":87,"vivo":true,"fotoUrl":"aragorn.jpg","melhorFeito":"Rei"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.nome").value("Aragorn"));

        verify(personagemService).atualizar(eq(7L), any(PersonagemRequest.class));
    }

    @Test
    void patchAtualizaParcialmenteEDevolveResposta() throws Exception {
        PersonagemResponse response = new PersonagemResponse();
        response.setId(7L);
        response.setNome("Aragorn II");
        when(personagemService.atualizarParcial(eq(7L), any(PersonagemPatchRequest.class))).thenReturn(response);

        mockMvc.perform(patch("/api/personagem/7")
                        .contentType("application/json")
                        .content("{\"nome\":\"Aragorn II\",\"vivo\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Aragorn II"));

        verify(personagemService).atualizarParcial(eq(7L), any(PersonagemPatchRequest.class));
    }

    @Test
    void deleteRemovePersonagemEDevolveSemConteudo() throws Exception {
        mockMvc.perform(delete("/api/personagem/7"))
                .andExpect(status().isNoContent());

        verify(personagemService).excluir(7L);
    }
}
