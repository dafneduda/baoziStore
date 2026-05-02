package com.baoziStore.service;

import com.baoziStore.model.ClienteEntity;
import com.baoziStore.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public List<ClienteEntity> findAll() {
        return clienteRepository.findAll();
    }

    public ClienteEntity findById(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Nenhum cliente encontrado para o id " + id));
    }

    public ClienteEntity createClient(ClienteEntity clienteEntity) {
        clienteEntity.setId(null);
        validateCliente(clienteEntity);
        return clienteRepository.save(clienteEntity);
    }

    public ClienteEntity updateClient(Long id, ClienteEntity clienteEntity) {
        if (!clienteRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum cliente encontrado para o id " + id);
        }
        if (clienteEntity.getId() != null && !clienteEntity.getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O id no corpo da requisição deve ser igual ao da URL ou ser omitido");
        }
        clienteEntity.setId(id);
        validateCliente(clienteEntity);
        return clienteRepository.save(clienteEntity);
    }

    public void deleteClient(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum cliente encontrado para o id " + id);
        }
        clienteRepository.deleteById(id);
    }

    private void validateCliente(ClienteEntity c) {
        if (!StringUtils.hasText(c.getNome())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome é obrigatório");
        }
        if (c.getClienteDesde() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "clienteDesde é obrigatório");
        }
    }
}
