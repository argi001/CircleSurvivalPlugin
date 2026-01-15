package de.pano.circlesurvivalplugin.model;

import org.bukkit.entity.Player;

import java.util.List;

public class EgoSquad {
    private List<Player> victims;
    private Player decisionMaker;
    private boolean hasVoted;

    public EgoSquad(List<Player> victims, Player decisionMaker, boolean hasVoted) {
        this.victims = victims;
        this.decisionMaker = decisionMaker;
        this.hasVoted = hasVoted;
    }

    public List<Player> getVictims() {
        return victims;
    }

    public void setVictims(List<Player> victims) {
        this.victims = victims;
    }

    public Player getDecisionMaker() {
        return decisionMaker;
    }

    public void setDecisionMaker(Player decisionMaker) {
        this.decisionMaker = decisionMaker;
    }

    public boolean hasVoted() {
        return hasVoted;
    }

    public void setHasVoted(boolean hasVoted) {
        this.hasVoted = hasVoted;
    }
}
