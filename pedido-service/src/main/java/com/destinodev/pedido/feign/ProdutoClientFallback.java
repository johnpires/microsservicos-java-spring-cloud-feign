package com.destinodev.pedido.feign;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * Fallback para o ProdutoClient com Resilience4j.
 * Ativado quando o Produto Service está indisponível ou lança exceção.
 */
@Component
public class ProdutoClientFallback implements ProdutoClient {

    @Override
    public ResponseEntity<Integer> verificarEstoque(Long produtoId) {
        // Retorna -1 indicando que o estoque não pôde ser verificado
        return ResponseEntity.ok(-1);
    }

    @Override
    public ResponseEntity<Void> reservarEstoque(Long produtoId, int quantidade) {
        // Retorna SERVICE_UNAVAILABLE para que o Pedido Service trate adequadamente
        return ResponseEntity.status(503).build();
    }
}
