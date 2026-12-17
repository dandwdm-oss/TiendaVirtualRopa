package DAOimplement;


import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.Transaction;

import DAO.PedidoDAO;
import Modelo.Pedido;
import Modelo.Usuario;
import Utilidades.HibernateUtil;

public class PedidoDAOImpl implements PedidoDAO{
    
    @Override
       public List<Pedido> buscarUsuario(Usuario u) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Pedido p WHERE p.idUsuario = :u ORDER BY p.fecha DESC", Pedido.class)
                    .setParameter("u", u)
                    .list();
        }
    }

    @Override
        public List<Pedido> buscarEstado(String estado) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Pedido p WHERE p.estado = :e ORDER BY p.fecha DESC", Pedido.class)
                    .setParameter("e", estado)
                    .list();
        }
    }

    @Override
       public List<Pedido> buscarFechaEntre(Instant desde, Instant hasta) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Pedido p WHERE p.fecha BETWEEN :d AND :h ORDER BY p.fecha DESC", Pedido.class)
                    .setParameter("d", desde)
                    .setParameter("h", hasta)
                    .list();
        }
    }


    @Override
    public void guardar(Pedido pedido) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.persist(pedido);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    @Override
       public void actualizar(Pedido pedido) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.merge(pedido);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }


    @Override
     public Optional<Pedido> buscarID(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.find(Pedido.class, id));
        }
    }


}
