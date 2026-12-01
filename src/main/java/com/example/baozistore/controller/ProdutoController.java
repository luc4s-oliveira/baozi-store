package com.example.baozistore.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import com.example.baozistore.model.Produto;
import com.example.baozistore.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    public record NovoProduto(String nome, BigDecimal preco, Boolean estoque) {
    }

    @PostMapping
    public ResponseEntity<Produto> criar(@RequestBody NovoProduto dados) {
        if (dados.nome() == null || dados.nome().isBlank()
                || dados.preco() == null || dados.preco().signum() < 0
                || dados.estoque() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe nome, preço válido e estoque.");
        }

        Produto produto = repository.save(
                new Produto(dados.nome().trim(), dados.preco(), dados.estoque()));

        return ResponseEntity.created(URI.create("/produtos/" + produto.getId()))
                .body(produto);
    }

    @GetMapping
    public List<Produto> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> consultar(@PathVariable("id") Long id) {
        return ResponseEntity.of(repository.findById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        Produto produto = repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        repository.delete(produto);
        return ResponseEntity.noContent().build();
    }
}