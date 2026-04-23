package com.app.dao.impl;

import com.app.dao.ProductoDAO;
import com.app.model.entity.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl extends GenericDAOImpl<Producto, Integer> implements ProductoDAO {

    private static final String INSERT = "INSERT INTO producto (nombre, categoria, precio, stock) VALUES (?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE producto SET nombre=?, categoria=?, precio=?, stock=? WHERE id=?";
    private static final String DELETE = "DELETE FROM producto WHERE id=?";
    private static final String FIND_BY_ID = "SELECT * FROM producto WHERE id=?";
    private static final String FIND_ALL = "SELECT * FROM producto";
    private static final String FIND_BY_CATEGORIA = "SELECT * FROM producto WHERE LOWER(categoria) LIKE LOWER(?)";
    private static final String UPDATE_STOCK = "UPDATE producto SET stock=? WHERE id=?";

    @Override
    protected Producto mapRow(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                rs.getDouble("precio"),
                rs.getInt("stock")
        );
    }

    @Override
    protected String getInsertSQL() {
        return INSERT;
    }

    @Override
    protected String getUpdateSQL() {
        return UPDATE;
    }

    @Override
    protected String getDeleteSQL() {
        return DELETE;
    }

    @Override
    protected String getFindByIdSQL() {
        return FIND_BY_ID;
    }

    @Override
    protected String getFindAllSQL() {
        return FIND_ALL;
    }

    @Override
    protected void setInsertParams(PreparedStatement ps, Producto producto) throws SQLException {
        ps.setString(1, producto.getNombre());
        ps.setString(2, producto.getCategoria());
        ps.setDouble(3, producto.getPrecio());
        ps.setInt(4, producto.getStock());
    }

    @Override
    protected void setUpdateParams(PreparedStatement ps, Producto producto) throws SQLException {
        ps.setString(1, producto.getNombre());
        ps.setString(2, producto.getCategoria());
        ps.setDouble(3, producto.getPrecio());
        ps.setInt(4, producto.getStock());
        ps.setInt(5, producto.getId());
    }

    @Override
    protected void setDeleteParam(PreparedStatement ps, Integer id) throws SQLException {
        ps.setInt(1, id);
    }

    @Override
    protected void setFindByIdParam(PreparedStatement ps, Integer id) throws SQLException {
        ps.setInt(1, id);
    }

    @Override
    public Producto save(Producto producto) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            setInsertParams(ps, producto);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    producto.setId(keys.getInt(1));
                }
            }
            return producto;
        } catch (SQLException e) {
            throw new RuntimeException("Error en save(Producto)", e);
        }
    }

    @Override
    public List<Producto> findByCategoria(String categoria) {
        List<Producto> productos = new ArrayList<>();
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_CATEGORIA)) {

            ps.setString(1, "%" + categoria + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en findByCategoria", e);
        }
        return productos;
    }

    @Override
    public boolean updateStock(Integer id, int nuevoStock) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STOCK)) {

            ps.setInt(1, nuevoStock);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error en updateStock", e);
        }
    }
}
