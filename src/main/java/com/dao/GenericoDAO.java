package com.dao;

import com.model.Estado;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface GenericoDAO<T, ID>
{
    void insertar(T entidad) throws PersistenciaException;
    void actualizar(T entidad) throws PersistenciaException;
    public void actualizarEstado(String id, Estado nuevoEstado) throws PersistenciaException;
    void eliminar(ID id) throws PersistenciaException;
    Optional<T> buscarPorId(ID id) throws PersistenciaException;
    List<T> listarTodos() throws PersistenciaException;
    boolean existe(ID id) throws PersistenciaException;

}
