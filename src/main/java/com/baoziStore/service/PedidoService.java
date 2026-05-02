package com.baoziStore.service;

import com.baoziStore.dto.PedidoRequest;
import com.baoziStore.model.PedidoEntity;
import com.baoziStore.repository.ClienteRepository;
import com.baoziStore.repository.PedidoRepository;
import com.baoziStore.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final ClienteService clienteService;
    private final ProdutoService produtoService;

    public List<PedidoEntity> findAll() {
        return pedidoRepository.findAll();
    }

    public PedidoEntity findById(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Nenhum pedido encontrado para o id " + id));
    }

    public PedidoEntity createOrder(PedidoRequest pedidoRequest) {
        validateClient(pedidoRequest);

        var cliente = clienteService.findById(pedidoRequest.clienteId());
        var produto = produtoService.findById(pedidoRequest.produtoId());

        PedidoEntity novo = new PedidoEntity();
        novo.setClienteEntity(cliente);
        novo.setProdutoEntity(produto);
        novo.setQuantidade(pedidoRequest.quantidade());
        return pedidoRepository.save(novo);
    }

    public PedidoEntity updateOrder(Long id, PedidoRequest pedidoRequest) {
        validateClient(pedidoRequest);

        PedidoEntity existente = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Nenhum pedido encontrado para o id " + id));

        var cliente = clienteService.findById(pedidoRequest.clienteId());
        var produto = produtoService.findById(pedidoRequest.produtoId());

        existente.setClienteEntity(cliente);
        existente.setProdutoEntity(produto);
        existente.setQuantidade(pedidoRequest.quantidade());
        return pedidoRepository.save(existente);
    }

    public void deleteOrder(Long id) {
        if (!pedidoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum pedido encontrado para o id " + id);
        }
        pedidoRepository.deleteById(id);
    }

    private void validateClient(PedidoRequest req) {
        if (req.clienteId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "clienteId é obrigatório");
        }
        if (req.produtoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "produtoId é obrigatório");
        }
        if (req.quantidade() == null || req.quantidade() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantidade deve ser maior ou igual a 1");
        }
    }
}
