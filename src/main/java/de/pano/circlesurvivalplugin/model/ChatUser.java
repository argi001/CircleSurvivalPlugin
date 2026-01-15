package de.pano.circlesurvivalplugin.model;

import net.kyori.adventure.text.format.TextColor;

import java.util.UUID;

public class ChatUser {
    private String name;
    private TextColor textColor;
    private UUID uuid;
    private String rank;
    private boolean isAdmin;
    private boolean isSub;
    private boolean isTwitch;
    private String twitchName;


    public ChatUser(String name, TextColor textColor, UUID uuid, String rank, boolean isAdmin, boolean isSub, boolean isTwitch, String twitchName) {
        this.name = name;
        this.textColor = textColor;
        this.uuid = uuid;
        this.rank = rank;
        this.isAdmin = isAdmin;
        this.isSub = isSub;
        this.isTwitch = isTwitch;
        this.twitchName = twitchName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TextColor getTextColor() {
        return textColor;
    }

    public void setTextColor(TextColor textColor) {
        this.textColor = textColor;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    public boolean isSub() {
        return isSub;
    }

    public void setSub(boolean sub) {
        isSub = sub;
    }

    public boolean isTwitch() {
        return isTwitch;
    }

    public void setTwitch(boolean twitch) {
        isTwitch = twitch;
    }

    public String getTwitchName() {
        return twitchName;
    }

    public void setTwitchName(String twitchName) {
        this.twitchName = twitchName;
    }
}
