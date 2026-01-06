package me.msls1441.lpcitemshow;

import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.luckperms.api.cacheddata.CachedMetaData;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ChatListener implements Listener {

    private final LPCItemShow plugin;
    private static final Pattern HEX_CHECK_PATTERN = Pattern.compile("^&#[A-Fa-f0-9]{6}$");

    public ChatListener(LPCItemShow plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage();
        String itemPlaceholder = plugin.getConfig().getString("item-placeholder", "[item]");

        // 1. 获取 LuckPerms 数据
        CachedMetaData metaData = plugin.getLuckPerms().getPlayerAdapter(Player.class).getMetaData(player);
        String group = metaData.getPrimaryGroup();

        // 2. 获取格式配置
        String formatConfig = plugin.getConfig().getString("group-formats." + group);
        if (formatConfig == null) {
            formatConfig = plugin.getConfig().getString("chat-format", "{prefix}{name}&r: {message}");
        }

        // 3. 替换基础变量
        String format = formatConfig
                .replace("{prefix}", metaData.getPrefix() != null ? metaData.getPrefix() : "")
                .replace("{suffix}", metaData.getSuffix() != null ? metaData.getSuffix() : "")
                .replace("{prefixes}", metaData.getPrefixes().keySet().stream().map(key -> metaData.getPrefixes().get(key)).collect(Collectors.joining()))
                .replace("{suffixes}", metaData.getSuffixes().keySet().stream().map(key -> metaData.getSuffixes().get(key)).collect(Collectors.joining()))
                .replace("{world}", player.getWorld().getName())
                .replace("{name}", player.getName())
                .replace("{displayname}", player.getDisplayName())
                .replace("{username-color}", metaData.getMetaValue("username-color") != null ? metaData.getMetaValue("username-color") : "")
                .replace("{message-color}", metaData.getMetaValue("message-color") != null ? metaData.getMetaValue("message-color") : "");

        // 4. PlaceholderAPI 支持
        if (plugin.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            format = PlaceholderAPI.setPlaceholders(player, format);
        }
        
        // 5. 颜色处理 (Legacy & Hex)
        format = Utils.colorize(format);

        // 6. 检查是否包含物品展示 (忽略颜色代码)
        String strippedMessage = stripColorCodes(message);
        if (strippedMessage.contains(itemPlaceholder) && player.hasPermission("lpcitemshow.use")) {
            ItemStack item = player.getInventory().getItemInMainHand();
            if (item.getType() != Material.AIR) {
                // 取消原事件，改为手动广播 Component
                event.setCancelled(true);
                broadcastItemMessage(player, format, message, item, itemPlaceholder);
                return;
            }
        }

        // 7. 普通消息处理 (使用 LPC 逻辑)
        // 处理消息颜色权限
        String formattedMessage = message;
        if (player.hasPermission("lpcitemshow.colorcodes") && player.hasPermission("lpcitemshow.rgbcodes")) {
            formattedMessage = Utils.colorize(message);
        } else if (player.hasPermission("lpcitemshow.colorcodes")) {
            formattedMessage = Utils.colorize(message); // 这里简化处理，Utils.colorize 包含了 Hex
        } else if (player.hasPermission("lpcitemshow.rgbcodes")) {
            formattedMessage = Utils.translateHexColorCodes(message);
        }

        // 转义 % 以防止 String.format 错误
        event.setFormat(format.replace("{message}", formattedMessage.replace("%", "%%")));
    }

    private void broadcastItemMessage(Player player, String formatTemplate, String originalMessage, ItemStack item, String placeholder) {
        // 构建组件
        
        String[] parts = formatTemplate.split("\\{message\\}");
        Component prefixComp = parts.length > 0 ? Utils.toComponent(parts[0]) : Component.empty();
        Component suffixComp = parts.length > 1 ? Utils.toComponent(parts[1]) : Component.empty();

        // 处理玩家输入的消息，将 [item] 替换为组件
        Component messageComp = Component.empty();
        
        // 使用忽略颜色的分割逻辑
        List<StringPart> msgParts = splitMessage(originalMessage, placeholder);
        Component itemComp = getItemComponent(item);

        for (StringPart part : msgParts) {
            if (part.isPlaceholder) {
                messageComp = messageComp.append(itemComp);
            } else {
                // 添加文本部分 (处理颜色权限)
                String partText = part.text;
                if (player.hasPermission("lpcitemshow.colorcodes")) {
                    partText = Utils.colorize(partText);
                }
                messageComp = messageComp.append(Utils.toComponent(partText));
            }
        }

        // 组合最终组件
        Component finalComponent = prefixComp.append(messageComp).append(suffixComp);

        // 广播
        plugin.getServer().sendMessage(finalComponent);
    }

    // --- Helper Methods for Color Handling ---

    private static class StringPart {
        String text;
        boolean isPlaceholder;
        public StringPart(String text, boolean isPlaceholder) {
            this.text = text;
            this.isPlaceholder = isPlaceholder;
        }
    }

    private String stripColorCodes(String message) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < message.length(); ) {
            int jump = getSkipLength(message, i);
            if (jump > 0) {
                i += jump;
                continue;
            }
            sb.append(message.charAt(i));
            i++;
        }
        return sb.toString();
    }

    private List<StringPart> splitMessage(String message, String placeholder) {
        List<StringPart> parts = new ArrayList<>();
        
        StringBuilder stripped = new StringBuilder();
        int[] originalIndices = new int[message.length() + 1];
        int strippedIdx = 0;
        
        // 1. Build stripped string and index map
        for (int i = 0; i < message.length(); ) {
            char c = message.charAt(i);
            
            // Try to match color codes to skip
            int jump = getSkipLength(message, i);
            if (jump > 0) {
                i += jump;
                continue;
            }
            
            originalIndices[strippedIdx] = i;
            stripped.append(c);
            strippedIdx++;
            i++;
        }
        originalIndices[strippedIdx] = message.length(); // End sentinel
        
        String strippedStr = stripped.toString();
        int lastEnd = 0;
        int matchStart = strippedStr.indexOf(placeholder);
        
        while (matchStart != -1) {
            int matchEnd = matchStart + placeholder.length();
            
            int origStart = originalIndices[matchStart];
            int origEnd = originalIndices[matchEnd];
            
            // Add text before placeholder
            if (origStart > lastEnd) {
                parts.add(new StringPart(message.substring(lastEnd, origStart), false));
            }
            
            // Add placeholder indicator
            parts.add(new StringPart(placeholder, true)); 
            
            lastEnd = origEnd;
            matchStart = strippedStr.indexOf(placeholder, matchEnd);
        }
        
        // Add remaining text
        if (lastEnd < message.length()) {
            parts.add(new StringPart(message.substring(lastEnd), false));
        }
        
        return parts;
    }

    private int getSkipLength(String message, int index) {
        if (index >= message.length()) return 0;
        char c = message.charAt(index);
        
        // Check §x§.§.§.§.§.§. (Paper/Spigot Hex)
        if (c == '§' && index + 1 < message.length() && Character.toLowerCase(message.charAt(index+1)) == 'x') {
             if (index + 13 < message.length()) {
                 boolean isHex = true;
                 for (int k = 0; k < 6; k++) {
                     if (message.charAt(index + 2 + k*2) != '§') { isHex = false; break; }
                 }
                 if (isHex) return 14;
             }
        }
        
        // Check §. (Legacy)
        if (c == '§' && index + 1 < message.length()) {
            return 2;
        }

        // Check &#RRGGBB (User Hex)
        if (c == '&' && index + 7 < message.length() && message.charAt(index+1) == '#') {
            if (HEX_CHECK_PATTERN.matcher(message.substring(index, index+8)).matches()) {
                return 8;
            }
        }
        
        // Check &. (Alt Color)
        if (c == '&' && index + 1 < message.length()) {
             char next = message.charAt(index+1);
             if ((next >= '0' && next <= '9') || (next >= 'a' && next <= 'f') || (next >= 'k' && next <= 'o') || next == 'r') {
                 return 2;
             }
        }
        
        return 0;
    }

    private Component getItemComponent(ItemStack item) {
        boolean showAmount = plugin.getConfig().getBoolean("show-amount", true);
        String sColor = plugin.getConfig().getString("colors.bracket", "aaaaaa");
        String xColor = plugin.getConfig().getString("colors.x", "ffffff");
        String nColor = plugin.getConfig().getString("colors.amount", "ffffff");

        Component itemDisplay;
        ItemMeta meta = item.getItemMeta();

        // 获取物品显示名称
        Component displayName;
        if (meta != null && meta.hasDisplayName()) {
             // 尝试从 displayName 获取 Component，如果 API 不支持则回退到 legacy
             // 这里的 meta.displayName() 是 Paper API (Adventure)
             try {
                 displayName = meta.displayName();
                 if (displayName == null) displayName = Component.text(meta.getDisplayName());
             } catch (NoSuchMethodError e) {
                 displayName = Component.text(meta.getDisplayName());
             }
        } else {
             // 原版翻译键
             displayName = Component.translatable(item.getType().getTranslationKey());
             // 简单处理稀有度颜色 (简化版，模仿 LiteItemShowX)
             TextColor rarityColor = getRarityColor(item);
             displayName = displayName.color(rarityColor);
        }

        Component bracketLeft = Component.text("[", TextColor.color(Integer.parseInt(sColor, 16)));
        Component bracketRight = Component.text("]", TextColor.color(Integer.parseInt(sColor, 16)));

        if (showAmount && item.getAmount() > 1) {
            Component xComp = Component.text(" x", TextColor.color(Integer.parseInt(xColor, 16)));
            Component amountComp = Component.text(item.getAmount(), TextColor.color(Integer.parseInt(nColor, 16)));
            
            itemDisplay = bracketLeft
                    .append(displayName)
                    .append(xComp)
                    .append(amountComp)
                    .append(bracketRight);
        } else {
            itemDisplay = bracketLeft
                    .append(displayName)
                    .append(bracketRight);
        }

        // 添加 Hover 事件 (显示物品 NBT)
        // 1.20+ Paper 推荐使用 asHoverEvent, 但为了兼容性使用 item_show
        try {
             return itemDisplay.hoverEvent(item.asHoverEvent());
        } catch (NoSuchMethodError e) {
             // 旧版兼容 (如果需要)
             return itemDisplay.hoverEvent(HoverEvent.showItem(Key.key("minecraft", item.getType().getKey().getKey()), item.getAmount()));
        }
    }

    private TextColor getRarityColor(ItemStack item) {
        Material type = item.getType();
        if (item.getEnchantments().size() > 0) return TextColor.color(0x55FFFF); // Aqua
        // 简单列表，实际可以更完善
        if (type == Material.DRAGON_EGG || type == Material.ENCHANTED_GOLDEN_APPLE) return TextColor.color(0xFF55FF); // Light Purple
        if (type == Material.GOLDEN_APPLE || type == Material.BEACON) return TextColor.color(0x55FFFF); // Aqua
        return TextColor.color(0xFFFFFF); // White
    }
}
