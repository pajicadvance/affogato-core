package me.pajic.affogatocore.integration;

import me.pajic.simple_smithing_overhaul.compat.penchant.PenchantLevelUps;

public class SSOCompat {

    public static boolean penchantLevelUpsRequireXp() {
        return PenchantLevelUps.isEnabled();
    }
}
