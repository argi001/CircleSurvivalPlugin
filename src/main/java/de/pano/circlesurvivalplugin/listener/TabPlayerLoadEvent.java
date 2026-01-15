package de.pano.circlesurvivalplugin.listener;

import de.pano.circlesurvivalplugin.service.ChatUserService;
import de.pano.circlesurvivalplugin.util.LuckPermsUtils;
import me.neznamy.tab.api.TabAPI;
import me.neznamy.tab.api.TabPlayer;
import me.neznamy.tab.api.event.player.PlayerLoadEvent;
import org.bukkit.entity.Player;

public class TabPlayerLoadEvent {
    private final ChatUserService chatUserService;

    public TabPlayerLoadEvent(ChatUserService chatUserService) {
        this.chatUserService = chatUserService;
    }

    public void handle(PlayerLoadEvent event) {
        TabPlayer player = event.getPlayer();
        var nameTageManager = TabAPI.getInstance().getNameTagManager();
        var tabManager = TabAPI.getInstance().getTabListFormatManager();
        var twitchUser = chatUserService.getTwitchUser((Player) player.getPlayer());
        if (nameTageManager != null && tabManager != null) {
            if (LuckPermsUtils.isAdmin(player.getUniqueId())) {
                nameTageManager.setPrefix(player, "%img_admin% ");
                tabManager.setPrefix(player, "%img_admin% ");
                return;
            }
            if (twitchUser.isPresent()) {
                if (twitchUser.get().getHasSubscription() == 1) {
                    nameTageManager.setPrefix(player, "%img_sub% ");
                    tabManager.setPrefix(player, "%img_sub% ");
                } else {
                    nameTageManager.setPrefix(player, "%img_player% ");
                    tabManager.setPrefix(player, "%img_player% ");
                }
                nameTageManager.setSuffix(player, " &r&9[" + twitchUser.get().getGetTwitchName() + "]");
                tabManager.setSuffix(player, " &r&9[" + twitchUser.get().getGetTwitchName() + "]");
                return;
            }
            nameTageManager.setPrefix(player, "%img_player% ");
        }
    }
}
