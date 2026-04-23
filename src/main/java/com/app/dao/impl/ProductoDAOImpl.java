package com.app.dao.impl;

import com.app.dao.ProductoDAO;
import com.app.model.entity.Producto;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Connection;

public class ProductoDAOImpl extends GenericDAOImpl<Producto, Integer> implements ProductoDAO {

    private static final String INSERT = "INSERT INTO producto (nombre, precio) VALUES (?, ?)";
    private static final String UPDATE = "UPDATE producto SET nombre=?, precio=? WHERE id=?";
    private static final String DELETE = "DELETE FROM producto WHERE id=?";
    private static final String FIND_BY_ID = "SELECT * FROM producto WHERE id=?";
    private static final String FIND_ALL = "SELECT * FROM producto";

    @Override
    protected Producto mapRow(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getDouble("precio")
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
        ps.setDouble(2, producto.getPrecio());
    }

    @Override
    protected void setUpdateParams(PreparedStatement ps, Producto producto) throws SQLException {
        ps.setString(1, producto.getNombre());
        ps.setDouble(2, producto.getPrecio());
        ps.setInt(3, producto.getId());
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
}
