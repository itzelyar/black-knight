package com.blackknight.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The Black Knight.
 *
 * - He waits, asleep (no AI), on top of his tower. No boss bar yet.
 * - Hit him 1-5 times (random) and he wakes up: boss bar appears and he attacks.
 * - Normal hits do NOTHING to him (his armor clanks).
 * - His big attack is an AXE SLAM: he winds up (watch for the red marks on the ground!) and slams
 *   where you were standing. If you move away in time, he misses and his AXE GETS STUCK in the
 *   ground for 4 seconds. Only then can you damage him.
 * - 50 hearts. Armor = full netherite with Protection IV.
 * - Below half health he gets faster and winds up quicker.
 */
public class BlackKnight extends WitherSkeleton {
    public static final float MAX_HEALTH = 100.0F;          // 50 hearts
    private static final float PROTECTION_IV = 0.36F;        // Protection IV on all armor blocks 64% of damage
    private static final double SCALE = 1.6;                 // 1.6x bigger than a normal wither skeleton

    private static final int SLAM_RANGE = 7;                 // starts a slam when you are this close
    private static final int WINDUP_TICKS = 25;              // 1.25 s warning before the slam
    private static final int WINDUP_TICKS_ENRAGED = 17;
    private static final double SLAM_RADIUS = 2.3;           // the slam hits everything this close to the marked spot
    private static final float SLAM_DAMAGE = 16.0F;
    private static final int STUCK_TICKS = 80;               // axe stuck in the ground: 4 s to hit him
    private static final int SLAM_COOLDOWN = 70;
    private static final int LEASH = 12;                     // he doesn't wander further than this from his spot

    private final ServerBossEvent bossBar;
    private final int hitsToWake;
    private int hitsTaken;

    private int slamCooldown = 40;
    private int windup;
    private Vec3 slamTarget;
    private int stuckTicks;
    private boolean enraged;
    private Vec3 home;

