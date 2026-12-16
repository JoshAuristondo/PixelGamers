package com.service;

import com.conexion.ConexionBD;
import com.dao.IProductoPedidoDAO;
import com.dao.PersistenciaException;
import com.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ImpDAOProductoPedidoMySQL implements IProductoPedidoDAO {
    @Override
    public List<ProductoPedido> buscarYFiltrar(String textoBusqueda, String tipoFiltro) throws PersistenciaException {
        List<ProductoPedido> lista = new ArrayList<>();
        List<String> parametros = new ArrayList<>();

        String sql = "SELECT id, tipo, nombre, precio_base, plataforma, estado, " +
                "formato, clasificacion_edad, capacidad, control_adicional, " +
                "tipo_conexion, meses_garantia, " +
                "rut, nombre_completo, telefono, correo " +
                "FROM producto_pedido " +
                "JOIN cliente ON producto_pedido.cliente_rut = cliente.rut " +
                "WHERE 1 = 1";//revisar esto

        if (textoBusqueda != null && !textoBusqueda.isBlank())
        {
            sql += " AND (nombre LIKE ? OR id LIKE ?)";
            String patron = "%" + textoBusqueda.trim() + "%";
            parametros.add(patron);
            parametros.add(patron);
        }

        if (tipoFiltro != null && !tipoFiltro.isBlank() && !tipoFiltro.equals("Todos"))
        {
            sql += " AND tipo = ?";
            parametros.add(tipoFiltro);
        }

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            for (int i = 0; i < parametros.size(); i++)
            {
                ps.setString(i + 1, parametros.get(i));
            }

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    String id = rs.getString("id");
                    String tipo = rs.getString("tipo");
                    String nombre = rs.getString("nombre");
                    int precioBase = rs.getInt("precio_base");
                    String plataforma = rs.getString("plataforma");
                    String estado = rs.getString("estado");

                    Cliente cliente = new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono"),
                            rs.getString("correo"));

                    ProductoPedido producto;
                    if (tipo.equals("Videojuego"))
                    {
                        String formato = rs.getString("formato");
                        char clasificacion = rs.getString("clasificacion_edad").charAt(0);
                        producto = new Videojuego(nombre, precioBase, plataforma, cliente, formato, clasificacion);
                    }
                    else if (tipo.equals("Consola"))
                    {
                        int capacidad = rs.getInt("capacidad");
                        boolean controlAdicional = rs.getBoolean("control_adicional");
                        producto = new Consola(nombre, precioBase, plataforma, cliente, capacidad, controlAdicional);
                    }
                    else if (tipo.equals("Periferico"))
                    {
                        String tipoConexion = rs.getString("tipo_conexion");
                        int mesesGarantia = rs.getInt("meses_garantia");
                        producto = new Periferico(nombre, precioBase, plataforma, cliente, tipoConexion, mesesGarantia);
                    }
                    else
                    {
                        throw new PersistenciaException("Tipo de producto no valido: " + tipo);
                    }

                    producto.setId(id);
                    producto.cargarEstadoDesdeBD(Estado.valueOf(estado));
                    lista.add(producto);
                }
            }
        } catch (SQLException ex)
        {
            throw new PersistenciaException("Error al buscar productos: " + ex.getMessage(), ex);
        } catch (IllegalArgumentException ex)
        {
            throw new PersistenciaException("Dato inválido en la base de datos: " + ex.getMessage(), ex);
        }
        return lista;
    }

    @Override
    public void insertar(ProductoPedido entidad) throws PersistenciaException {
        if(entidad instanceof Videojuego)
        {
            String sql = "INSERT INTO producto_pedido  (id,tipo,nombre,precio_base,plataforma,estado,cliente_rut,formato,clasificacion_edad) " +
                    "VALUES(?,?,?,?,?,?,?,?,?)";

            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, entidad.getId());
                ps.setString(2, entidad.getTipo());
                ps.setString(3, entidad.getNombre());
                ps.setInt(4, entidad.getPrecioBase());
                ps.setString(5, entidad.getPlataforma());
                ps.setInt(6,1);
                ps.setString(7,entidad.getCliente().getRut());
                ps.setString(8,((Videojuego) entidad).getFormato());
                ps.setString(9, Character.toString(((Videojuego) entidad).getClasificacionEdad()));

                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al insertar videojuego " + ex.getMessage());
            }
        }
        else if(entidad instanceof Consola)
        {
            String sql = "INSERT INTO producto_pedido  (id,tipo,nombre,precio_base,plataforma,estado,cliente_rut,capacidad,control_adicional) " +
                    "VALUES(?,?,?,?,?,?,?,?,?)";

            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, entidad.getId());
                ps.setString(2, entidad.getTipo());
                ps.setString(3, entidad.getNombre());
                ps.setInt(4, entidad.getPrecioBase());
                ps.setString(5, entidad.getPlataforma());
                ps.setInt(6,1);
                ps.setString(7,entidad.getCliente().getRut());
                ps.setInt(8,((Consola) entidad).getCapacidad());
                ps.setBoolean(9,((Consola) entidad).isControlAdicional());

                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al insertar la consola" + ex.getMessage());
            }
        }
        else if(entidad instanceof Periferico)
        {
            String sql = "INSERT INTO producto_pedido  (id,tipo,nombre,precio_base,plataforma,estado,cliente_rut,tipo_conexion,meses_garantia) " +
                    "VALUES(?,?,?,?,?,?,?,?,?)";

            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, entidad.getId());
                ps.setString(2, entidad.getTipo());
                ps.setString(3, entidad.getNombre());
                ps.setInt(4, entidad.getPrecioBase());
                ps.setString(5, entidad.getPlataforma());
                ps.setInt(6,1);
                ps.setString(7,entidad.getCliente().getRut());
                ps.setString(8,((Periferico) entidad).getTipoConexion());
                ps.setInt(9,((Periferico) entidad).getMesesGarantiaExtendida());

                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al insertar el periferico" + ex.getMessage());
            }
        }

    }

    @Override
    public void actualizar(ProductoPedido entidad) throws PersistenciaException {
        if(entidad instanceof Videojuego)
        {
            String sql = "UPDATE producto_pedido SET tipo = ?,nombre = ?,precio_base = ?,plataforma = ?, estado = ?,formato = ?,clasificacion_edad = ?" +
                    "WHERE id = ?";

            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, entidad.getTipo());
                ps.setString(2, entidad.getNombre());
                ps.setInt(3, entidad.getPrecioBase());
                ps.setString(4, entidad.getPlataforma());
                ps.setInt(5, entidad.getEstadoActual().getId());
                ps.setString(6, ((Videojuego) entidad).getFormato());
                ps.setString(7,Character.toString(((Videojuego) entidad).getClasificacionEdad()));
                ps.setString(8,entidad.getId());
                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al actualizar el videojuego " + ex.getMessage());
            }
        }
        else if(entidad instanceof Consola)
        {
            String sql = "UPDATE producto_pedido SET tipo = ?,nombre = ?,precio_base = ?,plataforma = ?, estado = ?,capacidad = ?,control_adicional = ?" +
                    "WHERE id = ?";

            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, entidad.getTipo());
                ps.setString(2, entidad.getNombre());
                ps.setInt(3, entidad.getPrecioBase());
                ps.setString(4, entidad.getPlataforma());
                ps.setInt(5, entidad.getEstadoActual().getId());
                ps.setInt(6, ((Consola) entidad).getCapacidad());
                ps.setBoolean(7,((Consola) entidad).isControlAdicional());
                ps.setString(8,entidad.getId());
                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al actualizar la consola " + ex.getMessage());
            }
        }
        else if(entidad instanceof Periferico)
        {
            String sql = "UPDATE producto_pedido SET tipo = ?,nombre = ?,precio_base = ?,plataforma = ?, estado = ?,tipo_conexion = ?,meses_garantia = ?" +
                    "WHERE id = ?";

            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, entidad.getTipo());
                ps.setString(2, entidad.getNombre());
                ps.setInt(3, entidad.getPrecioBase());
                ps.setString(4, entidad.getPlataforma());
                ps.setInt(5, entidad.getEstadoActual().getId());
                ps.setString(6, ((Periferico) entidad).getTipoConexion());
                ps.setInt(7,((Periferico) entidad).getMesesGarantiaExtendida());
                ps.setString(8,entidad.getId());
                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al actualizar el periferico " + ex.getMessage());
            }
        }

    }

    public void actualizarEstado(String id, Estado nuevoEstado) throws PersistenciaException {
        String sql = "UPDATE producto_pedido SET estado = ? WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.name());
            ps.setString(2, id);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un producto con id " + id);
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al actualizar el estado: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(String s) throws PersistenciaException {
        String sql = "DELETE FROM producto_pedido WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un producto con id =  " + s);
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al eliminar el producto " + ex.getMessage());
        }
    }

    @Override
    public Optional<ProductoPedido> buscarPorId(String idBuscado) throws PersistenciaException {
        String sql = "SELECT id, tipo, nombre, precio_base, plataforma, estado, " +
                "formato, clasificacion_edad, capacidad, control_adicional, " +
                "tipo_conexion, meses_garantia, " +
                "rut, nombre_completo, telefono, correo " +
                "FROM producto_pedido " +
                "JOIN cliente ON producto_pedido.cliente_rut = cliente.rut";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, idBuscado.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    String id = rs.getString("id");
                    String tipo = rs.getString("tipo");
                    String nombre = rs.getString("nombre");
                    int precioBase = rs.getInt("precio_base");
                    String plataforma = rs.getString("plataforma");
                    String estado = rs.getString("estado");

                    Cliente cliente = new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono"),
                            rs.getString("correo"));

                    ProductoPedido producto;
                    if (tipo.equals("Videojuego"))
                    {
                        String formato = rs.getString("formato");
                        char clasificacion = rs.getString("clasificacion_edad").charAt(0);
                        producto = new Videojuego(nombre, precioBase, plataforma, cliente, formato, clasificacion);
                    }
                    else if (tipo.equals("Consola"))
                    {
                        int capacidad = rs.getInt("capacidad");
                        boolean controlAdicional = rs.getBoolean("control_adicional");
                        producto = new Consola(nombre, precioBase, plataforma, cliente, capacidad, controlAdicional);
                    }
                    else if (tipo.equals("Periferico"))
                    {
                        String tipoConexion = rs.getString("tipo_conexion");
                        int mesesGarantia = rs.getInt("meses_garantia");
                        producto = new Periferico(nombre, precioBase, plataforma, cliente, tipoConexion, mesesGarantia);
                    }
                    else
                    {
                        throw new PersistenciaException("Tipo de producto no valido: " + tipo);
                    }

                    producto.setId(id);
                    producto.cargarEstadoDesdeBD(Estado.valueOf(estado));

                    return Optional.of(producto);
                }
            }
        } catch (SQLException ex)
        {
            throw new PersistenciaException("Error al buscar producto: " + ex.getMessage(), ex);
        } catch (IllegalArgumentException ex)
        {
            throw new PersistenciaException("Dato inválido en la base de datos: " + ex.getMessage(), ex);
        }
        return Optional.empty();
    }

    @Override
    public List<ProductoPedido> listarTodos() throws PersistenciaException {
        List<ProductoPedido> lista = new ArrayList<>();
        String sql = "SELECT id, tipo, nombre, precio_base, plataforma, estado, " +
                "formato, clasificacion_edad, capacidad, control_adicional, " +
                "tipo_conexion, meses_garantia, " +
                "rut, nombre_completo, telefono, correo " +
                "FROM producto_pedido " +
                "JOIN cliente ON producto_pedido.cliente_rut = cliente.rut";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ResultSet rs=ps.executeQuery();

            while(rs.next())
            {
                String id = rs.getString("id");
                String tipo = rs.getString("tipo");
                String nombre = rs.getString("nombre");
                int precioBase = rs.getInt("precio_base");
                String plataforma = rs.getString("plataforma");
                String estado = rs.getString("estado");

                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo"));

                ProductoPedido producto;
                if(tipo.equals("Videojuego"))
                {
                    String formato = rs.getString("formato");
                    char clasificacion = rs.getString("clasificacion_edad").charAt(0);
                    producto = new Videojuego(nombre, precioBase, plataforma, cliente, formato, clasificacion);
                }
                else if(tipo.equals("Consola"))
                {
                    int capacidad = rs.getInt("capacidad");
                    boolean control_adicional = rs.getBoolean("control_adicional");
                    producto = new Consola(nombre, precioBase, plataforma, cliente,capacidad ,control_adicional);
                }
                else if(tipo.equals("Periferico"))
                {
                    String tipoConexion = rs.getString("tipo_conexion");
                    int mesesGarantia = rs.getInt("meses_garantia");
                    producto = new Periferico(nombre, precioBase, plataforma, cliente,tipoConexion,mesesGarantia);
                }
                else
                {
                    throw new PersistenciaException("Tipo de producto no valido ");
                }
                producto.setId(id);
                producto.cargarEstadoDesdeBD(Estado.valueOf(estado));
                lista.add(producto);
            }
        }catch(SQLException ex)
        {
            throw new PersistenciaException("Error al listar productos: " + ex.getMessage());
        }
        return  lista;
    }

    @Override
    public boolean existe(String id) throws PersistenciaException {
        String sql = "SELECT 1 FROM producto_pedido WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, id.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        } catch (SQLException ex)
        {
            throw new PersistenciaException("Error al verificar producto: " + ex.getMessage(), ex);
        }
    }
}
