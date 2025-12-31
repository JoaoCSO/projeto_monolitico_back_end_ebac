package com.exemplo.service;

import com.exemplo.entity.Produto;
import com.exemplo.repository.ProdutoRepository;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.validation.Valid;
import java.io.Serializable;
import java.util.List;

@Stateless
public class ProdutoService implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private ProdutoRepository produtoRepository;

    /**
     * Salvar produto com validação de regras de negócio
     */
    public Produto salvar(@Valid Produto produto) {
        // Validação: verificar se já existe produto com mesmo nome (exceto o próprio)
        if (produto.getId() == null && produtoRepository.existePorNome(produto.getNome())) {
            throw new IllegalArgumentException("Já existe um produto com este nome");
        }

        // Validação: garantir que quantidade não seja negativa
        if (produto.getQuantidade() < 0) {
            throw new IllegalArgumentException("Quantidade não pode ser negativa");
        }

        return produtoRepository.salvar(produto);
    }

    /**
     * Buscar produto por ID
     */
    public Produto buscarPorId(Long id) {
        Produto produto = produtoRepository.buscarPorId(id);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado");
        }
        return produto;
    }

    /**
     * Listar todos os produtos
     */
    public List<Produto> listarTodos() {
        return produtoRepository.listarTodos();
    }

    /**
     * Listar apenas produtos ativos
     */
    public List<Produto> listarAtivos() {
        return produtoRepository.listarAtivos();
    }

    /**
     * Buscar produtos por nome
     */
    public List<Produto> buscarPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return listarTodos();
        }
        return produtoRepository.buscarPorNome(nome);
    }

    /**
     * Excluir produto (fisicamente)
     */
    public void excluir(Long id) {
        produtoRepository.excluir(id);
    }

    /**
     * Inativar produto (exclusão lógica)
     */
    public void inativar(Long id) {
        produtoRepository.inativar(id);
    }

    /**
     * Atualizar estoque
     */
    public void atualizarEstoque(Long id, Integer quantidade) {
        Produto produto = buscarPorId(id);

        if (quantidade < 0) {
            throw new IllegalArgumentException("Quantidade não pode ser negativa");
        }

        produto.setQuantidade(quantidade);
        produtoRepository.salvar(produto);
    }

    /**
     * Adicionar ao estoque
     */
    public void adicionarEstoque(Long id, Integer quantidade) {
        Produto produto = buscarPorId(id);

        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser positiva");
        }

        produto.setQuantidade(produto.getQuantidade() + quantidade);
        produtoRepository.salvar(produto);
    }

    /**
     * Remover do estoque
     */
    public void removerEstoque(Long id, Integer quantidade) {
        Produto produto = buscarPorId(id);

        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser positiva");
        }

        int novaQuantidade = produto.getQuantidade() - quantidade;
        if (novaQuantidade < 0) {
            throw new IllegalArgumentException("Estoque insuficiente");
        }

        produto.setQuantidade(novaQuantidade);
        produtoRepository.salvar(produto);
    }

    /**
     * Contar total de produtos
     */
    public Long contarTodos() {
        return produtoRepository.contarTodos();
    }
}