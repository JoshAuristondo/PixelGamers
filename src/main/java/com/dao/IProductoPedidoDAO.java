package com.dao;

import com.model.Cliente;
import com.model.ProductoPedido;

import java.sql.SQLException;
import java.util.List;

public interface IProductoPedidoDAO extends GenericoDAO<Cliente, String>
{
    List<ProductoPedido> buscarYFiltrar(String textoBusqueda, String tipoFiltro) throws SQLException;
}
