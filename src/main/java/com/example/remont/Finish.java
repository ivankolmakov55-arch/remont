package com.example.remont;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** Состояние отделки стены. */
public enum Finish implements StringRepresentable {
    CUT, CHASED, PLASTER,
    WHITE, ORANGE, MAGENTA, LIGHT_BLUE, YELLOW, LIME, PINK, GRAY,
    LIGHT_GRAY, CYAN, PURPLE, BLUE, BROWN, GREEN, RED, BLACK;

    /** Есть ли на стене штукатурка или краска. */
    public boolean isCoated() {
        return this != CUT && this != CHASED;
    }

    public boolean isPaint() {
        return ordinal() > PLASTER.ordinal();
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
