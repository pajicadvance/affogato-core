package me.pajic.affogatocore.performance;

import me.pajic.affogatocore.AffogatoCore;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.TicketType;

public class ModTicketTypes {

    public static final TicketType UNVERIFIED_MOVE = Registry.register(
            BuiltInRegistries.TICKET_TYPE,
            AffogatoCore.id("unverified_move"),
            new TicketType(TicketType.NO_TIMEOUT, TicketType.FLAG_LOADING)
    );

    private ModTicketTypes() {}

    public static void init() {}
}
