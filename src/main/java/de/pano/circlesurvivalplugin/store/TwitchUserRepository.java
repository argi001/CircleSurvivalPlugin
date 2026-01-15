package de.pano.circlesurvivalplugin.store;


import de.pano.circlesurvivalplugin.model.TwitchUser;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TwitchUserRepository {

    private final DatabaseManager databaseManager;

    public TwitchUserRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public List<TwitchUser> findAllUsers() throws SQLException {
        List<TwitchUser> users = new ArrayList<>();
        String query = "SELECT uuid, has_subscription, last_sub_check, twitch_name FROM twitch_user";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                UUID uuid = UUID.fromString(rs.getString("uuid"));
                int hasSubscription = rs.getInt("has_subscription");
                LocalDateTime lastSubCheck = rs.getTimestamp("last_sub_check").toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                String twitchName = rs.getString("twitch_name");
                users.add(new TwitchUser(twitchName, uuid.toString(), null, Timestamp.valueOf(lastSubCheck), hasSubscription, null, null));
            }
        }
        return users;
    }

    public List<TwitchUser> findUpdatedUsers(LocalDateTime checkTime) throws SQLException {
        List<TwitchUser> users = new ArrayList<>();
        String query = "SELECT uuid, has_subscription, last_sub_check, twitch_name FROM twitch_user WHERE last_sub_check < ?";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setTimestamp(1, Timestamp.valueOf(checkTime));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    UUID uuid = UUID.fromString(rs.getString("uuid"));
                    int hasSubscription = rs.getInt("has_subscription");
                    LocalDateTime lastSubCheck = rs.getTimestamp("last_sub_check").toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                    String twitchName = rs.getString("twitch_name");
                    users.add(new TwitchUser(twitchName, uuid.toString(), null, Timestamp.valueOf(lastSubCheck), hasSubscription, null, null));
                }
            }
        }
        return users;
    }

    public TwitchUser findUserById(UUID uuid) throws SQLException {
        TwitchUser user = null;
        String query = "SELECT uuid, has_subscription, last_sub_check, twitch_name FROM twitch_user WHERE uuid = ?";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setString(1, uuid.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int hasSubscription = rs.getInt("has_subscription");
                    LocalDateTime lastSubCheck = rs.getTimestamp("last_sub_check").toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                    String twitchName = rs.getString("twitch_name");
                    user = new TwitchUser(twitchName, uuid.toString(), null, Timestamp.valueOf(lastSubCheck), hasSubscription, null, null);
                }
            }
        }
        return user;
    }
}