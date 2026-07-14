package com.tp.jpa.repository;


import com.tp.jpa.model.Base;
import com.tp.jpa.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

// recibe un generico <T> (ej. categoria o producto)
public abstract class BaseRepository<T extends Base> {
    private final Class<T> entityClass;

    // recibe la clase por constructor
    public BaseRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    // --- OPERACIONES CRUD ---

    // 1. GUARDAR (persiste si es nuevo o actualiza usando merge)
    public T guardar(T entity) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();

            if (entity.getId() == null) {
                em.persist(entity); // alta, el ID lo asigna la BD
            } else {
                entity = em.merge(entity); // actualizacion
            }

            em.getTransaction().commit();
            return entity;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // si hay un error, deshace los cambios
            }
            throw e;
        } finally {
            em.close(); // siempre se cierra en el finally
        }
    }

    // 2. BUSCAR POR ID (retorna Optional)
    public Optional<T> buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            T entity = em.find(entityClass, id);
            return Optional.ofNullable(entity); // devuelve el resultado (puede ser nulo) en un Optional
        } finally {
            em.close();
        }
    }

    // 3. LISTAR ACTIVOS (filtra los que no estan eliminados)
    public List<T> listarActivos() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            // consulta JPQL dinamica segun la entidad que lo llame
            String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e WHERE e.eliminado = false";
            return em.createQuery(jpql, entityClass).getResultList();
        } finally {
            em.close();
        }
    }

    // 4. ELIMINAR LOGICO
    public boolean eliminarLogico(Long id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            // Primero busca por ID
            T entity = em.find(entityClass, id);

            if (entity == null) {
                return false; // no encontro el registro
            }

            // Si existe, inicia la transaccion
            em.getTransaction().begin();
            entity.setEliminado(true); // T extends Base
            em.merge(entity);
            em.getTransaction().commit();
            return true; // encontro y elimino logicamente

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
