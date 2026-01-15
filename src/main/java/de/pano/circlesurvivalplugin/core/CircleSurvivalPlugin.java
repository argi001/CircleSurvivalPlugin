package de.pano.circlesurvivalplugin.core;

import de.pano.circlesurvivalplugin.command.*;
import de.pano.circlesurvivalplugin.config.PlaceholderConfig;
import de.pano.circlesurvivalplugin.listener.*;
import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.minigame.ego.EgoHandler;
import de.pano.circlesurvivalplugin.minigame.ego.EgoService;
import de.pano.circlesurvivalplugin.minigame.monster.MonsterHandler;
import de.pano.circlesurvivalplugin.minigame.monster.MonsterService;
import de.pano.circlesurvivalplugin.minigame.pvp.PvpHandler;
import de.pano.circlesurvivalplugin.minigame.pvp.PvpService;
import de.pano.circlesurvivalplugin.minigame.shooter.ShooterHandler;
import de.pano.circlesurvivalplugin.minigame.shooter.ShooterService;
import de.pano.circlesurvivalplugin.minigame.tower.TowerHandler;
import de.pano.circlesurvivalplugin.minigame.tower.TowerService;
import de.pano.circlesurvivalplugin.service.*;
import de.pano.circlesurvivalplugin.store.DatabaseManager;
import de.pano.circlesurvivalplugin.store.TwitchUserCache;
import de.pano.circlesurvivalplugin.store.TwitchUserRepository;
import me.neznamy.tab.api.TabAPI;
import me.neznamy.tab.api.event.player.PlayerLoadEvent;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;
import java.util.Objects;

public final class CircleSurvivalPlugin extends JavaPlugin {

    private GameState gameState;
    private WorldGenerationService worldGenerationService;
    private DistanceCheckService distanceCheckService;
    private PlattformService plattformService;
    private RandomizerService randomizerService;
    private MiniGameService miniGameService;
    private DatabaseManager databaseManager;
    private TwitchServerApiClient twitchServerApiClient;
    private TwitchUserRepository twitchUserRepository;
    private TwitchUserCache twitchUserCache;
    private ChatUserService chatUserService;
    private TabPlayerLoadEvent tabPlayerLoadEvent;
    private VoteService voteService;


    @Override
    public void onEnable() {
        init();
        startWorldSetup();
    }

    @Override
    public void onDisable() {
        stopAllServices();
    }

    private void init() {
        initDatabase();
        initCache();
        initServices();
        initListeners();
        initMiniGames();
        registerCommands();
        registerPlaceHolder();
    }

