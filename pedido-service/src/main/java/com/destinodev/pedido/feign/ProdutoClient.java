package com.destinodev.pedido.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Cliente Feign para comunicação com o Produto Service.
 * O nome "produto-service" é o application.name registrado no Eureka.
 * O load balancing é feito automaticamente via Spring Cloud LoadBalancer.
 */
@FeignClient(
    name = "produto-service",
    fallback = ProdutoClientFallback.class
)
public interface ProdutoClient {

    @GetMapping("/api/produtos/{id}/estoque")
    ResponseEntity<Integer> verificarEstoque(@PathVariable("id") Long produtoId);

    @PatchMapping("/api/produtos/{id}/estoque/reservar")
    ResponseEntity<Void> reservarEstoque(
            @PathVariable("id") Long produtoId,
            @RequestParam("quantidade") int quantidade);
}
