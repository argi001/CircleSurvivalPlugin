package de.pano.circlesurvivalplugin.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.TitlePart;
import org.bukkit.entity.Player;

import java.time.Duration;

public class TitleUtils {

    public static void sendTitle(Player player, String titleText, String subtitleText, String hexColor) {
        TextColor color = TextColor.fromHexString(hexColor);
        if (color == null) color = TextColor.color(0xffffff); // fallback weiß

        Component title = Component.text(titleText).color(color);
        Component subtitle = Component.text(subtitleText).color(color);

        player.sendTitlePart(TitlePart.TITLE, title);
        player.sendTitlePart(TitlePart.SUBTITLE, subtitle);
        player.sendTitlePart(TitlePart.TIMES, Title.Times.times(
                Duration.ofMillis(500),
                Duration.ofSeconds(2),
                Duration.ofMillis(500)
        ));
    }
}