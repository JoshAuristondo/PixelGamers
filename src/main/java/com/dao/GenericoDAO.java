package com.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface GenericoDAO<T, ID>
{
    void insertar(T entidad) throws SQLException;
    void actualizar(T entidad) throws SQLException;
    void eliminar(ID id) throws SQLException;
    Optional<T> buscarPorId(ID id) throws SQLException;
    List<T> listarTodos() throws PersistenciaException;
    boolean existe(ID id) throws SQLException;
}
