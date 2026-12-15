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
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'buscarEstado'");
    }

    @Override
    public List<Pedido> buscarFechaEntre(Instant desde, Instant hasta) {
        return sesion.createQuery("from Pedido where fecha between :d and :h order by fecha desc", Pedido.class)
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
    public void actualizar(Pedido pedido) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'actualizar'");
    }

    @Override
    public Optional<Pedido> buscarID(int id) {
        
        return Optional.ofNullable(sesion.find(Pedido.class, id));
    }

}
