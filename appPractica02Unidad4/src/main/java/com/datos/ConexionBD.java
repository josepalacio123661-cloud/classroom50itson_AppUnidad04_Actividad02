/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    // URL estándar para SQL Server (Ajustar localhost y nombre de la base de datos)
    // Se añade encrypt=false para evitar problemas de certificados SSL locales en el laboratorio
    private static final String URL = "jdbc:sqlserver://sql.bsite.net\\MSSQL2016;databaseName=jlpalacio_itson2026;encrypt=false;trustServerCertificate=true;";
    private static final String USER = "jlpalacio_itson2026"; // Usuario por defecto de SQL Server
    private static final String PASSWORD = "itson2026";
    private static final String DRIVER = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

    public static Connection getConexion() throws SQLException {
        try {
            Class.forName(DRIVER);
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Error: No se encontró el Driver de SQL Server: " + e.getMessage());
        }
    }
}