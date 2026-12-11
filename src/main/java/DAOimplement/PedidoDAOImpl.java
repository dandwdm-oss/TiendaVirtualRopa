package DAOimplement;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.hibernate.Session;

import DAO.PedidoDAO;
import Modelo.Pedido;
import Modelo.Producto;
import Modelo.Usuario;
import Utilidades.HibernateUtil;

public class PedidoDAOImpl implements PedidoDAO{
        private Session sesion = (Session) HibernateUtil.getSessionFactory();

    @Override
    public List<Pedido> buscarUsuario(Usuario usuario) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'buscarUsuario'");
    }

    @Override
    public List<Pedido> buscarEstado(String estado) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'buscarEstado'");
    }

    @Override
    public List<Pedido> buscarFechaEntre(Instant desde, Instant hasta) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'buscarFechaEntre'");
    }

    @Override
    public String guardar(Pedido pedido) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'guardar'");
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
