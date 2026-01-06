package me.msls1441.lpcitemshow;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Utils {

    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    public static String colorize(String message) {
        if (message == null) return "";
        return ChatColor.translateAlternateColorCodes('&', translateHexColorCodes(message));
    }

    public static String translateHexColorCodes(String message) {
        final char colorChar = ChatColor.COLOR_CHAR;
        final Matcher matcher = HEX_PATTERN.matcher(message);
        final StringBuffer buffer = new StringBuffer(message.length() + 4 * 8);

        while (matcher.find()) {
            final String group = matcher.group(1);
            matcher.appendReplacement(buffer, colorChar + "x"
                    + colorChar + group.charAt(0) + colorChar + group.charAt(1)
                    + colorChar + group.charAt(2) + colorChar + group.charAt(3)
                    + colorChar + group.charAt(4) + colorChar + group.charAt(5));
        }
        return matcher.appendTail(buffer).toString();
    }

    public static void sendMessage(CommandSender sender, String messageKey) {
        String prefix = LPCItemShow.getInstance().getConfig().getString("messages.prefix", "&8[&b展示&d系统&8] ");
        sender.sendMessage(colorize(prefix + messageKey));
    }

    // 将带有 legacy 颜色代码的字符串转换为 Adventure Component
    public static Component toComponent(String legacyText) {
        return LegacyComponentSerializer.legacySection().deserialize(colorize(legacyText));
    }
}
