package DAO;

import java.util.List;
import java.util.Optional;

import Modelo.Categoria;
import Modelo.Producto;

public interface ProductoDAO {

    void guardar(Producto p);
    void borrar(Integer id);
    boolean bajarStock(Integer id, int cantidad);
    List<Producto> buscarCategoria(Categoria categoria);
    List<Producto> buscarNombre(String nombre);
    List<Producto> buscarPrecioEntre(double min, double max);
    Optional<Producto> buscarID(int id);
      List<Producto> encontrarTodos(int offset, int limit);
    long contarTodos();

}
