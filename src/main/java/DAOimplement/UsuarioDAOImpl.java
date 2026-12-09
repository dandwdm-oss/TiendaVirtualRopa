package DAOimplement;

import DAO.UsuarioDAO;
import Modelo.Usuario;
import Utilidades.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class UsuarioDAOImpl implements UsuarioDAO {

    @Override
    public Usuario guardar(Usuario u) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                session.persist(u);
                transaction.commit();

                return u;

            } catch (RuntimeException e) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw e;
            }
        }
    }

    @Override
    public Usuario buscarId(Integer id) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.find(Usuario.class, id);
        }
    }

    @Override
    public Usuario buscarEmail(String email) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                            "FROM Usuario WHERE email = :email", Usuario.class)
                    .setParameter("email", email)
                    .uniqueResult();
        }
    }

    @Override
    public Usuario actualizar(Usuario u) {

        if (u.getId() == null) {
            throw new IllegalArgumentException("El usuario debe tener un ID");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                Usuario usuarioActualizado = session.merge(u);

                transaction.commit();

                return usuarioActualizado;

            } catch (RuntimeException e) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw e;
            }
        }
    }
}
