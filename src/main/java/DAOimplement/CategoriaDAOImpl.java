package DAOImplement;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import DAO.CategoriaDAO;
import Modelo.Categoria;
import Utilidades.HibernateUtil;

public class CategoriaDAOImpl implements CategoriaDAO {

    @Override
    public List<Categoria> listar() {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                            "FROM Categoria ORDER BY nombre", Categoria.class)
                    .list();
        }
    }

    @Override
    public Categoria buscarPorId(Integer id) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.find(Categoria.class, id);
        }
    }

    @Override
    public Categoria guardar(Categoria categoria) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                session.persist(categoria);
                transaction.commit();

                return categoria;

            } catch (RuntimeException e) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw e;
            }
        }
    }

    @Override
    public void actualizar(Categoria categoria) {

        if (categoria.getId() == null) {
            throw new IllegalArgumentException("La categoría debe tener un ID");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                session.merge(categoria);
                transaction.commit();

            } catch (RuntimeException e) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw e;
            }
        }
    }

    @Override
    public void eliminar(Integer id) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                Categoria categoria = session.find(Categoria.class, id);

                // si existe la borra
                if (categoria != null) {
                    session.remove(categoria);
                }

                transaction.commit();

            } catch (RuntimeException e) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw e;
            }
        }
    }
}