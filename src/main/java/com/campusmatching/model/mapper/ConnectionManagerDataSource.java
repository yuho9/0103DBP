package com.campusmatching.model.mapper;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

import javax.sql.DataSource;

import com.campusmatching.model.service.ConnectionManager;

public class ConnectionManagerDataSource implements DataSource {

    private final ConnectionManager connMan = new ConnectionManager();

    @Override
    public Connection getConnection() throws SQLException {
        return connMan.getConnection();
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return connMan.getConnection();
    }

    @Override
    public PrintWriter getLogWriter() { return null; }

    @Override
    public void setLogWriter(PrintWriter out) { }

    @Override
    public void setLoginTimeout(int seconds) { }

    @Override
    public int getLoginTimeout() { return 0; }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        throw new SQLException("unwrap 을 지원하지 않습니다.");
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) { return false; }
}
