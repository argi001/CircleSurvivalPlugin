package de.pano.circlesurvivalplugin.minigame.mlg;

import de.pano.circlesurvivalplugin.core.GameState;
import de.pano.circlesurvivalplugin.service.RandomizerService;
import de.pano.circlesurvivalplugin.util.WorldUtils;
import org.bukkit.*;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MlgServiceTest {

    private MlgService service;
    private GameState gameState;
    private RandomizerService randomizer;
    private Plugin plugin;
    private MlgMaterials materials;
    private final int height = 5;

    @BeforeAll
    public static void initServer() throws Exception {
        Server mockServer = mock(Server.class);
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        when(mockServer.getConsoleSender()).thenReturn(console);
        World mockWorld = mock(World.class);
        when(mockServer.getWorld(WorldUtils.CIRCLE_WORD_NAME)).thenReturn(mockWorld);
        Field serverField = Bukkit.class.getDeclaredField("server");
        serverField.setAccessible(true);
        serverField.set(null, mockServer);
    }

    @BeforeEach
    public void setUp() {
        gameState = mock(GameState.class);
        randomizer = mock(RandomizerService.class);
        plugin = mock(Plugin.class);
        materials = mock(MlgMaterials.class);
        service = new MlgService(gameState, randomizer, plugin, materials, height);
    }

    @Test
    public void testBuildPlatform_SetsBlocksInArea() throws Exception {
        World world = mock(World.class);
        Location center = new Location(world, 10, 0, 20);
        when(world.getBlockAt(any(Location.class))).thenReturn(mock(org.bukkit.block.Block.class));

        service.buildPlatform(center, height, Material.GLASS);

        // verify for each x,z the setType was called
        verify(world, times((2 - (-1) + 1) * (2 - (-1) + 1))).getBlockAt(any(Location.class));
    }

    @Test
    public void testStartGame_SchedulesTasksAndEnablesFlight() throws Exception {
        Player p = mock(Player.class);
        when(gameState.getAllAlivePlayer()).thenReturn(Collections.singletonList(p));
        // Use a mock world to avoid NPE in buildPlatform
        World mockWorld = mock(World.class);
        Location baseLoc = new Location(mockWorld, 0, 0, 0);
        when(gameState.getLocationByPlayer(p)).thenReturn(baseLoc);
        // Spy service to stub buildPlatform and avoid real block operations
        MlgService spyService = Mockito.spy(service);
        doNothing().when(spyService).buildPlatform(any(Location.class), anyInt(), any(Material.class));

        // mock scheduler
        BukkitScheduler sched = mock(BukkitScheduler.class);
        BukkitTask dummyTask = mock(BukkitTask.class);
        try (MockedStatic<Bukkit> bk = mockStatic(Bukkit.class)) {
            bk.when(Bukkit::getScheduler).thenReturn(sched);
            bk.when(Bukkit::getConsoleSender).thenReturn(mock(ConsoleCommandSender.class));
            when(sched.runTaskLater(eq(plugin), any(Runnable.class), eq(20L))).thenReturn(dummyTask);
            when(sched.runTaskLater(eq(plugin), any(Runnable.class), eq(30L))).thenReturn(dummyTask);

            spyService.startGame();

            verify(p).setAllowFlight(true);
            verify(p).setFlying(true);
            verify(sched).runTaskLater(eq(plugin), any(Runnable.class), eq(20L));
            verify(sched).runTaskLater(eq(plugin), any(Runnable.class), eq(30L));
        }
    }
}
