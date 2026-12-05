package com.example.modobozu;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // 0 = sidebar layout, 1 = centered layout, 2 = vanilla title screen
    public static final ModConfigSpec.IntValue MENU_MODE = BUILDER
            .comment("Title screen mode. 0 = Mod Obozu sidebar, 1 = Mod Obozu centered, 2 = vanilla.")
            .defineInRange("menuMode", 0, 0, 2);

    public static final ModConfigSpec SPEC = BUILDER.build();
}