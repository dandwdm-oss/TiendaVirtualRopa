package DAO;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import Modelo.Pedido;
import Modelo.Producto;
import Modelo.Usuario;

public interface PedidoDAO {
    Optional<Pedido> buscarID(int id);
    List<Pedido> buscarUsuario(Usuario usuario);
    List<Pedido> buscarEstado(String estado);
    List<Pedido> buscarFechaEntre(Instant desde, Instant hasta);
    String guardar(Pedido pedido);
    void actualizar(Pedido pedido);
}
