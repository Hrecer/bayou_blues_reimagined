package com.teamaurora.enhanced_mushrooms.core.other;

import com.teamaurora.enhanced_mushrooms.core.util.EMUtil;
import com.teamaurora.enhanced_mushrooms.core.registry.EMItems;

public class EMData {
    public static void registerCompostables() {
        EMUtil.registerCompostable(EMItems.ROASTED_MUSHROOMS.get(), 0.85F);
    }
}
