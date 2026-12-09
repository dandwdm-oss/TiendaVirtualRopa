package DAO;

import Modelo.Pedido;
import Modelo.Usuario;

import java.time.Instant;
import java.util.List;

public interface CategoriaDAO {
    List<Modelo.Categoria> listar();
    Modelo.Categoria buscarPorId(Integer id);
    Modelo.Categoria guardar(Modelo.Categoria categoria);
    void actualizar(Modelo.Categoria categoria);
    void eliminar(Integer id);
}