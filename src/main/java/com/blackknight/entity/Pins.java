package com.blackknight.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.LogicalSide;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * "Pinned": a player stabbed by a Shadow Servant can't move for 3 seconds.
 * While pinned, everything the Black Knight does to them hits 1.5x harder.
 */
public final class Pins {
    public static final int PIN_TICKS = 60;          // 3 seconds
    public static final float KNIGHT_BONUS = 1.5F;   // extra damage from the Black Knight while pinned

    private record Pin(Vec3 pos, long until) {}
    private static final Map<UUID, Pin> PINNED = new ConcurrentHashMap<>();

    private Pins() {}

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(Pins::onPlayerTick);
        LivingDamageEvent.BUS.addListener(Pins::onDamage);
    }

    public static void pin(Player player, long gameTime) {
        PINNED.put(player.getUUID(), new Pin(player.position(), gameTime + PIN_TICKS));
    }

    public static boolean isPinned(LivingEntity entity) {
        Pin pin = PINNED.get(entity.getUUID());
        return pin != null && entity.level().getGameTime() < pin.until();
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        Player player = event.player();
        if (event.side() != LogicalSide.SERVER || !(player.level() instanceof ServerLevel level)) return;
        Pin pin = PINNED.get(player.getUUID());
        if (pin == null) return;
        if (level.getGameTime() >= pin.until() || !player.isAlive()) {
            PINNED.remove(player.getUUID());
            return;
        }
        // hold them where they were stabbed
        if (player.position().distanceToSqr(pin.pos()) > 0.01) {
            player.teleportTo(pin.pos().x, pin.pos().y, pin.pos().z);
        }
        player.setDeltaMovement(Vec3.ZERO);
        if (player.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0, player.getZ(), 2, 0.3, 0.5, 0.3, 0.01);
        }
    }

    private static void onDamage(LivingDamageEvent event) {
        if (event.getSource().getEntity() instanceof BlackKnight && isPinned(event.getEntity())) {
            event.setAmount(event.getAmount() * KNIGHT_BONUS);
        }
    }
}
