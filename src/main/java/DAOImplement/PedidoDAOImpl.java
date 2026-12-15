package DAOImplement;


import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.hibernate.Session;
import DAO.PedidoDAO;
import Modelo.Pedido;
import Modelo.Usuario;
import Utilidades.HibernateUtil;

public class PedidoDAOImpl implements PedidoDAO{
        private Session sesion = (Session) HibernateUtil.getSessionFactory();

    @Override
    public List<Pedido> buscarUsuario(Usuario u) {
        
       return sesion.createQuery("from pedido  where id_usuario = :u and activo = true order by id", Pedido.class)
                .setParameter("u", u).list();
    }

    @Override
    public List<Pedido> buscarEstado(String estado) {
      return sesion.createQuery("from pedido where estado = :e order by fecha desc ", Pedido.class).setParameter("e",estado).list();
    }

    @Override
    public List<Pedido> buscarFechaEntre(Instant desde, Instant hasta) {
        return sesion.createQuery("from pedido where fecha between :d and :h order by fecha desc", Pedido.class)
                 .setParameter("d", desde).setParameter("h", hasta).list();
    }

    @Override
    public String guardar(Pedido pedido) {
       try {

            sesion.beginTransaction();
            sesion.persist(pedido);
            sesion.getTransaction().commit();
            sesion.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Pedido añadido ";
    }

    @Override
    public String actualizar(Pedido pedido) {
        sesion.merge(pedido);
        return "Pedido Actualizado";
    }

    @Override
    public Optional<Pedido> buscarID(int id) {
        
        return Optional.ofNullable(sesion.find(Pedido.class, id));
    }

}
