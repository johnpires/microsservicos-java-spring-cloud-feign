package com.destinodev.pedido;

import com.destinodev.pedido.feign.ProdutoClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository repository;
    private final ProdutoClient produtoClient;

    public List<Pedido> listarTodos() {
        return repository.findAll();
    }

    public Optional<Pedido> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Transactional
    @CircuitBreaker(name = "produtoServiceCB", fallbackMethod = "criarPedidoFallback")
    @Retry(name = "produtoServiceRetry")
    public Pedido criar(Pedido pedido) {
        log.info("Verificando estoque para {} itens", pedido.getItens().size());

        BigDecimal total = BigDecimal.ZERO;

        for (ItemPedido item : pedido.getItens()) {
            // Verifica e reserva estoque via Feign Client
            ResponseEntity<Void> resp = produtoClient.reservarEstoque(
                    item.getProdutoId(), item.getQuantidade());

            if (resp.getStatusCode().is5xxServerError()) {
                throw new RuntimeException("Estoque indisponível para o produto: " + item.getProdutoId());
            }

            total = total.add(item.getPrecoUnitario().multiply(
                    BigDecimal.valueOf(item.getQuantidade())));
        }

        pedido.setTotal(total);
        pedido.setStatus(Pedido.StatusPedido.CONFIRMADO);

        Pedido salvo = repository.save(pedido);
        log.info("Pedido criado com sucesso: id={}", salvo.getId());
        return salvo;
    }

    // Fallback ativado quando o Circuit Breaker abre
    public Pedido criarPedidoFallback(Pedido pedido, Exception ex) {
        log.warn("Circuit Breaker ativo - fallback para criação de pedido. Erro: {}", ex.getMessage());
        pedido.setStatus(Pedido.StatusPedido.PENDENTE);
        pedido.setTotal(BigDecimal.ZERO);
        return repository.save(pedido);
    }

    @Transactional
    public Optional<Pedido> cancelar(Long id) {
        return repository.findById(id).map(pedido -> {
            pedido.setStatus(Pedido.StatusPedido.CANCELADO);
            return repository.save(pedido);
        });
    }
}
