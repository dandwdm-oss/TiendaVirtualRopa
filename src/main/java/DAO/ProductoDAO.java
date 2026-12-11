package DAO;

import java.util.List;

import Modelo.Categoria;
import Modelo.Producto;

public interface ProductoDAO {

    String guardar(Producto p);
    void borrar(Integer id);
    boolean bajarStock(Integer id, int cantidad);
    List<Producto> buscarCategoria(Categoria categoria);
    List<Producto> buscarNombre(String nombre);
    List<Producto> buscarPrecioEntre(double min, double max);
  

}
