package com.example.baozistore.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import com.example.baozistore.model.Cliente;
import com.example.baozistore.repository.ClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final ClienteRepository repository;

    public ClienteController(ClienteRepository repository) {
        this.repository = repository;
    }

    public record NovoCliente(String nome, LocalDate clienteDesde) {
    }

    @PostMapping
    public ResponseEntity<Cliente> criar(@RequestBody NovoCliente dados) {
        if (dados.nome() == null || dados.nome().isBlank()
                || dados.clienteDesde() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o nome e a data de cadastro.");
        }

        Cliente cliente = repository.save(
                new Cliente(dados.nome().trim(), dados.clienteDesde()));
        return ResponseEntity.created(URI.create("/clientes/" + cliente.getId()))
                .body(cliente);
    }

    @GetMapping
    public List<Cliente> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> consultar(@PathVariable("id") Long id) {
        return ResponseEntity.of(repository.findById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        Cliente cliente = repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        repository.delete(cliente);
        return ResponseEntity.noContent().build();
    }
}