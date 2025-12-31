package com.exemplo.controller;

import com.exemplo.entity.Produto;
import com.exemplo.service.ProdutoService;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Named
@ViewScoped
public class ProdutoController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private ProdutoService produtoService;

    private Produto produto;
    private List<Produto> produtos;
    private String termoBusca;

    @PostConstruct
    public void init() {
        limpar();
        carregarProdutos();
    }

    /**
     * Carregar lista de produtos
     */
    public void carregarProdutos() {
        try {
            produtos = produtoService.listarTodos();
        } catch (Exception e) {
            addErrorMessage("Erro ao carregar produtos: " + e.getMessage());
        }
    }

    /**
     * Salvar produto
     */
    public void salvar() {
        try {
            produtoService.salvar(produto);
            addSuccessMessage("Produto salvo com sucesso!");
            limpar();
            carregarProdutos();
        } catch (IllegalArgumentException e) {
            addErrorMessage(e.getMessage());
        } catch (Exception e) {
            addErrorMessage("Erro ao salvar produto: " + e.getMessage());
        }
    }

    /**
     * Editar produto
     */
    public void editar(Produto produto) {
        this.produto = produto;
    }

    /**
     * Excluir produto
     */
    public void excluir(Produto produto) {
        try {
            produtoService.excluir(produto.getId());
            addSuccessMessage("Produto excluído com sucesso!");
            carregarProdutos();
        } catch (Exception e) {
            addErrorMessage("Erro ao excluir produto: " + e.getMessage());
        }
    }

    /**
     * Inativar produto
     */
    public void inativar(Produto produto) {
        try {
            produtoService.inativar(produto.getId());
            addSuccessMessage("Produto inativado com sucesso!");
            carregarProdutos();
        } catch (Exception e) {
            addErrorMessage("Erro ao inativar produto: " + e.getMessage());
        }
    }

    /**
     * Buscar produtos por nome
     */
    public void buscar() {
        try {
            if (termoBusca == null || termoBusca.trim().isEmpty()) {
                carregarProdutos();
            } else {
                produtos = produtoService.buscarPorNome(termoBusca);
                if (produtos.isEmpty()) {
                    addWarnMessage("Nenhum produto encontrado com o termo: " + termoBusca);
                }
            }
        } catch (Exception e) {
            addErrorMessage("Erro ao buscar produtos: " + e.getMessage());
        }
    }

    /**
     * Limpar filtros e recarregar todos
     */
    public void limparFiltro() {
        termoBusca = null;
        carregarProdutos();
    }

    /**
     * Limpar formulário
     */
    public void limpar() {
        produto = new Produto();
        produto.setAtivo(true);
        produto.setQuantidade(0);
        produto.setPreco(BigDecimal.ZERO);
    }

    /**
     * Cancelar edição
     */
    public void cancelar() {
        limpar();
    }

    // Métodos auxiliares para mensagens
    private void addSuccessMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", message));
    }

    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", message));
    }

    private void addWarnMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", message));
    }

    // Getters e Setters
    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public List<Produto> getProdutos() {
        return produtos;
    }

    public void setProdutos(List<Produto> produtos) {
        this.produtos = produtos;
    }

    public String getTermoBusca() {
        return termoBusca;
    }

    public void setTermoBusca(String termoBusca) {
        this.termoBusca = termoBusca;
    }

    public Long getTotalProdutos() {
        return produtos != null ? (long) produtos.size() : 0L;
    }
}