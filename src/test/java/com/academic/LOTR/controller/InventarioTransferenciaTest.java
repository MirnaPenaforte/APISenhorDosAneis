package com.academic.LOTR.controller;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InventarioTransferenciaTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    long origem, destino, item;

    @BeforeEach
    void preparar() {
        jdbc.update("DELETE FROM inventario");
        jdbc.update("DELETE FROM personagem");
        origem = jdbc.queryForObject("INSERT INTO personagem (nome, vivo) VALUES ('Frodo', true) RETURNING id", Long.class);
        destino = jdbc.queryForObject("INSERT INTO personagem (nome, vivo) VALUES ('Sam', true) RETURNING id", Long.class);
        item = jdbc.queryForObject("INSERT INTO inventario (id_personagem, nome_item, quantidade) VALUES (?, 'Lembas', 5) RETURNING id_item", Long.class, origem);
    }

    @Test
    void transfereItensEntrePersonagensSemPerderEstoque() throws Exception {
        mvc.perform(post("/api/inventario/{id}/transferencias", item)
                        .contentType("application/json")
                        .content("{\"destinoId\":" + destino + ",\"quantidade\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeOrigem").value(2))
                .andExpect(jsonPath("$.quantidadeDestino").value(3));
        assertEquals(2, quantidade(origem));
        assertEquals(3, quantidade(destino));
    }

    @Test
    void estoqueInsuficienteNaoAlteraNenhumaQuantidade() throws Exception {
        mvc.perform(post("/api/inventario/{id}/transferencias", item)
                        .contentType("application/json")
                        .content("{\"destinoId\":" + destino + ",\"quantidade\":6}"))
                .andExpect(status().isConflict());
        assertEquals(5, quantidade(origem));
        assertEquals(0, quantidade(destino));
    }

    @Test
    void somaQuantidadeQuandoDestinoJaPossuiItem() throws Exception {
        jdbc.update("INSERT INTO inventario (id_personagem, nome_item, quantidade) VALUES (?, 'Lembas', 2)", destino);
        mvc.perform(post("/api/inventario/{id}/transferencias", item)
                        .contentType("application/json")
                        .content("{\"destinoId\":" + destino + ",\"quantidade\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeDestino").value(5));
        assertEquals(2, quantidade(origem));
        assertEquals(5, quantidade(destino));
    }

    @Test
    void falhaNaEscritaDoDestinoReverteDebitoDaOrigem() throws Exception {
        jdbc.update("INSERT INTO inventario (id_personagem, nome_item, quantidade) VALUES (?, 'Lembas', 4)", destino);
        jdbc.execute("ALTER TABLE inventario ADD CONSTRAINT teste_limite_destino CHECK (quantidade <= 5)");
        try {
            assertThrows(ServletException.class, () -> mvc.perform(post("/api/inventario/{id}/transferencias", item)
                            .contentType("application/json")
                            .content("{\"destinoId\":" + destino + ",\"quantidade\":3}")));
            assertEquals(5, quantidade(origem));
            assertEquals(4, quantidade(destino));
        } finally {
            jdbc.execute("ALTER TABLE inventario DROP CONSTRAINT teste_limite_destino");
        }
    }

    private int quantidade(long personagemId) {
        return jdbc.queryForObject("SELECT COALESCE(SUM(quantidade), 0) FROM inventario WHERE id_personagem = ?", Integer.class, personagemId);
    }
}
