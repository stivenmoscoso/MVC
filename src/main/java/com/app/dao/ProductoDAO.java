package com.app.dao;

import com.app.model.entity.Producto;

import java.util.List;

public interface ProductoDAO extends GenericDAO<Producto, Integer> {
    List<Producto> findByCategoria(String categoria);
    boolean updateStock(Integer id, int nuevoStock);
}
