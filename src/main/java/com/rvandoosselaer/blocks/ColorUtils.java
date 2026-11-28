package com.rvandoosselaer.blocks;

import com.jme3.math.ColorRGBA;
import lombok.NonNull;

/**
 * Helper methods to convert block colors from and to a hexadecimal string representation.
 * Supported formats are {@code RRGGBB} and {@code RRGGBBAA}, optionally prefixed with {@code #}.
 * The channels are stored as-is (no sRGB conversion is applied).
 *
 * @author rvandoosselaer
 */
public final class ColorUtils {

    private ColorUtils() {
    }

    /**
     * Parse a hex color string.
     *
     * @param hex color in the format (#)RRGGBB or (#)RRGGBBAA
     * @return the color
     * @throws IllegalArgumentException when the string is not a valid color
     */
    public static ColorRGBA fromHex(@NonNull String hex) {
        String value = hex.trim();
        if (value.startsWith("#")) {
            value = value.substring(1);
        }
        if (value.length() != 6 && value.length() != 8) {
            throw new IllegalArgumentException("Invalid color specified: " + hex + ". Expected format: #RRGGBB or #RRGGBBAA");
        }
        try {
            float r = Integer.parseInt(value.substring(0, 2), 16) / 255f;
            float g = Integer.parseInt(value.substring(2, 4), 16) / 255f;
            float b = Integer.parseInt(value.substring(4, 6), 16) / 255f;
            float a = value.length() == 8 ? Integer.parseInt(value.substring(6, 8), 16) / 255f : 1f;
            return new ColorRGBA(r, g, b, a);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid color specified: " + hex + ". Expected format: #RRGGBB or #RRGGBBAA", e);
        }
    }

    /**
     * Converts the color to a hex string.
     *
     * @param color to convert
     * @return the color in the format #RRGGBBAA
     */
    public static String toHex(@NonNull ColorRGBA color) {
        return String.format("#%02X%02X%02X%02X", toByte(color.r), toByte(color.g), toByte(color.b), toByte(color.a));
    }

    private static int toByte(float value) {
        return Math.round(Math.max(0f, Math.min(1f, value)) * 255f);
    }

}
