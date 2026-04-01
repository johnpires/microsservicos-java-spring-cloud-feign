package com.destinodev.produto;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository repository;

    public List<Produto> listarTodos() {
        return repository.findAll();
    }

    public Optional<Produto> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Produto salvar(Produto produto) {
        return repository.save(produto);
    }

    @Transactional
    public Optional<Produto> atualizar(Long id, Produto dados) {
        return repository.findById(id).map(existente -> {
            existente.setNome(dados.getNome());
            existente.setDescricao(dados.getDescricao());
            existente.setPreco(dados.getPreco());
            existente.setEstoque(dados.getEstoque());
            return repository.save(existente);
        });
    }

    @Transactional
    public void deletar(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public boolean reservarEstoque(Long id, int quantidade) {
        return repository.findById(id).map(produto -> {
            if (produto.getEstoque() >= quantidade) {
                produto.setEstoque(produto.getEstoque() - quantidade);
                repository.save(produto);
                return true;
            }
            return false;
        }).orElse(false);
    }
}
