package de.pano.circlesurvivalplugin.service;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.minigame.mlg.MlgMaterials;
import de.pano.circlesurvivalplugin.ui.HotPotatoMenu;
import de.pano.circlesurvivalplugin.ui.MlgMenu;
import de.pano.circlesurvivalplugin.ui.PvpMenu;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class MiniGameService {
    private final GameState gameState;
    private final RandomizerService randomizerService;
    private final Plugin plugin;

    public MiniGameService(GameState gameState, RandomizerService randomizerService, Plugin plugin) {
        this.gameState = gameState;
        this.randomizerService = randomizerService;
        this.plugin = plugin;
    }

    public void handlePvp(String option, Player player) {
        PvpMenu.open(player);
    }

    public void handleMonster(String option, Player player) {
        final boolean ongoing = MiniGameManager.isMiniGameOngoing();
        if (option.equalsIgnoreCase("start")) {
            if (!ongoing) {
                MiniGameManager.startMonster();
                Bukkit.broadcastMessage("§e[Minigame] §aMonster Hunter wurde gestartet!");
            } else {
                player.sendMessage("§cEs läuft bereits ein Spiel!");
            }
        } else if (option.equalsIgnoreCase("stop")) {
            if (ongoing) {
                MiniGameManager.stopMonster();
                Bukkit.broadcastMessage("§e[Minigame] §cMonster Hunter wurde gestoppt.");
            } else {
                player.sendMessage("§cEs läuft aktuell kein Spiel.");
            }
        }
    }

    public void handleMlg(String[] args, Player player) {
        final boolean ongoing = MiniGameManager.isMiniGameOngoing();
        if (args.length < 2 && !ongoing) {
            MlgMenu.open(player);
            return;
        }


        final String option = args[1];
        if (option.equalsIgnoreCase("start")) {
            if (!ongoing) {
                if (args.length != 4) {
                    player.sendMessage("§cCommand unbekannt: /challange mlg [start|stop] [mlg-item ... water, bed, etc.] [höhe] ");
                    return;
                }
                final String mlgType = args[2];
                final String mlgHeight = args[3];
                MiniGameManager.startMlg(gameState, plugin, MlgMaterials.byName(mlgType), Integer.parseInt(mlgHeight), randomizerService);
                Bukkit.broadcastMessage("§e[Minigame] §aMLG wurde gestartet!");
            } else {
                player.sendMessage("§cEs läuft bereits ein Spiel!");
            }
        } else if (option.equalsIgnoreCase("stop")) {
            if (ongoing) {
                MiniGameManager.stopMlg();
                Bukkit.broadcastMessage("§e[Minigame] §cMLG wurde gestoppt.");
            } else {
                player.sendMessage("§cEs läuft aktuell kein Spiel.");
            }
        }
    }

    public void handleTower(String option, Player player) {
        final boolean ongoing = MiniGameManager.isMiniGameOngoing();
        if (option.equalsIgnoreCase("start")) {
            if (!ongoing) {
                MiniGameManager.startTower();
                Bukkit.broadcastMessage("§e[Minigame] §aTower wurde gestartet!");
            } else {
                player.sendMessage("§cEs läuft bereits ein Spiel!");
            }
        } else if (option.equalsIgnoreCase("stop")) {
            if (ongoing) {
                MiniGameManager.stopTower();
                Bukkit.broadcastMessage("§e[Minigame] §cTower wurde gestoppt.");
            } else {
                player.sendMessage("§cEs läuft aktuell kein Spiel.");
            }
        }
    }

    public void handleTnt(String[] args, Player player) {
        final boolean ongoing = MiniGameManager.isMiniGameOngoing();
        if (!ongoing && args.length == 1) {
            HotPotatoMenu.openTNTShield(player, plugin);
            return;
        }
        var option = args[1];
        if (option.equalsIgnoreCase("start")) {
            if (!ongoing) {
                if (args.length == 3) {
                    MiniGameManager.startHotPotato(gameState, plugin, Integer.parseInt(args[2]));
                    Bukkit.broadcastMessage("§e[Minigame] §aHotPotato wurde gestartet!");
                }
            } else {
                player.sendMessage("§cEs läuft bereits ein Spiel!");
            }
        } else if (option.equalsIgnoreCase("stop")) {
            if (ongoing) {
                MiniGameManager.stopHotPotato();
                Bukkit.broadcastMessage("§e[Minigame] §cHotPotato wurde gestoppt.");
            } else {
                player.sendMessage("§cEs läuft aktuell kein Spiel.");
            }
        }


    }

    public void handleShooter(String option, Player player) {
        final boolean ongoing = MiniGameManager.isMiniGameOngoing();
        if (option.equalsIgnoreCase("start")) {
            if (!ongoing) {
                MiniGameManager.startShooter();
                Bukkit.broadcastMessage("§e[Minigame] §aShooter wurde gestartet!");
            } else {
                player.sendMessage("§cEs läuft bereits ein Spiel!");
            }
        } else if (option.equalsIgnoreCase("stop")) {
            if (ongoing) {
                MiniGameManager.stopShooter();
                Bukkit.broadcastMessage("§e[Minigame] §cShooter wurde gestoppt.");
            } else {
                player.sendMessage("§cEs läuft aktuell kein Spiel.");
            }
        }
    }

    public void handleEgo(String option, Player player) {
        final boolean ongoing = MiniGameManager.isMiniGameOngoing();
        if (option.equalsIgnoreCase("start")) {
            if (!ongoing) {
                MiniGameManager.startEgo();
            } else {
                player.sendMessage("§cEs läuft bereits ein Spiel!");
            }
        } else if (option.equalsIgnoreCase("stop")) {
            if (ongoing) {
                MiniGameManager.stopEgo();
                Bukkit.broadcastMessage("§e[Minigame] §cEgo vs Ehre wurde gestoppt.");
            } else {
                player.sendMessage("§cEs läuft aktuell kein Spiel.");
            }
        }
    }
}
