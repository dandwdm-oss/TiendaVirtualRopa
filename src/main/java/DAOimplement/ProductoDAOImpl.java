package DAOimplement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.hibernate.Session;

import DAO.ProductoDAO;
import Modelo.Categoria;
import Modelo.Producto;
import Utilidades.HibernateUtil;

public class ProductoDAOImpl implements ProductoDAO {

    private Session sesion = (Session) HibernateUtil.getSessionFactory();



    @Override
    public String guardar(Producto p) {
        // TODO Auto-generated method stub
      //  String sql = "INSERT INTO producto (nombre, descripcion, precio, stock, imagen , categoria) VALUES (?, ?, ?, ?, ?, ?)";
        try  {
          
            sesion.beginTransaction();
            sesion.persist(p);
            sesion.getTransaction().commit();
            sesion.close();
            }
        catch(Exception e){
            e.printStackTrace();
        }
        return "Producto añadido ";
    }



    @Override
    public void borrar(Integer id) {

    }


    @Override
    public boolean bajarStock(Integer id, int cantidad) {

       int update =  sesion.createMutationQuery("UPDATE Producto p SET p.stock = p.stock - :c WHERE p.id = :id AND p.stock >= :c")
           .setParameter("c", cantidad)
           .setParameter("id", id)
           .executeUpdate(); 
          
      return  update > 0;
    }

    @Override
    public List<Producto> buscarCategoria(Categoria categoria) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'buscarCategoria'");
    }

    @Override
    public List<Producto> buscarNombre(String nombre) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'buscarNombre'");
    }

    @Override
    public List<Producto> buscarPrecioEntre(double min, double max) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'buscarPrecioEntre'");
    }




}
