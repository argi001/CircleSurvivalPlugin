package de.pano.circlesurvivalplugin.service;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.util.PlatformBuilder;
import de.pano.circlesurvivalplugin.util.TeleportUtils;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.*;

import static de.pano.circlesurvivalplugin.util.PlatformBuilder.PLATFORM_Y;

public class PlattformService {
    private final static Double SPACING = 10d;
    private final static Double CENTER_X = 7.0;
    private final static Double CENTER_Z = 7.0;
    private static final double GOLDEN_ANGLE = Math.PI * (3 - Math.sqrt(5));
    private static final int PLATTFORM_OFFSET = 4;
    private final GameState gameState;
    private final List<Location> precomputedCenters = new ArrayList<>();
    private final Map<UUID, Integer> assignedIndices = new HashMap<>();
    private int plattformIndex = PLATTFORM_OFFSET;

    public PlattformService(GameState gameState) {
        this.gameState = gameState;
    }

    public void generatePlatforms(int count, boolean isRegroup) {
        precomputedCenters.clear();
        assignedIndices.clear();
        if (isRegroup) {
            plattformIndex = PLATTFORM_OFFSET;
        }
        while (plattformIndex < count + PLATTFORM_OFFSET) {
            precomputedCenters.add(generatePlatform());
        }
    }

    public void assignNextFreePlatform(Player player) {
        if (assignedIndices.containsKey(player.getUniqueId())) {
            var oldCenter = precomputedCenters.get(assignedIndices.get(player.getUniqueId()));
            prepareAndMovePlayer(player, oldCenter);
            return;
        }

        for (int i = 0; i < precomputedCenters.size(); i++) {
            if (!assignedIndices.containsValue(i)) {
                Location center = precomputedCenters.get(i);
                assignedIndices.put(player.getUniqueId(), i);
                prepareAndMovePlayer(player, center);
                return;
            }
        }

        if (gameState.isInvited(player)) {
            addInvitedPlayer(player);
            return;
        }

        player.kick(Component.text("Keine freien Plattformen mehr vorhanden!"));
    }

    public void freePlatform(Player player) {
        UUID uuid = player.getUniqueId();
        Integer idx = assignedIndices.remove(uuid);
        if (idx != null) {
            gameState.getAllPlayerCenters().remove(uuid);
            gameState.getInvitedPlayer().remove(player.getName());
        }
    }

    public void revivePlayerJoin(Player player) {
        var center = gameState.getCenterByRevivedPlayer(player);
        if (center != null) {
            prepareAndMovePlayer(player, center);
            gameState.removeRevivePlayer(player);
        } else {
            center = generatePlatform();
            prepareAndMovePlayer(player, center);
            gameState.removeRevivePlayer(player);
        }
    }

    public void addInvitedPlayer(Player player) {
        var center = gameState.getCenterByRevivedPlayer(player);
        if (center == null) {
            center = generatePlatform();
        }
        prepareAndMovePlayer(player, center);
    }

    private Location generatePlatform() {
        World world = Bukkit.getWorld(WorldUtils.CIRCLE_WORD_NAME);
        double angle = plattformIndex * GOLDEN_ANGLE;
        double radius = SPACING * Math.sqrt(plattformIndex);
        int bx = (int) Math.round(CENTER_X + Math.cos(angle) * radius);
        int bz = (int) Math.round(CENTER_Z + Math.sin(angle) * radius);
        Location center = new Location(world, bx + 0.5, PLATFORM_Y, bz + 0.5);
        PlatformBuilder.buildPlayerPlatform(world, center, 9);
        plattformIndex++;
        return center;
    }

    private void prepareAndMovePlayer(Player player, Location center) {
        WorldUtils.clearInvAndHeal(player);
        TeleportUtils.safeTeleport(player, center.clone().add(0, 1, 0));
        player.setFallDistance(0f);
        player.setFlying(false);
        player.setAllowFlight(false);
        player.setGlowing(false);
        gameState.registerPlayerCenter(player.getUniqueId(), center.clone());
    }

    public List<Location> getPrecomputedCenters() {
        return precomputedCenters;
    }
}
