package ru.urfu.sport;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        String url = "jdbc:sqlserver://localhost:1433;databaseName=SportObjects;"
                + "encrypt=true;trustServerCertificate=true";
        String user = "sa";
        String password = "123asd";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Подключение к SQL Server успешно: " + conn.getCatalog());
        } catch (SQLException e) {
            System.out.println("Ошибка подключения: " + e.getMessage());
        }
    }
}