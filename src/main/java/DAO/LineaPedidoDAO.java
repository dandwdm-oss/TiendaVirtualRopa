package DAO;

import java.util.List;

import Modelo.LineaPedido;
import Modelo.Pedido;
import Modelo.Producto;

public interface LineaPedidoDAO {
    List<LineaPedido> buscarPedido(Pedido pedido);
    List<LineaPedido> buscarProducto(Producto producto);
    LineaPedido buscarPorId(Integer id);
    LineaPedido guardar(LineaPedido lineaPedido);
    void actualizar(LineaPedido lineaPedido);
    void eliminar(Integer id);
}
