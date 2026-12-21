package me.pajic.affogatocore.pack;

import me.pajic.affogatocore.AffogatoCoreClient;
import me.pajic.affogatocore.CompatFlags;

public class ModAssetPacks {

    public static void init() {
        if (AffogatoCoreClient.CONFIG.langOverrides.get()) {
            PackUtil.registerPersistentPack("lang_overrides", "Language overrides");
        }
        if (AffogatoCoreClient.CONFIG.holdMyItemsStabAnimations.get() && CompatFlags.HOLD_MY_ITEMS_LOADED) {
            PackUtil.registerPersistentPack("hmi_stab_animations", "Hold My Items stab animations");
        }
    }
}
