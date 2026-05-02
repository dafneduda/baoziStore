package com.baoziStore.service;

import com.baoziStore.model.ProdutoEntity;
import com.baoziStore.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public List<ProdutoEntity> findAll() {
        return produtoRepository.findAll();
    }

    public ProdutoEntity findById(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Nenhum produto encontrado para o id " + id));
    }

    public ProdutoEntity createProduct(ProdutoEntity produtoEntity) {
        produtoEntity.setId(null);
        validateProduct(produtoEntity);
        return produtoRepository.save(produtoEntity);
    }

    public ProdutoEntity updateProduct(Long id, ProdutoEntity produtoEntity) {
        if (!produtoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum produto encontrado para o id " + id);
        }
        if (produtoEntity.getId() != null && !produtoEntity.getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O id no corpo da requisição deve ser igual ao da URL ou ser omitido");
        }
        produtoEntity.setId(id);
        validateProduct(produtoEntity);
        return produtoRepository.save(produtoEntity);
    }

    public void deleteProduct(Long id) {
        if (!produtoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum produto encontrado para o id " + id);
        }
        produtoRepository.deleteById(id);
    }

    private void validateProduct(ProdutoEntity produtoEntity) {
        if (!StringUtils.hasText(produtoEntity.getNome())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome do produto é obrigatório");
        }
        if (produtoEntity.getPreco() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preço é obrigatório");
        }
        if (produtoEntity.getPreco().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preço não pode ser negativo");
        }
        if (produtoEntity.getEstoque() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Estoque é obrigatório (informe true ou false)");
        }
    }
}
