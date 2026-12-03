package com.academic.LOTR.service;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class InventarioService {
    private final JdbcTemplate jdbc;

    public InventarioService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Serializa transferências que envolvam os mesmos personagens e reverte ambas as escritas em caso de erro. */
    @Transactional
    public TransferenciaResultado transferir(long itemId, long destinoId, int quantidade) {
        if (quantidade <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantidade deve ser positiva");
        }
        List<Item> itens = jdbc.query("SELECT id_personagem, nome_item FROM inventario WHERE id_item = ?",
                (rs, row) -> new Item(rs.getLong(1), rs.getString(2)), itemId);
        if (itens.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item não encontrado");
        }
        Item item = itens.getFirst();
        if (item.donoId() == destinoId) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Origem e destino iguais");
        }
        // Ordem fixa de bloqueio evita deadlock em transferências inversas.
        List<Long> bloqueados = jdbc.queryForList(
                "SELECT id FROM personagem WHERE id IN (?, ?) ORDER BY id FOR UPDATE",
                Long.class, item.donoId(), destinoId);
        if (bloqueados.size() != 2) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Personagem não encontrado");
        }
        int retirados = jdbc.update("UPDATE inventario SET quantidade = quantidade - ? " +
                        "WHERE id_item = ? AND id_personagem = ? AND quantidade >= ?",
                quantidade, itemId, item.donoId(), quantidade);
        if (retirados == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Estoque insuficiente");
        }
        int restante = jdbc.queryForObject("SELECT quantidade FROM inventario WHERE id_item = ?", Integer.class, itemId);
        List<Long> destinoItens = jdbc.queryForList(
                "SELECT id_item FROM inventario WHERE id_personagem = ? AND nome_item = ?",
                Long.class, destinoId, item.nome());
        int totalDestino;
        if (destinoItens.isEmpty()) {
            totalDestino = jdbc.queryForObject(
                    "INSERT INTO inventario (id_personagem, nome_item, quantidade) VALUES (?, ?, ?) RETURNING quantidade",
                    Integer.class, destinoId, item.nome(), quantidade);
        } else {
            totalDestino = jdbc.queryForObject(
                    "UPDATE inventario SET quantidade = quantidade + ? WHERE id_item = ? RETURNING quantidade",
                    Integer.class, quantidade, destinoItens.getFirst());
        }
        return new TransferenciaResultado(restante, totalDestino);
    }

    private record Item(long donoId, String nome) {}
    public record TransferenciaResultado(int quantidadeOrigem, int quantidadeDestino) {}
}
