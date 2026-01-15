package de.pano.circlesurvivalplugin.store;

import java.sql.*;

public class MySQLDatabase {

    private final Connection connection;

    public MySQLDatabase(String url, String user, String password) throws SQLException {
        this.connection = DriverManager.getConnection(url, user, password);
    }

    public void saveRequestId(String requestId, String uuid) {
        try {
            String query = "INSERT INTO twitch_sync (request_id, minecraft_uuid) VALUES (?, ?)";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, requestId);
            statement.setString(2, uuid);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getUUIDFromRequestId(String requestId) {
        try {
            String query = "SELECT minecraft_uuid FROM twitch_sync WHERE request_id = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, requestId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getString("minecraft_uuid");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void linkTwitchToMinecraft(String twitchUserId, String minecraftUUID, boolean isSubscriber) {
        try {
            String query = "UPDATE twitch_sync SET twitch_user_id = ?, is_subscriber = ? WHERE minecraft_uuid = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, twitchUserId);
            statement.setBoolean(2, isSubscriber);
            statement.setString(3, minecraftUUID);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean isUserSubscriber(String minecraftUUID) {
        try {
            String query = "SELECT is_subscriber FROM twitch_sync WHERE minecraft_uuid = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, minecraftUUID);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getBoolean("is_subscriber");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
