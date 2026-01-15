package de.pano.circlesurvivalplugin.command;

import de.pano.circlesurvivalplugin.service.VoteService;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Arrays;

public class VoteCommand implements CommandExecutor {

    private final VoteService voteService;

    public VoteCommand(VoteService voteService) {
        this.voteService = voteService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) return false;
        switch (args[0].toLowerCase()) {
            case "start" -> {
                if (args.length < 2) return false;

                String question = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                voteService.startVote(question);
            }
            case "stop" -> {
                voteService.stopVote();
            }
            case "reveal" -> {
                voteService.revealResults();
            }
            default -> {
                return false;
            }
        }
        return true;
    }


}
