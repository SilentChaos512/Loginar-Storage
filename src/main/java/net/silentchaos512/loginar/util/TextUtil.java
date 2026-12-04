package net.silentchaos512.loginar.util;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.silentchaos512.lib.util.Color;

public final class TextUtil {
    private TextUtil() {throw new IllegalAccessError("Utility class");}

    public static MutableComponent translate(String prefix, String suffix) {
        return Component.translatable(prefix + ".loginar." + suffix);
    }

    public static MutableComponent translate(String prefix, String suffix, Object... args) {
        return Component.translatable(prefix + ".loginar." + suffix, args);
    }

    public static MutableComponent misc(String key, Object... args) {
        return translate("misc", key, args);
    }

    public static MutableComponent keyBinding(KeyMapping keyBinding) {
        return misc("key", keyBinding.getTranslatedKeyMessage());
    }

    public static MutableComponent withColor(MutableComponent text, int color) {
        return text.withStyle(text.getStyle().withColor(net.minecraft.network.chat.TextColor.fromRgb(color & 0xFFFFFF)));
    }

    public static MutableComponent withColor(MutableComponent text, Color color) {
        return withColor(text, color.getColor());
    }

    public static MutableComponent withColor(MutableComponent text, ChatFormatting color) {
        var textColor = net.minecraft.network.chat.TextColor.fromLegacyFormat(color);
        int colorCode = textColor != null ? textColor.getValue() : Color.VALUE_WHITE;
        return withColor(text, colorCode);
    }
}
