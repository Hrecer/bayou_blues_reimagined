package com.teamaurora.enhanced_mushrooms.core.other;

import com.teamaurora.bayou_blues.common.util.ModUtil;
import com.teamaurora.enhanced_mushrooms.core.registry.EMItems;

public class EMData {
    public static void registerCompostables() {
        ModUtil.registerCompostable(EMItems.ROASTED_MUSHROOMS.get(), 0.85F);
    }
}
