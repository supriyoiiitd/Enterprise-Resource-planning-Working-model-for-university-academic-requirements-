package edu.univ.erp.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBconnection {
    // Database configs
    private static final String URL_AUTH = "jdbc:mysql://localhost:3306/univ_auth";
    private static final String URL_ERP = "jdbc:mysql://localhost:3306/univ_erp";
    private static final String USER = "root";
    private static final String PASS = "slava"; 

    public static Connection getAuthConnection() throws SQLException {
        return DriverManager.getConnection(URL_AUTH, USER, PASS);
    }

    public static Connection getErpConnection() throws SQLException {
        return DriverManager.getConnection(URL_ERP, USER, PASS);
    }
}