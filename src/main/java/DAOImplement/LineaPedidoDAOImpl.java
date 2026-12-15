package DAOimplement;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import DAO.LineaPedidoDAO;
import Modelo.LineaPedido;
import Modelo.Pedido;
import Modelo.Producto;
import Utilidades.HibernateUtil;

public class LineaPedidoDAOImpl implements LineaPedidoDAO {

    @Override
    public List<LineaPedido> buscarPedido(Pedido pedido) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                            "FROM LineaPedido WHERE idPedido = :pedido ORDER BY id", LineaPedido.class)
                    .setParameter("pedido", pedido)
                    .list();
        }
    }

    @Override
    public List<LineaPedido> buscarProducto(Producto producto) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                            "FROM LineaPedido WHERE idProducto = :producto ORDER BY id", LineaPedido.class)
                    .setParameter("producto", producto)
                    .list();
        }
    }

    @Override
    public LineaPedido buscarPorId(Integer id) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.find(LineaPedido.class, id);
        }
    }

    @Override
    public LineaPedido guardar(LineaPedido lineaPedido) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                session.persist(lineaPedido);
                transaction.commit();

                return lineaPedido;

            } catch (RuntimeException e) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw e;
            }
        }
    }

    @Override
    public void actualizar(LineaPedido lineaPedido) {

        if (lineaPedido.getId() == null) {
            throw new IllegalArgumentException("La línea de pedido debe tener un ID");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                session.merge(lineaPedido);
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
                LineaPedido lineaPedido = session.find(LineaPedido.class, id);

                // si existe la borra
                if (lineaPedido != null) {
                    session.remove(lineaPedido);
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