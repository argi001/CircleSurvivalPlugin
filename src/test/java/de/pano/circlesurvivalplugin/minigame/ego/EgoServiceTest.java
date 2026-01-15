package de.pano.circlesurvivalplugin.minigame.ego;

import de.pano.circlesurvivalplugin.core.CircleSurvivalPlugin;
import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.minigame.MiniGameManager;
import de.pano.circlesurvivalplugin.model.EgoSquad;
import de.pano.circlesurvivalplugin.util.FireWorkUtils;
import de.pano.circlesurvivalplugin.util.GuiUtils;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EgoServiceTest {

    private EgoService underTest;

    @Mock
    private GameState gameState;

    @Mock
    private CircleSurvivalPlugin plugin;

    @BeforeAll
    public static void initServer() throws Exception {
        // Mock Server and inject into Bukkit
        Server mockServer = mock(Server.class);
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        when(mockServer.getConsoleSender()).thenReturn(console);
        // Mock world lookup
        World mockWorld = mock(World.class);
        when(mockServer.getWorld(WorldUtils.CIRCLE_WORD_NAME)).thenReturn(mockWorld);

        // Reflectively set Bukkit.server
        Field serverField = Bukkit.class.getDeclaredField("server");
        serverField.setAccessible(true);
        serverField.set(null, mockServer);
    }

    @BeforeEach
    public void setUp() {
        underTest = new EgoService(gameState, plugin);
    }

    @Test
    public void testGetRandomEgoSquad_InsufficientPlayers_SendsAdminMessage() throws Exception {
        List<Player> alivePlayers = Collections.nCopies(5, mock(Player.class));
        when(gameState.getAllAlivePlayer()).thenReturn(alivePlayers);
        Player admin = mock(Player.class);
        when(gameState.getAllOnlineAdmins()).thenReturn(Collections.singletonList(admin));

        var method = EgoService.class.getDeclaredMethod("getRandomEgoSquad");
        method.setAccessible(true);
        method.invoke(underTest);

        Component expected = Component.text("Es sind nicht mehr genügend Spieler übrig für ein Ego Spiel!", NamedTextColor.RED);
        verify(admin, times(1)).sendMessage(eq(expected));
    }

    @Test
    public void testGetRandomEgoSquad_WithEnoughPlayers_ProducesValidSquad() throws Exception {
        int totalPlayers = 10;
        List<Player> alivePlayers = new ArrayList<>();
        for (int i = 0; i < totalPlayers; i++) {
            Player p = mock(Player.class);
            when(p.getUniqueId()).thenReturn(UUID.randomUUID());
            alivePlayers.add(p);
        }
        when(gameState.getAllAlivePlayer()).thenReturn(alivePlayers);

        var method = EgoService.class.getDeclaredMethod("getRandomEgoSquad");
        method.setAccessible(true);
        method.invoke(underTest);

        var squadField = EgoService.class.getDeclaredField("currentSquad");
        squadField.setAccessible(true);
        EgoSquad squad = (EgoSquad) squadField.get(underTest);
        assertNotNull(squad);
        assertEquals(5, squad.getVictims().size());
        assertTrue(alivePlayers.contains(squad.getDecisionMaker()));

        var pastField = EgoService.class.getDeclaredField("pastSquads");
        pastField.setAccessible(true);
        List<UUID> past = (List<UUID>) pastField.get(underTest);
        assertEquals(5, past.size());
    }

    @Test
    public void testStopGame_ResetsState() throws Exception {
        var currentField = EgoService.class.getDeclaredField("currentSquad");
        currentField.setAccessible(true);
        currentField.set(underTest, new EgoSquad(Collections.emptyList(), null, false));

        var lastField = EgoService.class.getDeclaredField("lastDecisionMaker");
        lastField.setAccessible(true);
        lastField.set(underTest, mock(Player.class));

        var pastField = EgoService.class.getDeclaredField("pastSquads");
        pastField.setAccessible(true);
        List<UUID> past = (List<UUID>) pastField.get(underTest);
        past.add(UUID.randomUUID());

        underTest.stopGame();

        assertNull(currentField.get(underTest));
        assertNull(lastField.get(underTest));
        assertTrue(past.isEmpty());
    }

    @Test
    public void testOnPlayerMove_CancelsEventAndShowsActionBar() throws Exception {
        Player player = mock(Player.class);
        Location from = new Location(null, 0, 0, 0);
        Location to = new Location(null, 1, 0, 0);
        PlayerMoveEvent event = new PlayerMoveEvent(player, from, to);

        var squad = new EgoSquad(Collections.singletonList(player), null, false);
        var squadField = EgoService.class.getDeclaredField("currentSquad");
        squadField.setAccessible(true);
        squadField.set(underTest, squad);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());

        underTest.onPlayerMove(event);

        assertTrue(event.isCancelled());
        Component expected = Component.text("Du bist eingefroren!", NamedTextColor.AQUA);
        verify(player, times(1)).sendActionBar(eq(expected));
    }

    @Test
    public void testOnInteract_CancelAction_StopsGame() throws Exception {
        // Mock PlayerInteractEvent with mocked ItemStack and ItemMeta to avoid NPE on Material
        PlayerInteractEvent event = mock(PlayerInteractEvent.class);
        Player player = mock(Player.class);
        when(event.getPlayer()).thenReturn(player);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(event.getItem()).thenReturn(mock(ItemStack.class));

        // Mock ItemStack and ItemMeta
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        PersistentDataContainer container = mock(PersistentDataContainer.class);
        // Stub item meta presence and retrieval
        when(item.hasItemMeta()).thenReturn(true);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.getPersistentDataContainer()).thenReturn(container);
        NamespacedKey key = new NamespacedKey(GuiUtils.NAMESPACE, GuiUtils.CONTROL_ACTION);
        when(container.get(key, PersistentDataType.STRING)).thenReturn("cancel");
        when(event.getItem()).thenReturn(item);

        try (MockedStatic<LuckPermsUtils> perms = mockStatic(LuckPermsUtils.class);
             MockedStatic<MiniGameManager> mgr = mockStatic(MiniGameManager.class)) {
            perms.when(() -> LuckPermsUtils.isAdmin(any(UUID.class))).thenReturn(true);

            underTest.onInteract(event);

            mgr.verify(() -> MiniGameManager.stopEgo(), times(1));
            verify(event).setCancelled(true);
        }
    }

    @Test
    public void testVoted_FirstVote_SpawnsFireworkAndBroadcastsAndStartsCountdown() throws Exception {
        // Prepare spy on service to intercept startCountdown
        EgoService spyService = Mockito.spy(new EgoService(gameState, plugin));
        // Inject currentSquad
        Player voter = mock(Player.class);
        when(voter.getName()).thenReturn("TestPlayer");
        EgoSquad squad = mock(EgoSquad.class);
        when(squad.hasVoted()).thenReturn(false);
        doNothing().when(squad).setHasVoted(true);
        Field squadField = EgoService.class.getDeclaredField("currentSquad");
        squadField.setAccessible(true);
        squadField.set(spyService, squad);

        // Mock static utilities
        Location loc = new Location(null, 1, 1, 1);
        try (MockedStatic<FireWorkUtils> fw = mockStatic(FireWorkUtils.class);
             MockedStatic<Bukkit> bk = mockStatic(Bukkit.class)) {
            // Stub scheduler to avoid NPE in startCountdown
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            BukkitTask task = mock(BukkitTask.class);
            bk.when(Bukkit::getScheduler).thenReturn(scheduler);
            when(scheduler.runTaskTimer(eq(plugin), any(Runnable.class), anyLong(), anyLong())).thenReturn(task);

            // Capture broadcasts
            bk.when(() -> Bukkit.broadcast(any(Component.class))).then(invocation -> null);

            // Call voted with vote=true
            spyService.voted(voter, true, loc);


            // Verify firework spawn
            fw.verify(() -> FireWorkUtils.spawnFancyFirework(loc), times(1));
            // Verify broadcast for yes
            Component yesMsg = Component.text("TestPlayer hat für Ja gestimmt und Opfert sich für das Team :cinema:", NamedTextColor.GREEN);
            bk.verify(() -> Bukkit.broadcast(eq(yesMsg)), times(1));
            // Verify squad flag and countdown
            verify(squad, times(1)).setHasVoted(true);
            verify(spyService, times(1)).startCountdown(true);
        }
    }

    @Test
    public void testVoted_SecondVote_Ignored() throws Exception {
        // Prepare spy on service
        EgoService spyService = Mockito.spy(new EgoService(gameState, plugin));
        // Inject currentSquad marked as already voted
        EgoSquad squad = mock(EgoSquad.class);
        when(squad.hasVoted()).thenReturn(true);
        Field squadField = EgoService.class.getDeclaredField("currentSquad");
        squadField.setAccessible(true);
        squadField.set(spyService, squad);

        Player voter = mock(Player.class);
        Location loc = new Location(null, 0, 0, 0);
        try (MockedStatic<FireWorkUtils> fw = mockStatic(FireWorkUtils.class);
             MockedStatic<Bukkit> bk = mockStatic(Bukkit.class)) {
            spyService.voted(voter, false, loc);
            // Nothing should happen
            fw.verifyNoInteractions();
            bk.verifyNoInteractions();
            verify(spyService, never()).startCountdown(anyBoolean());
        }
    }

    @Test
    public void testStartGame_WhenCurrentSquadNotNull_SendsAdminWarningAndReturns() throws NoSuchFieldException, IllegalAccessException {
        // Inject existing squad
        EgoSquad existing = mock(EgoSquad.class);
        Field squadField = EgoService.class.getDeclaredField("currentSquad");
        squadField.setAccessible(true);
        squadField.set(underTest, existing);
        // Mock admins
        Player admin = mock(Player.class);
        when(gameState.getAllOnlineAdmins()).thenReturn(List.of(admin));

        underTest.startGame();

        // Verify warning message
        Component warn = Component.text("Aktuell läuft noch eine Entscheidung warte bis diese vorüber ist!", NamedTextColor.RED, TextDecoration.BOLD);
        verify(admin).sendMessage(eq(warn));
    }

    @Test
    public void testStartGame_HappyPath_ExecutesFlow() throws Exception {
        // Prepare spy to override internals
        EgoService spyService = Mockito.spy(new EgoService(gameState, plugin));
        // Ensure currentSquad initially null
        Field squadField = EgoService.class.getDeclaredField("currentSquad");
        squadField.setAccessible(true);
        squadField.set(spyService, null);
        // Stub initLocations and getRandomEgoSquad to set a non-null squad
        doNothing().when(spyService).initLocations();
        // Create a dummy squad and inject via stub of getRandomEgoSquad
        doAnswer(invocation -> {
            EgoSquad squad = new EgoSquad(Collections.emptyList(), mock(Player.class), false);
            squadField.set(spyService, squad);
            return null;
        }).when(spyService).getRandomEgoSquad();
        // Stub subsequent methods
        doNothing().when(spyService).movePlayerTogether();
        doNothing().when(spyService).moveDecisionMaker();
        // Mock static dispatchCommand
        try (MockedStatic<Bukkit> bk = mockStatic(Bukkit.class)) {
            ConsoleCommandSender console = mock(ConsoleCommandSender.class);
            bk.when(Bukkit::getConsoleSender).thenReturn(console);
            bk.when(() -> Bukkit.dispatchCommand(eq(console), anyString())).thenReturn(true);
            // Mock admins and capture addControls
            Player admin = mock(Player.class);
            when(gameState.getAllOnlineAdmins()).thenReturn(List.of(admin));
            // Spy addControls to verify
            doNothing().when(spyService).addControls(admin);

            spyService.startGame();

            // Verify sequence
            bk.verify(() -> Bukkit.dispatchCommand(eq(console), eq("screeneffect fullscreen BLACK 10 40 30 freeze all")));
            verify(spyService).movePlayerTogether();
            verify(spyService).moveDecisionMaker();
            verify(spyService).addControls(admin);
        }
    }
}
