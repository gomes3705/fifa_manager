package com.example.fifa.controller;

import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Date;
import java.util.List;
import java.util.Map;

@RestController
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> health() {
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return ResponseEntity.ok(Map.of(
                    "status", "UP",
                    "application", "fifa-manager",
                    "database", "PostgreSQL",
                    "dbQuery", result
            ));
        } catch (DataAccessException ex) {
            return ResponseEntity.status(503).body(Map.of(
                    "status", "DOWN",
                    "application", "fifa-manager",
                    "database", "PostgreSQL",
                    "error", ex.getMostSpecificCause().getMessage()
            ));
        }
    }

    @GetMapping("/api/db")
    public ResponseEntity<Map<String, Object>> verifyDatabase() {
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return ResponseEntity.ok(Map.of(
                    "status", "OK",
                    "database", "PostgreSQL",
                    "queryResult", result
            ));
        } catch (DataAccessException ex) {
            return ResponseEntity.status(503).body(Map.of(
                    "status", "DOWN",
                    "database", "PostgreSQL",
                    "error", ex.getMostSpecificCause().getMessage()
            ));
        }
    }

    @GetMapping("/api/jogadores/count")
    public ResponseEntity<Map<String, Object>> countJogadores() {
        try {
            Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM public.jogador", Integer.class);
            return ResponseEntity.ok(Map.of(
                    "status", "OK",
                    "table", "jogador",
                    "count", total
            ));
        } catch (DataAccessException ex) {
            return ResponseEntity.status(503).body(Map.of(
                    "status", "ERROR",
                    "message", "Não foi possível contar jogadores. Falha ao conectar ao banco de dados.",
                    "error", ex.getMostSpecificCause().getMessage()
            ));
        }
    }

    @GetMapping("/api/jogadores")
    public ResponseEntity<?> listJogadores() {
        try {
            var jogadores = jdbcTemplate.query(
                    "SELECT id_jogador, nome, posicao, altura, peso, clube_atual, data_nascimento FROM public.jogador ORDER BY id_jogador DESC LIMIT 8",
                    (rs, rowNum) -> Map.of(
                            "id_jogador", rs.getInt("id_jogador"),
                            "nome", rs.getString("nome"),
                            "posicao", rs.getString("posicao"),
                            "altura", rs.getObject("altura"),
                            "peso", rs.getObject("peso"),
                            "clube_atual", rs.getString("clube_atual"),
                            "data_nascimento", rs.getDate("data_nascimento") != null ? rs.getDate("data_nascimento").toString() : null
                    )
            );
            return ResponseEntity.ok(jogadores);
        } catch (DataAccessException ex) {
            return ResponseEntity.status(503).body(Map.of(
                    "status", "ERROR",
                    "message", "Não foi possível carregar jogadores. Falha ao conectar ao banco de dados.",
                    "error", ex.getMostSpecificCause().getMessage()
            ));
        }
    }

    @GetMapping("/api/jogador")
    public ResponseEntity<Map<String, Object>> jogadorInfo() {
        return ResponseEntity.ok(Map.of(
                "status", "OK",
                "method", "GET",
                "message", "Use POST /api/jogador para criar um jogador. Use GET /api/jogadores para listar jogadores."
        ));
    }

    @PostMapping("/api/jogador")
    public ResponseEntity<Map<String, Object>> createJogador(@RequestBody JogadorRequest request) {
        if (request.nome() == null || request.nome().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "ERROR",
                    "message", "O campo 'nome' é obrigatório."
            ));
        }

        if (request.altura() == null || request.altura().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "ERROR",
                    "message", "O campo 'altura' é obrigatório."
            ));
        }

        if (request.peso() == null || request.peso().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "ERROR",
                    "message", "O campo 'peso' é obrigatório."
            ));
        }

        Double altura;
        Double peso;
        try {
            altura = Double.valueOf(request.altura());
            peso = Double.valueOf(request.peso());
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "ERROR",
                    "message", "Os campos 'altura' e 'peso' devem ser valores numéricos válidos."
            ));
        }

        if (altura <= 0 || peso <= 0) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "ERROR",
                    "message", "Os campos 'altura' e 'peso' devem ser maiores que zero."
            ));
        }

        Date nascimento = null;
        if (request.data_nascimento() != null && !request.data_nascimento().isBlank()) {
            try {
                nascimento = Date.valueOf(request.data_nascimento());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", "ERROR",
                        "message", "A data de nascimento deve estar no formato YYYY-MM-DD."
                ));
            }
        }

        try {
            Integer idJogador = jdbcTemplate.queryForObject(
                    "INSERT INTO public.jogador(nome, posicao, altura, peso, clube_atual, data_nascimento) VALUES (?, ?, ?, ?, ?, ?) RETURNING id_jogador",
                    Integer.class,
                    request.nome(),
                    request.posicao(),
                    altura,
                    peso,
                    request.clube_atual(),
                    nascimento
            );

            return ResponseEntity.ok(Map.of(
                    "status", "OK",
                    "id_jogador", idJogador
            ));
        } catch (DataAccessException ex) {
            return ResponseEntity.status(503).body(Map.of(
                    "status", "ERROR",
                    "message", "Falha ao conectar ao banco de dados. Verifique usuário e senha em application.properties.",
                    "error", ex.getMostSpecificCause().getMessage()
            ));
        }
    }
}

record JogadorRequest(
        String nome,
        String posicao,
        String altura,
        String peso,
        String clube_atual,
        String data_nascimento
) {
}
