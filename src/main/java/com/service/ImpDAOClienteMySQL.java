package com.service;
import com.conexion.ConexionBD;
import com.dao.IClienteDAO;
import com.dao.PersistenciaException;
import com.model.Cliente;
import com.model.Estado;
import com.model.ProductoPedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ImpDAOClienteMySQL implements IClienteDAO
{
    @Override
    public void insertar(Cliente entidad) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut,nombre_completo,telefono,correo) " +
                "VALUES(?,?,?,?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, entidad.getRut());
            ps.setString(2, entidad.getNombreCompleto());
            ps.setString(3, entidad.getTelefono());
            ps.setString(4, entidad.getCorreo());


            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al insertar cliente " + ex.getMessage());
        }
    }

    @Override
    public void actualizar(Cliente entidad) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre_completo = ?,telefono = ?,correo = ?" +
                " WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, entidad.getNombreCompleto());
            ps.setString(2, entidad.getTelefono());
            ps.setString(3, entidad.getCorreo());
            ps.setString(4, entidad.getRut());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al actualizar cliente " + ex.getMessage());
        }
    }

    @Override
    public void actualizarEstado(String rut, Estado nuevoEstado) throws PersistenciaException {
        String sql = "UPDATE cliente SET estado = ? WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.name());
            ps.setString(2, rut);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un producto con id " + rut);
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al actualizar el estado: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un cliente con rut =  " + rut);
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al eliminar cliente " + ex.getMessage());
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(String rut) throws PersistenciaException {
        String sql = "SELECT rut,nombre_completo,telefono,correo FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, rut.trim().replace(".", "").toUpperCase());

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    Cliente encontrado = new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono"),
                            rs.getString("correo"));
                    return Optional.of(encontrado);
                }
            }
        } catch (SQLException ex)
        {
            throw new PersistenciaException("Error al buscar cliente: " + ex.getMessage(), ex);
        } catch (IllegalArgumentException ex)
        {
            throw new PersistenciaException("Dato inválido en la base de datos: " + ex.getMessage(), ex);
        }
        return Optional.empty();
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut,nombre_completo,telefono,correo FROM cliente";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ResultSet rs=ps.executeQuery();

            while(rs.next())
            {
                String rut = rs.getString("rut");
                String nombre_completo = rs.getString("nombre_completo");
                String telefono = rs.getString("telefono");
                String correo = rs.getString("correo");
                Cliente nuevo = new Cliente(rut,nombre_completo,telefono,correo);
                lista.add(nuevo);
            }
        }catch(SQLException ex)
        {
            throw new PersistenciaException("Error al listar clientes: " + ex.getMessage());
        }
        return  lista;
    }

    @Override
    public boolean existe(String rut) throws PersistenciaException {
        String sql = "SELECT 1 FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, rut.trim().replace(".", "").toUpperCase());

            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        } catch (SQLException ex)
        {
            throw new PersistenciaException("Error al verificar cliente: " + ex.getMessage(), ex);
        }
    }
}
