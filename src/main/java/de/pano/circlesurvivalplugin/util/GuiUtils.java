package de.pano.circlesurvivalplugin.util;

import dev.lone.itemsadder.api.CustomStack;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class GuiUtils {
    public static final String NAMESPACE = "circlesurvival";
    public static final String CONTROL_ACTION = "control_action";

    public static ItemStack getControlItem(String customId, String displayName) {
        return getControlItem(customId, displayName, null);
    }

    public static ItemStack getControlItem(String customId, String displayName, String keyId) {
        CustomStack custom = CustomStack.getInstance(customId);
        if (custom == null) return null;

        ItemStack item = custom.getItemStack();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        meta.displayName(Component.text(displayName));

        if (keyId != null) {
            // Eindeutiger Schlüssel setzen
            NamespacedKey key = new NamespacedKey(NAMESPACE, CONTROL_ACTION);
            meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, keyId);
        }

        item.setItemMeta(meta);
        return item;
    }
}
