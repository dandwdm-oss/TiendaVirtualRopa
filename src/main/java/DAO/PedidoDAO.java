package DAO;

import java.time.Instant;
import java.util.List;

import Modelo.Pedido;
import Modelo.Usuario;

public interface PedidoDAO {
    List<Pedido> buscarUsuario(Usuario usuario);
    List<Pedido> buscarEstado(String estado);
    List<Pedido> buscarFechaEntre(Instant desde, Instant hasta);
    Pedido guardar(Pedido pedido);
    void actualizar(Pedido pedido);
}
