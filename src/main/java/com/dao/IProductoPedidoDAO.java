package com.dao;

import com.model.Cliente;
import com.model.Estado;
import com.model.ProductoPedido;

import java.sql.SQLException;
import java.util.List;

public interface IProductoPedidoDAO extends GenericoDAO<ProductoPedido, String>
{

    List<ProductoPedido> buscarYFiltrar(String textoBusqueda, String tipoFiltro) throws PersistenciaException;
    void actualizarEstado(String id, Estado nuevoEstado) throws PersistenciaException;
}
