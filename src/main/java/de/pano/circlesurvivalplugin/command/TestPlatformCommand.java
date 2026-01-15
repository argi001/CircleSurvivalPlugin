package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.service.PlattformService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class TestPlatformCommand implements CommandExecutor {

    private final PlattformService plattformService;

    public TestPlatformCommand(PlattformService plattformService) {
        this.plattformService = plattformService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        World world = Bukkit.getWorld("circle_world");
        plattformService.getPrecomputedCenters().forEach(center -> {
            world.getBlockAt(center).setType(Material.DIAMOND_BLOCK);
        });


        return true;
    }
}