package com.example.baozistore.controller;

import java.net.URI;
import java.util.List;

import com.example.baozistore.model.Cliente;
import com.example.baozistore.model.Pedido;
import com.example.baozistore.model.Produto;
import com.example.baozistore.repository.ClienteRepository;
import com.example.baozistore.repository.PedidoRepository;
import com.example.baozistore.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProdutoRepository produtos;

    public PedidoController(PedidoRepository pedidos, ClienteRepository clientes,
                            ProdutoRepository produtos) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.produtos = produtos;
    }

    public record NovoPedido(Long clienteId, Long produtoId, Integer quantidade) {
    }

    @PostMapping
    public ResponseEntity<Pedido> criar(@RequestBody NovoPedido dados) {
        if (dados.clienteId() == null || dados.produtoId() == null
                || dados.quantidade() == null || dados.quantidade() < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe cliente, produto e quantidade positiva.");
        }

        Cliente cliente = clientes.findById(dados.clienteId()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado."));
        Produto produto = produtos.findById(dados.produtoId()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."));

        Pedido pedido = pedidos.save(new Pedido(cliente, produto, dados.quantidade()));
        return ResponseEntity.created(URI.create("/pedidos/" + pedido.getId()))
                .body(pedido);
    }

    @GetMapping
    public List<Pedido> listar() {
        return pedidos.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> consultar(@PathVariable("id") Long id) {
        return ResponseEntity.of(pedidos.findById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        Pedido pedido = pedidos.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        pedidos.delete(pedido);
        return ResponseEntity.noContent().build();
    }
}