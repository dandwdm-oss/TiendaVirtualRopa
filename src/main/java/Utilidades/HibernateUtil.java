package Utilidades;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import Modelo.Categoria;
import Modelo.LineaPedido;
import Modelo.Pedido;
import Modelo.Producto;
import Modelo.Usuario;

public class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = crearSessionFactory();


    private HibernateUtil() {
    }

    private static SessionFactory crearSessionFactory() {

        Configuration cfg = new Configuration();

        // conexion
        cfg.setProperty("hibernate.connection.driver_class", "org.mariadb.jdbc.Driver");
        cfg.setProperty("hibernate.connection.url", "jdbc:mariadb://localhost:3306/tienda_virtual");
        cfg.setProperty("hibernate.connection.username", "alumno");
        cfg.setProperty("hibernate.connection.password", "alumno");
        cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.MariaDBDialect");

        cfg.setProperty("hibernate.show_sql", "true");
        cfg.setProperty("hibernate.format_sql", "true");
        cfg.setProperty("hibernate.hbm2ddl.auto", "update");

        // entidades con anotaciones
        cfg.addAnnotatedClass(Usuario.class);
        cfg.addAnnotatedClass(Categoria.class);
        cfg.addAnnotatedClass(Producto.class);
        cfg.addAnnotatedClass(Pedido.class);
        cfg.addAnnotatedClass(LineaPedido.class);

        return cfg.buildSessionFactory();
    }

    public static SessionFactory getSessionFactory(){
        return SESSION_FACTORY;
    }

    public static void cerrar(){
        SESSION_FACTORY.close();
    }
}