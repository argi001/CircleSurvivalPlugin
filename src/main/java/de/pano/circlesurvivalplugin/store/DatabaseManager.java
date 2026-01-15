package de.pano.circlesurvivalplugin.store;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "SQL Server JDBC Driver not found. Bitte prüfe deine Abhängigkeiten."
            );
        }
    }

    private final String url;
    private final String username;
    private final String password;
    private Connection connection;

    public DatabaseManager(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /**
     * Baut die Verbindung auf, falls noch keine existiert oder sie geschlossen wurde.
     */
    public void connect() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, username, password);
        }
    }

    /**
     * Schließt die Datenbankverbindung, falls sie offen ist.
     */
    public void disconnect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    /**
     * Gibt eine offene Verbindung zurück (öffnet sie bei Bedarf).
     */
    public Connection getConnection() throws SQLException {
        connect();
        return connection;
    }
}
