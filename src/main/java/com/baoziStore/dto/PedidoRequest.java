package com.baoziStore.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PedidoRequest(
        @JsonProperty("clienteId") Long clienteId,
        @JsonProperty("produtoId") Long produtoId,
        @JsonProperty("quantidade") Integer quantidade
) {
}