    public BlackKnight(EntityType<? extends WitherSkeleton> type, Level level) {
        super(type, level);
        this.bossBar = new ServerBossEvent(Mth.createInsecureUUID(this.random),
                Component.translatable("entity.blackknight.black_knight"),
                BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
        this.hitsToWake = 1 + this.random.nextInt(5);
        this.setPersistenceRequired();
        this.setNoAi(true); // asleep until woken up (saved with the entity, so he stays asleep after reloading)
        this.xpReward = 500;
        equipGear();
    }

    public static AttributeSupplier.Builder createAttributes() {
        // Armor/toughness come from his netherite armor pieces, exactly like a player in full netherite.
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.ATTACK_DAMAGE, 2.0)          // + the netherite axe he holds
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)   // can't be knocked off his tower
                .add(Attributes.SCALE, SCALE);
    }

    private void equipGear() {
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
        this.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_AXE));
    }

    public boolean isAwake() {
        return !this.isNoAi();
    }

    // ------------------------------------------------------------------ taking damage

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(level, source, amount); // /kill and the void still work
        }
        if (!isAwake()) {
            if (source.getEntity() instanceof Player player) {
                clank(level);
                hitsTaken++;
                if (hitsTaken >= hitsToWake) {
                    wakeUp(level, player);
                }
            }
            return false;
        }
        if (stuckTicks <= 0) {
            clank(level); // armor too strong: nothing happens
            return false;
        }
        // Axe is stuck: he can be hurt. Netherite armor (from his equipment) + Protection IV.
        return super.hurtServer(level, source, amount * PROTECTION_IV);
    }

    private void clank(ServerLevel level) {
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.6F, 1.8F);
        level.sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() * 0.6, getZ(), 8, 0.4, 0.5, 0.4, 0.2);
    }

    private void wakeUp(ServerLevel level, Player player) {
        this.setNoAi(false);
        this.setTarget(player);
        this.home = this.position();
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 0.7F);
        level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.5, getZ(), 40, 0.8, 1.2, 0.8, 0.05);
        refreshBossBarPlayers(level);
    }

    // ------------------------------------------------------------------ fighting

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (windup > 0 || stuckTicks > 0) {
            return false; // busy slamming / pulling the axe out
        }
        return super.doHurtTarget(level, target);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!isAwake()) {
            return;
        }
        if (home == null) {
            home = this.position();
        }
        // always hold the axe (vanilla would give wither skeletons a stone sword)
        if (!this.getMainHandItem().is(Items.NETHERITE_AXE)) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_AXE));
        }
        if (this.tickCount % 20 == 0) {
            refreshBossBarPlayers(level);
        }
        bossBar.setProgress(this.getHealth() / this.getMaxHealth());

        if (!enraged && this.getHealth() <= this.getMaxHealth() / 2) {
            enraged = true;
            this.addEffect(new MobEffectInstance(MobEffects.SPEED, 20 * 60 * 60, 0));
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.0F, 0.6F);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 60, 0.8, 1.2, 0.8, 0.05);
        }
        if (enraged && this.tickCount % 5 == 0) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.3, getZ(), 2, 0.4, 0.1, 0.4, 0.01);
        }

        if (stuckTicks > 0) {
            tickStuck(level);
        } else if (windup > 0) {
            tickWindup(level);
        } else {
            if (slamCooldown > 0) slamCooldown--;
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && slamCooldown <= 0
                    && this.distanceTo(target) <= SLAM_RANGE && this.hasLineOfSight(target)) {
                startWindup(level, target);
            } else if (target == null && this.position().distanceTo(home) > LEASH) {
                this.getNavigation().moveTo(home.x, home.y, home.z, 1.0); // walk back to his spot
            }
        }
    }

    private void startWindup(ServerLevel level, LivingEntity target) {
        windup = enraged ? WINDUP_TICKS_ENRAGED : WINDUP_TICKS;
        slamTarget = target.position();
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 1.5F, 0.5F);
    }

    private void tickWindup(ServerLevel level) {
        windup--;
        freeze();
        this.getLookControl().setLookAt(slamTarget.x, slamTarget.y + 1.0, slamTarget.z);
        // warning marks on the ground where the axe will land: MOVE!
        if (windup % 3 == 0) {
            for (int i = 0; i < 12; i++) {
                double a = Math.PI * 2 * i / 12;
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                        slamTarget.x + Math.cos(a) * SLAM_RADIUS, slamTarget.y + 0.2, slamTarget.z + Math.sin(a) * SLAM_RADIUS,
                        1, 0, 0, 0, 0);
            }
        }
        if (windup == 0) {
            slam(level);
        }
    }

    private void slam(ServerLevel level) {
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        level.playSound(null, slamTarget.x, slamTarget.y, slamTarget.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0F, 0.5F);
        level.playSound(null, slamTarget.x, slamTarget.y, slamTarget.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 0.8F);
        level.sendParticles(ParticleTypes.EXPLOSION, slamTarget.x, slamTarget.y + 0.3, slamTarget.z, 3, 0.6, 0.1, 0.6, 0);

        boolean hitSomeone = false;
        AABB area = new AABB(slamTarget, slamTarget).inflate(SLAM_RADIUS, 2.0, SLAM_RADIUS);
        for (Player player : level.getEntitiesOfClass(Player.class, area, p -> p.isAlive() && !p.isSpectator() && !p.isCreative())) {
            double dx = player.getX() - slamTarget.x;
            double dz = player.getZ() - slamTarget.z;
            if (dx * dx + dz * dz <= SLAM_RADIUS * SLAM_RADIUS) {
                player.hurtServer(level, this.damageSources().mobAttack(this), SLAM_DAMAGE);
                player.push(dx * 0.3, 0.7, dz * 0.3);
                player.hurtMarked = true;
                hitSomeone = true;
            }
        }
        if (hitSomeone) {
            slamCooldown = SLAM_COOLDOWN;
        } else {
            // Missed! The axe is stuck in the ground. Now he can be hurt.
            stuckTicks = STUCK_TICKS;
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_DAMAGE, SoundSource.HOSTILE, 1.5F, 0.5F);
        }
    }

    private void tickStuck(ServerLevel level) {
        stuckTicks--;
        freeze();
        if (slamTarget != null && stuckTicks % 4 == 0) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, slamTarget.x, slamTarget.y + 0.2, slamTarget.z, 2, 0.2, 0.1, 0.2, 0.01);
            level.sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() * 0.6, getZ(), 2, 0.4, 0.4, 0.4, 0.05);
        }
        if (stuckTicks == 0) {
            slamCooldown = SLAM_COOLDOWN;
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 1.0F, 0.6F);
        }
    }

    private void freeze() {
        this.getNavigation().stop();
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(0.0, v.y, 0.0);
    }

    // ------------------------------------------------------------------ boss bar

    private void refreshBossBarPlayers(ServerLevel level) {
        List<ServerPlayer> inRange = new ArrayList<>();
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isSpectator() && player.distanceToSqr(this) <= 48 * 48) {
                inRange.add(player);
            }
        }
        for (ServerPlayer player : List.copyOf(bossBar.getPlayers())) {
            if (!inRange.contains(player)) bossBar.removePlayer(player);
        }
        for (ServerPlayer player : inRange) bossBar.addPlayer(player);
    }

    @Override
    public void die(DamageSource source) {
        // His armor and weapon don't drop: his axe comes from the loot table instead.
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setItemSlot(slot, ItemStack.EMPTY);
        }
        bossBar.removeAllPlayers();
        super.die(source);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        bossBar.removeAllPlayers();
        super.remove(reason);
    }

    @Override
    public void checkDespawn() {
        // bosses never despawn
    }
}