    private void initDatabase() {
        // Load config
        saveDefaultConfig();
        final String apiKey = getConfig().getString("server.apiKey");
        final String serverUrl = getConfig().getString("server.url");

        String url = getConfig().getString("database.url");
        String username = getConfig().getString("database.user");
        String password = getConfig().getString("database.password");

        //Load Classes
        databaseManager = new DatabaseManager(url, username, password);
        twitchServerApiClient = new TwitchServerApiClient(serverUrl, apiKey);
        twitchUserRepository = new TwitchUserRepository(databaseManager);

        //init Database
        try {
            databaseManager.connect();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void initCache() {
        this.twitchUserCache = new TwitchUserCache(twitchUserRepository);
    }

    @Override
    public void onLoad() {
        super.onLoad();
    }

    private void initServices() {
        this.chatUserService = new ChatUserService(twitchUserCache);
        this.gameState = new GameState(this, chatUserService);
        this.worldGenerationService = new WorldGenerationService();
        this.plattformService = new PlattformService(gameState);
        this.distanceCheckService = new DistanceCheckService(gameState, plattformService, this, chatUserService);
        this.randomizerService = new RandomizerService(this, gameState);
        this.miniGameService = new MiniGameService(gameState, randomizerService, this);
        this.tabPlayerLoadEvent = new TabPlayerLoadEvent(chatUserService);
        this.voteService = new VoteService(gameState, this, chatUserService);
    }

    private void initListeners() {
        registerListener(new PlayerJoinListener(plattformService, gameState, chatUserService, twitchServerApiClient, twitchUserRepository, twitchUserCache, this));
        registerListener(new PlayerDeathListener(gameState));
        registerListener(new GlobalProjectileListener());
        registerListener(new GlobalInventoryListener());
        registerListener(new GlobalWaterListener());
        registerListener(new BlockBreakListener(gameState));
        registerListener(new MessageChatListener(chatUserService));
        registerListener(new MenuInventoryListener(miniGameService, this));
        registerListener(new PlayerDisconnectListener(plattformService, gameState, chatUserService));
        registerListener(new VoteListener(voteService));
        registerListener(new PlayerMoveListener());
        if (TabAPI.getInstance().getEventBus() != null) {
            TabAPI.getInstance().getEventBus().register(PlayerLoadEvent.class, tabPlayerLoadEvent::handle);
        }
    }

    private void initMiniGames() {

        ShooterService shooterService = new ShooterService(this.gameState);
        MiniGameManager.register(new ShooterHandler(shooterService));

        TowerService towerService = new TowerService(this.gameState, this);
        MiniGameManager.register(new TowerHandler(towerService));

        MonsterService monsterService = new MonsterService(gameState, this);
        MiniGameManager.register(new MonsterHandler(monsterService));

        PvpService pvpService = new PvpService(this, gameState);
        MiniGameManager.register(new PvpHandler(pvpService));

        EgoService egoService = new EgoService(gameState, this);
        MiniGameManager.register(new EgoHandler(egoService));
    }

    private void registerListener(Listener listener) {
        getServer().getPluginManager().registerEvents(listener, this);
    }

    private void registerCommands() {
        Objects.requireNonNull(getCommand("challenge")).setExecutor(new ChallengeCommand(miniGameService));
        Objects.requireNonNull(getCommand("testplatforms")).setExecutor(new TestPlatformCommand(plattformService));
        Objects.requireNonNull(getCommand("regroup")).setExecutor(new RegroupCommand(this, gameState, plattformService));
        Objects.requireNonNull(getCommand("join")).setExecutor(new JoinGameCommand(gameState));
        Objects.requireNonNull(getCommand("start")).setExecutor(new StartGameCommand(gameState, distanceCheckService));
        Objects.requireNonNull(getCommand("pause")).setExecutor(new PauseGameCommand(gameState));
        Objects.requireNonNull(getCommand("invite")).setExecutor(new InviteCommand(gameState));
        Objects.requireNonNull(getCommand("vote")).setExecutor(new VoteCommand(voteService));


        Objects.requireNonNull(getCommand("freeze")).setExecutor(new FreezeCommand());

        RandomizerCommand randomizerCommand = new RandomizerCommand(randomizerService);
        Objects.requireNonNull(getCommand("random")).setExecutor(randomizerCommand);
        Objects.requireNonNull(getCommand("random")).setTabCompleter(randomizerCommand);

        final var reviveCommand = new ReviveCommand(gameState);
        Objects.requireNonNull(getCommand("revive")).setExecutor(reviveCommand);
        Objects.requireNonNull(getCommand("revive")).setTabCompleter(reviveCommand);
    }

    private void registerPlaceHolder() {
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderConfig(this, gameState, chatUserService).register();
            getLogger().info("PlaceholderAPI-Unterstützung aktiviert!");
        } else {
            getLogger().warning("PlaceholderAPI nicht gefunden. Disablen der Platzhalter.");
        }
    }

    private void startWorldSetup() {
        worldGenerationService.deleteWorldFolder();
        worldGenerationService.createCircleWorld();
        plattformService.generatePlatforms(100, false);
    }

    private void stopAllServices() {
        // falls z.B. DistanceCheckService gestoppt werden muss
    }
}
