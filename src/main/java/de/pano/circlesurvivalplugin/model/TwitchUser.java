package de.pano.circlesurvivalplugin.model;

import java.sql.Timestamp;

public class TwitchUser {

    public String getTwitchName;
    private String minecraftUuid;
    private String twitchUserId;
    private Timestamp lastSubCheck;
    private int hasSubscription;
    private String accessToken;
    private String refreshToken;

    public TwitchUser(String getTwitchName, String minecraftUuid, String twitchUserId, Timestamp lastSubCheck, int hasSubscription, String accessToken, String refreshToken) {
        this.getTwitchName = getTwitchName;
        this.minecraftUuid = minecraftUuid;
        this.twitchUserId = twitchUserId;
        this.lastSubCheck = lastSubCheck;
        this.hasSubscription = hasSubscription;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }

    public TwitchUser() {
    }
    // Getter und Setter

    public String getMinecraftUuid() {
        return minecraftUuid;
    }

    public void setMinecraftUuid(String minecraftUuid) {
        this.minecraftUuid = minecraftUuid;
    }

    public String getTwitchUserId() {
        return twitchUserId;
    }

    public void setTwitchUserId(String twitchUserId) {
        this.twitchUserId = twitchUserId;
    }

    public Timestamp getLastSubCheck() {
        return lastSubCheck;
    }

    public void setLastSubCheck(Timestamp lastSubCheck) {
        this.lastSubCheck = lastSubCheck;
    }

    public int getHasSubscription() {
        return hasSubscription;
    }

    public void setHasSubscription(int hasSubscription) {
        this.hasSubscription = hasSubscription;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getGetTwitchName() {
        return getTwitchName;
    }

    public void setGetTwitchName(String getTwitchName) {
        this.getTwitchName = getTwitchName;
    }
}
