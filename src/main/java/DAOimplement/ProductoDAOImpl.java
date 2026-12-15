package DAOimplement;

import java.math.BigDecimal;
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

        try {

            sesion.beginTransaction();
            sesion.persist(p);
            sesion.getTransaction().commit();
            sesion.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Producto añadido ";
    }

    @Override
    public void borrar(Integer id) {
        // busca el producto
        Producto p = sesion.find(Producto.class, id);
        // si existe lo borra
        if (p != null) {
            sesion.remove(p);
        }
        

    }

    @Override
    public boolean bajarStock(Integer id, int cantidad) {

        int update = sesion
                .createMutationQuery("UPDATE producto p SET p.stock = p.stock - :c WHERE p.id = :id AND p.stock >= :c")
                .setParameter("c", cantidad)
                .setParameter("id", id)
                .executeUpdate();

        return update > 0;
    }

    @Override
    public List<Producto> buscarCategoria(Categoria c) {

        // return lista filtrada por la categoria
        return sesion
                .createQuery("from producto where categoria = :c and activo = true order by nombre", Producto.class)
                .setParameter("c", c).list();

    }

    @Override
    public List<Producto> buscarNombre(String nombre) {
        return sesion
                .createQuery("from producto where lower(nombre) like lower(:n) and activo = true order by nombre",
                        Producto.class)
                .setParameter("n", "%" + nombre + "%").list();
    }

    @Override
    public List<Producto> buscarPrecioEntre(double min, double max) {

        return sesion.createQuery("from producto where precio between :min and :max and activo = true order by precio",
                        Producto.class).setParameter("min", BigDecimal.valueOf(min))
                        .setParameter("max", BigDecimal.valueOf(max)).list();
    }

}
