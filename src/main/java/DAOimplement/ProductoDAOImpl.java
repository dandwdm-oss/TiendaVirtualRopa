package DAOimplement;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import org.hibernate.Transaction;

import DAO.ProductoDAO;
import Modelo.Categoria;
import Modelo.Producto;
import Utilidades.HibernateUtil;

public class ProductoDAOImpl implements ProductoDAO {

    

    @Override
     public void guardar(Producto p) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.persist(p);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    @Override
      public void borrar(Integer id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Producto p = session.find(Producto.class, id);
                if (p != null) session.remove(p);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    @Override
    public boolean bajarStock(Integer id, int cantidad) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                int updated = session
                        .createMutationQuery(
                                "UPDATE Producto p SET p.stock = p.stock - :c WHERE p.id = :id AND p.stock >= :c")
                        .setParameter("c", cantidad)
                        .setParameter("id", id)
                        .executeUpdate();
                tx.commit();
                return updated > 0;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    @Override
       public List<Producto> buscarCategoria(Categoria c) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Producto p WHERE p.categoria = :c ORDER BY p.nombre", Producto.class)
                    .setParameter("c", c)
                    .list();
        }
    }

    @Override
    public List<Producto> buscarNombre(String nombre) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Producto p WHERE LOWER(p.nombre) LIKE LOWER(:n) ORDER BY p.nombre", Producto.class)
                    .setParameter("n", "%" + nombre + "%")
                    .list();
        }
    }
    @Override
     public List<Producto> buscarPrecioEntre(double min, double max) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Producto p WHERE p.precio BETWEEN :min AND :max ORDER BY p.precio", Producto.class)
                    .setParameter("min", BigDecimal.valueOf(min))
                    .setParameter("max", BigDecimal.valueOf(max))
                    .list();
        }
    }

    @Override
      public Optional<Producto> buscarID(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.find(Producto.class, id));
        }
    }

    @Override
    public List<Producto> encontrarTodos(int offset, int limit) {
         try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Producto p ORDER BY p.nombre", Producto.class)
                    .setFirstResult(offset)          // 1. Posición inicial
                    .setMaxResults(limit)            // 2. Cantidad de registros a devolver
                    .list();
                }
                    
    }
    //contar todos sin filtro
    @Override
    public long contarTodos() {
         try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                    "SELECT COUNT(p) FROM Producto p", Long.class).uniqueResult();
            return count != null ? count : 0L;
    }
    }

}
