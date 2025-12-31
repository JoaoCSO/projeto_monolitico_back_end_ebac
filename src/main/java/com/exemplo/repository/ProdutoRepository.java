package com.exemplo.repository;

import com.exemplo.entity.Produto;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.io.Serializable;
import java.util.List;

@Stateless
public class ProdutoRepository implements Serializable {

    private static final long serialVersionUID = 1L;

    @PersistenceContext(unitName = "ProjetoJSFPU")
    private EntityManager em;

    /**
     * Salvar ou atualizar produto
     */
    public Produto salvar(Produto produto) {
        if (produto.getId() == null) {
            em.persist(produto);
            return produto;
        } else {
            return em.merge(produto);
        }
    }

    /**
     * Buscar produto por ID
     */
    public Produto buscarPorId(Long id) {
        return em.find(Produto.class, id);
    }

    /**
     * Listar todos os produtos
     */
    public List<Produto> listarTodos() {
        TypedQuery<Produto> query = em.createQuery(
                "SELECT p FROM Produto p ORDER BY p.nome", Produto.class);
        return query.getResultList();
    }

    /**
     * Listar apenas produtos ativos
     */
    public List<Produto> listarAtivos() {
        TypedQuery<Produto> query = em.createQuery(
                "SELECT p FROM Produto p WHERE p.ativo = true ORDER BY p.nome",
                Produto.class);
        return query.getResultList();
    }

    /**
     * Buscar produtos por nome (like)
     */
    public List<Produto> buscarPorNome(String nome) {
        TypedQuery<Produto> query = em.createQuery(
                "SELECT p FROM Produto p WHERE LOWER(p.nome) LIKE LOWER(:nome) ORDER BY p.nome",
                Produto.class);
        query.setParameter("nome", "%" + nome + "%");
        return query.getResultList();
    }

    /**
     * Excluir produto (fisicamente)
     */
    public void excluir(Long id) {
        Produto produto = buscarPorId(id);
        if (produto != null) {
            em.remove(produto);
        }
    }

    /**
     * Inativar produto (exclusão lógica)
     */
    public void inativar(Long id) {
        Produto produto = buscarPorId(id);
        if (produto != null) {
            produto.setAtivo(false);
            em.merge(produto);
        }
    }

    /**
     * Contar total de produtos
     */
    public Long contarTodos() {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(p) FROM Produto p", Long.class);
        return query.getSingleResult();
    }

    /**
     * Verificar se produto existe por nome
     */
    public boolean existePorNome(String nome) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(p) FROM Produto p WHERE LOWER(p.nome) = LOWER(:nome)",
                Long.class);
        query.setParameter("nome", nome);
        return query.getSingleResult() > 0;
    }
}