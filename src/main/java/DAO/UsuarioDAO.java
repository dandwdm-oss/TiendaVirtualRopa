package DAO;

import Modelo.Usuario;

public interface UsuarioDAO {

    Usuario guardar(Usuario u);
    Usuario buscarId(Integer id);
    Usuario buscarEmail(String email);
    Usuario actualizar(Usuario u);

}