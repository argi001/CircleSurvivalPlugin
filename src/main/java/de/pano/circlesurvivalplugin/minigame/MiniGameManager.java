package de.pano.circlesurvivalplugin.minigame;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.event.MinigameEventHandler;
import de.pano.circlesurvivalplugin.minigame.ego.EgoHandler;
import de.pano.circlesurvivalplugin.minigame.hotpotato.HotPotatoHandler;
import de.pano.circlesurvivalplugin.minigame.mlg.MlgHandler;
import de.pano.circlesurvivalplugin.minigame.mlg.MlgMaterials;
import de.pano.circlesurvivalplugin.minigame.monster.MonsterHandler;
import de.pano.circlesurvivalplugin.minigame.pvp.PvpHandler;
import de.pano.circlesurvivalplugin.minigame.shooter.ShooterHandler;
import de.pano.circlesurvivalplugin.minigame.tower.TowerHandler;
import de.pano.circlesurvivalplugin.service.RandomizerService;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public class MiniGameManager {

    private static final List<MinigameEventHandler> handlers = new ArrayList<>();
    private static MinigameEventHandler activeHandler;

    public static void register(MinigameEventHandler handler) {
        handlers.add(handler);
    }

    public static List<MinigameEventHandler> getHandlers() {
        return handlers;
    }

    public static MinigameEventHandler getActiveHandler() {
        return activeHandler;
    }

    public static void setActiveHandler(MinigameEventHandler handler) {
        activeHandler = handler;
    }

    public static boolean isMiniGameOngoing() {
        return activeHandler != null;
    }

    // === START / STOP Methoden für jedes Minigame ===


    public static void stopHotPotato() {
        stop(HotPotatoHandler.class);
    }

    public static void startShooter() {
        start(ShooterHandler.class);
    }

    public static void stopShooter() {
        stop(ShooterHandler.class);
    }

    public static void startTower() {
        start(TowerHandler.class);
    }

    public static void stopTower() {
        stop(TowerHandler.class);
    }

    public static void startMonster() {
        start(MonsterHandler.class);
    }

    public static void stopMonster() {
        stop(MonsterHandler.class);
    }

    public static void startEgo() {
        start(EgoHandler.class);
    }

    public static void stopEgo() {
        stop(EgoHandler.class);
    }

    public static void startPvp() {
        start(PvpHandler.class);
    }

    public static void stopPvp() {
        stop(PvpHandler.class);
    }

    public static void stopMlg() {
        stop(MlgHandler.class);
    }

    public static void startMlg(GameState gameState, Plugin plugin, MlgMaterials mlgMaterials, int height, RandomizerService randomizerService) {
        // Stoppe ggf. laufendes Spiel vorher
        stopActiveGame();

        MlgHandler handler = new MlgHandler(gameState, mlgMaterials, height, plugin, randomizerService);
        handler.startGame();
        activeHandler = handler;
        handlers.add(handler); // Optional: wenn du globale Events brauchst
    }

    public static void startHotPotato(GameState gameState, Plugin plugin, int tntCount) {
        HotPotatoHandler handler = new HotPotatoHandler(gameState, plugin, tntCount);
        handler.startGame();
        activeHandler = handler;
        handlers.add(handler);
    }

    public static void stopActiveGame() {
        if (activeHandler != null) {
            activeHandler.stopGame();
            activeHandler = null;
        }
    }


    // === Generischer Helfer zum Starten eines Minigames ===

    private static <T extends MinigameEventHandler> void start(Class<T> type) {
        handlers.stream()
                .filter(type::isInstance)
                .findFirst()
                .ifPresent(handler -> {
                    handler.startGame();
                    activeHandler = handler;
                });
    }

    private static <T extends MinigameEventHandler> void stop(Class<T> type) {
        handlers.stream()
                .filter(type::isInstance)
                .findFirst()
                .ifPresent(MinigameEventHandler::stopGame);
        activeHandler = null;
    }


}
