package com.service;
import com.conexion.ConexionBD;
import com.dao.IClienteDAO;
import com.dao.PersistenciaException;
import com.model.Cliente;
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
    public void insertar(Cliente entidad) throws SQLException {

    }

    @Override
    public void actualizar(Cliente entidad) throws SQLException {

    }

    @Override
    public void eliminar(String s) throws SQLException {

    }

    @Override
    public Optional<Cliente> buscarPorId(String s) throws SQLException {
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
    public boolean existe(String s) throws SQLException {
        return false;
    }
}
