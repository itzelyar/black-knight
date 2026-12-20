package com.blackknight.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The Black Knight.
 *
 * - He waits, asleep (no AI), on top of his tower. No boss bar yet.
 * - Hit him 1-5 times (random) and he wakes up: boss bar appears and he attacks.
 * - Normal hits do NOTHING to him (his armor clanks). He can only be hurt while he is
 *   VULNERABLE: bent over with his axe in the ground. Every attack except the Ground Rupture
 *   gives you a chance to make him vulnerable:
 *
 *   1. AXE SLAM     (close)  winds up over his head, red marks show where it lands. Dodge it and his
 *                            axe gets stuck in the ground for 4 s.
 *   2. SHADOW CHARGE (far)   scrapes the ground, then charges in a straight line. If he misses and runs
 *                            into a wall (like the battlements), he is stunned for 3 s.
 *   3. WHIRLWIND    (close)  spins with his axe out for 1.5 s, hitting everything around him.
 *                            Afterwards he is dizzy for 2 s.
 *   4. GROUND RUPTURE (any)  drives his axe into the floor and sends a soul-fire shockwave along the
 *                            ground toward you (3 of them in phase 2). Step sideways! No opening.
 *   5. SUMMON       (any)    raises his axe and calls Shadow Servants (ghosts that teleport behind you
 *                            and stab/pin you): 5, then 10 once he lost half his health, 20 once he lost 3/4.
 *   6. GRAB         (close)  picks you (or a mob) up and holds you in the air. Hit him 5-15 times to break free:
 *                            he staggers (vulnerable 2.5 s). Too slow and he slams you into the ground.
 *
 * - 50 hearts. Armor = full netherite with Protection IV.
 * - Below half health (phase 2) he is faster and attacks more often.
 * - Looks: his own model and texture (client/BlackKnightModel). The axe is part of the model.
 */
/* He also fights other mobs: hostile mobs and iron golems nearby, and anything that attacks him. His attacks hit them too. */
public class BlackKnight extends WitherSkeleton {
    public static final float MAX_HEALTH = 100.0F;          // 50 hearts
    private static final float PROTECTION_IV = 0.36F;        // Protection IV on all armor blocks 64% of damage
    private static final double SCALE = 1.6;                 // 1.6x bigger
    private static final int LEASH = 12;                     // he doesn't wander further than this from his spot

    // Pose shown by the model (synced to everyone's game so they see the same animation)
    public static final int POSE_NORMAL = 0;
    public static final int POSE_WINDUP = 1;
    public static final int POSE_STUCK = 2;   // vulnerable: bent over, axe in the ground
    public static final int POSE_ASLEEP = 3;
    public static final int POSE_CHARGE = 4;
    public static final int POSE_SPIN = 5;
    public static final int POSE_STAB = 6;
    public static final int POSE_GRAB = 7;    // holding a player up in the air
    private static final EntityDataAccessor<Integer> DATA_POSE =
            SynchedEntityData.defineId(BlackKnight.class, EntityDataSerializers.INT);

    /** What he is doing right now. */
    private enum Attack { NONE, SLAM, CHARGE, WHIRLWIND, RUPTURE, SUMMON, GRAB }

    private final ServerBossEvent bossBar;
    private final int hitsToWake;
    private int hitsTaken;

    private Attack attack = Attack.NONE;
    private int attackTicks;          // ticks spent in the current attack
    private int attackCooldown = 40;  // ticks until he may start another attack
    private int vulnerableTicks;      // > 0: he can be hurt
    private boolean enraged;
    private Vec3 home;

    // per-attack data
    private Vec3 slamTarget;
    private Vec3 chargeDir;
    private final List<Vec3> ruptureDirs = new ArrayList<>();
    private Vec3 ruptureOrigin;
    private final Set<UUID> alreadyHit = new HashSet<>();
    private int summonCooldown = 200;
    private long lastServantStab = -10000;   // all his servants share one stab cooldown
    private UUID grabbed;                     // player he is holding up (GRAB attack)
    private int grabHitsToFree;
    private int grabHitsTaken;

    public BlackKnight(EntityType<? extends WitherSkeleton> type, Level level) {
        super(type, level);
        this.bossBar = new ServerBossEvent(Mth.createInsecureUUID(this.random),
                Component.translatable("entity.blackknight.black_knight"),
                BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
        this.hitsToWake = 1 + this.random.nextInt(5);
        this.setPersistenceRequired();
        this.setNoAi(true); // asleep until woken up (saved with the entity, so he stays asleep after reloading)
        this.xpReward = 500;
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_AXE));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_POSE, POSE_NORMAL);
    }

    /** Which pose the model should show. */
    public int getKnightPose() {
        if (this.isNoAi()) return POSE_ASLEEP;
        return this.entityData.get(DATA_POSE);
    }

    private void setKnightPose(int pose) {
        if (this.entityData.get(DATA_POSE) != pose) this.entityData.set(DATA_POSE, pose);
    }

    public static AttributeSupplier.Builder createAttributes() {
        // Armor 20 + toughness 12 = exactly what a full set of netherite armor gives a player.
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.ARMOR, 20.0)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0)
                .add(Attributes.ATTACK_DAMAGE, 2.0)          // + the netherite axe he holds
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)   // can't be knocked off his tower
                .add(Attributes.SCALE, SCALE);
    }

    /** Shadow Servants ask this before stabbing: only one stab per 15 s for the whole group. */
    public boolean tryClaimServantStab(long gameTime) {
        if (gameTime - lastServantStab < 300) return false;
        lastServantStab = gameTime;
        return true;
    }

    public boolean isAwake() {
        return !this.isNoAi();
    }

    // ================================================================== taking damage

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(level, source, amount); // /kill and the void still work
        }
        if (isTeam(source.getEntity())) return false; // his servants can't hurt him
        if (!isAwake()) {
            if (source.getEntity() instanceof LivingEntity attacker) {
                clank(level);
                hitsTaken++;
                if (hitsTaken >= hitsToWake) wakeUp(level, attacker);
            }
            return false;
        }
        if (grabbed != null && source.getEntity() instanceof LivingEntity) {
            // he's holding someone up: hits only count toward breaking free
            grabHitsTaken++;
            clank(level);
            if (grabHitsTaken >= grabHitsToFree) breakFree(level);
            return false;
        }
        if (vulnerableTicks <= 0) {
            clank(level); // armor too strong: nothing happens
            if (source.getEntity() instanceof LivingEntity attacker && canHit(attacker)
                    && (this.getTarget() == null || !this.getTarget().isAlive())) {
                this.setTarget(attacker); // still fights back
            }
            return false;
        }
        // Vulnerable: netherite-level armor (attributes) + Protection IV still apply.
        return super.hurtServer(level, source, amount * PROTECTION_IV);
    }

    private void clank(ServerLevel level) {
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.6F, 1.8F);
        level.sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() * 0.6, getZ(), 8, 0.4, 0.5, 0.4, 0.2);
    }

    private void wakeUp(ServerLevel level, LivingEntity attacker) {
        this.setNoAi(false);
        this.setTarget(attacker);
        this.home = this.position();
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 0.7F);
        level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.5, getZ(), 40, 0.8, 1.2, 0.8, 0.05);
        refreshBossBarPlayers(level);
    }

    // ================================================================== main loop

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (attack != Attack.NONE || vulnerableTicks > 0) return false; // busy
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.removeEffect(MobEffects.WITHER); // he's a knight, not a wither skeleton: no wither effect
        }
        return hit;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!isAwake()) return;
        if (home == null) home = this.position();
        if (!this.getMainHandItem().is(Items.NETHERITE_AXE)) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_AXE));
        }
        if (this.tickCount % 20 == 0) refreshBossBarPlayers(level);
        if (this.tickCount % 20 == 0) findMobTarget(level);
        if (this.getTarget() != null && isTeam(this.getTarget())) this.setTarget(null);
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

        if (vulnerableTicks > 0) {
            tickVulnerable(level);
            return;
        }
        switch (attack) {
            case SLAM -> tickSlam(level);
            case CHARGE -> tickCharge(level);
            case WHIRLWIND -> tickWhirlwind(level);
            case RUPTURE -> tickRupture(level);
            case SUMMON -> tickSummon(level);
            case GRAB -> tickGrab(level);
            case NONE -> chooseAttack(level);
        }
    }

    private void chooseAttack(ServerLevel level) {
        if (attackCooldown > 0) attackCooldown--;
        if (summonCooldown > 0) summonCooldown--;
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            if (this.position().distanceTo(home) > LEASH) this.getNavigation().moveTo(home.x, home.y, home.z, 1.0);
            return;
        }
        if (attackCooldown > 0 || !this.hasLineOfSight(target)) return;
        // 5. SUMMON: sometimes he calls his Shadow Servants instead of attacking
        if (summonCooldown <= 0 && servantsAlive(level) < 3 && this.random.nextFloat() < 0.35F) {
            start(level, Attack.SUMMON, target);
            return;
        }
        double dist = this.distanceTo(target);
        float roll = this.random.nextFloat();
        if (dist <= 4.5) {
            start(level, roll < 0.4 ? Attack.SLAM : roll < 0.62 ? Attack.WHIRLWIND : roll < 0.85 ? Attack.GRAB : Attack.RUPTURE, target);
        } else if (dist <= 7.5) {
            start(level, roll < 0.6 ? Attack.SLAM : Attack.RUPTURE, target);
        } else if (dist <= 22) {
            start(level, roll < 0.6 ? Attack.CHARGE : Attack.RUPTURE, target);
        }
    }

    private void start(ServerLevel level, Attack next, LivingEntity target) {
        attack = next;
        attackTicks = 0;
        alreadyHit.clear();
        switch (next) {
            case SLAM -> {
                slamTarget = target.position();
                setKnightPose(POSE_WINDUP);
                sound(level, SoundEvents.EVOKER_PREPARE_ATTACK, 1.5F, 0.5F);
            }
            case CHARGE -> {
                Vec3 d = target.position().subtract(this.position());
                chargeDir = new Vec3(d.x, 0, d.z).normalize();
                setKnightPose(POSE_CHARGE);
                sound(level, SoundEvents.RAVAGER_ROAR, 1.5F, 0.9F);
            }
            case WHIRLWIND -> {
                setKnightPose(POSE_SPIN);
                sound(level, SoundEvents.EVOKER_PREPARE_ATTACK, 1.5F, 0.8F);
            }
            case GRAB -> {
                setKnightPose(POSE_GRAB);
                sound(level, SoundEvents.RAVAGER_ATTACK, 1.5F, 0.6F);
            }
            case SUMMON -> {
                setKnightPose(POSE_WINDUP);
                sound(level, SoundEvents.EVOKER_PREPARE_SUMMON, 2.0F, 0.6F);
            }
            case RUPTURE -> {
                ruptureOrigin = this.position();
                Vec3 d = target.position().subtract(this.position());
                Vec3 dir = new Vec3(d.x, 0, d.z).normalize();
                ruptureDirs.clear();
                ruptureDirs.add(dir);
                if (enraged) { // a fan of three shockwaves
                    ruptureDirs.add(rotateY(dir, 0.45));
                    ruptureDirs.add(rotateY(dir, -0.45));
                }
                setKnightPose(POSE_WINDUP);
                sound(level, SoundEvents.EVOKER_PREPARE_ATTACK, 1.5F, 0.4F);
            }
            default -> {}
        }
    }

    private void finish(int cooldown) {
        attack = Attack.NONE;
        attackCooldown = enraged ? cooldown / 2 : cooldown;
        setKnightPose(POSE_NORMAL);
    }

    private void becomeVulnerable(ServerLevel level, int ticks) {
        attack = Attack.NONE;
        vulnerableTicks = ticks;
        setKnightPose(POSE_STUCK);
        sound(level, SoundEvents.IRON_GOLEM_DAMAGE, 1.5F, 0.5F);
    }

    private void tickVulnerable(ServerLevel level) {
        vulnerableTicks--;
        freeze();
        if (vulnerableTicks % 4 == 0) {
            level.sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() * 0.6, getZ(), 2, 0.4, 0.4, 0.4, 0.05);
            Vec3 front = this.position().add(this.getForward().scale(2.2));
            level.sendParticles(ParticleTypes.LARGE_SMOKE, front.x, front.y + 0.2, front.z, 2, 0.2, 0.1, 0.2, 0.01);
        }
        if (vulnerableTicks == 0) {
            finish(50);
            sound(level, SoundEvents.ANVIL_PLACE, 1.0F, 0.6F);
        }
    }

    // ------------------------------------------------------------------ 1. axe slam

    private void tickSlam(ServerLevel level) {
        attackTicks++;
        freeze();
        this.getLookControl().setLookAt(slamTarget.x, slamTarget.y + 1.0, slamTarget.z);
        int windup = enraged ? 17 : 25;
        double radius = 2.3;
        if (attackTicks % 3 == 0) ring(level, slamTarget, radius, ParticleTypes.ANGRY_VILLAGER, 12);
        if (attackTicks < windup) return;

        this.swing(InteractionHand.MAIN_HAND);
        level.playSound(null, slamTarget.x, slamTarget.y, slamTarget.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0F, 0.5F);
        level.playSound(null, slamTarget.x, slamTarget.y, slamTarget.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 0.8F);
        level.sendParticles(ParticleTypes.EXPLOSION, slamTarget.x, slamTarget.y + 0.3, slamTarget.z, 3, 0.6, 0.1, 0.6, 0);
        boolean hit = false;
        for (LivingEntity p : playersNear(level, slamTarget, radius, 2.0)) {
            hurtPlayer(level, p, 16.0F, p.position().subtract(slamTarget), 0.3, 0.7);
            hit = true;
        }
        if (hit) finish(70);
        else becomeVulnerable(level, 80); // missed: axe stuck in the ground for 4 s
    }

    // ------------------------------------------------------------------ 2. shadow charge

    private void tickCharge(ServerLevel level) {
        attackTicks++;
        int windup = enraged ? 12 : 18;
        if (attackTicks < windup) {
            freeze();
            this.getLookControl().setLookAt(this.getX() + chargeDir.x, this.getEyeY(), this.getZ() + chargeDir.z);
            if (attackTicks % 2 == 0) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.1, getZ(), 3, 0.4, 0.05, 0.4, 0.02);
            }
            return;
        }
        int dashTick = attackTicks - windup;
        if (dashTick > 26) { // ran out of steam without hitting anything
            finish(60);
            return;
        }
        double speed = enraged ? 1.0 : 0.85;
        this.getNavigation().stop();
        this.setDeltaMovement(chargeDir.x * speed, this.getDeltaMovement().y, chargeDir.z * speed);
        this.setYRot((float) (Mth.atan2(chargeDir.z, chargeDir.x) * Mth.RAD_TO_DEG) - 90.0F);
        this.yBodyRot = this.getYRot();
        level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.0, getZ(), 2, 0.3, 0.5, 0.3, 0.01);
        if (dashTick % 4 == 0) sound(level, SoundEvents.RAVAGER_STEP, 1.2F, 0.7F);

        for (LivingEntity p : playersNear(level, this.position(), 1.8, 2.5)) {
            hurtPlayer(level, p, 14.0F, chargeDir, 1.4, 0.6);
            finish(60);
            return;
        }
        if (dashTick > 2 && this.horizontalCollision) {
            // Slammed into a wall: stunned!
            level.sendParticles(ParticleTypes.EXPLOSION, getX() + chargeDir.x, getY() + 1.5, getZ() + chargeDir.z, 2, 0.3, 0.3, 0.3, 0);
            sound(level, SoundEvents.ANVIL_LAND, 2.0F, 0.6F);
            this.setDeltaMovement(Vec3.ZERO);
            becomeVulnerable(level, 60);
        }
    }

    // ------------------------------------------------------------------ 3. whirlwind

    private void tickWhirlwind(ServerLevel level) {
        attackTicks++;
        freeze();
        int windup = enraged ? 8 : 12;
        double radius = 4.5;
        if (attackTicks < windup) {
            if (attackTicks % 3 == 0) ring(level, this.position(), radius, ParticleTypes.ANGRY_VILLAGER, 16);
            return;
        }
        int spinTick = attackTicks - windup;
        if (spinTick % 6 == 0) {
            sound(level, SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.6F);
            ring(level, this.position().add(0, 1.2, 0), 3.0, ParticleTypes.SWEEP_ATTACK, 8);
            for (LivingEntity p : playersNear(level, this.position(), radius, 2.5)) {
                hurtPlayer(level, p, 8.0F, p.position().subtract(this.position()), 1.2, 0.4);
            }
        }
        if (spinTick >= 30) {
            level.sendParticles(ParticleTypes.POOF, getX(), getY() + 2.5, getZ(), 10, 0.3, 0.2, 0.3, 0.02);
            becomeVulnerable(level, 40); // dizzy for 2 s
        }
    }

    // ------------------------------------------------------------------ 4. ground rupture

    private void tickRupture(ServerLevel level) {
        attackTicks++;
        freeze();
        int windup = enraged ? 14 : 20;
        if (attackTicks < windup) return;
        if (attackTicks == windup) {
            setKnightPose(POSE_STAB);
            sound(level, SoundEvents.ANVIL_LAND, 2.0F, 0.4F);
        }
        int step = (attackTicks - windup) / 2 + 1;   // the wave moves 1 block every 2 ticks
        if ((attackTicks - windup) % 2 == 0 && step <= 18) {
            for (Vec3 dir : ruptureDirs) {
                Vec3 p = ruptureOrigin.add(dir.scale(step + 1));
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y + 0.2, p.z, 6, 0.3, 0.3, 0.3, 0.05);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.1, p.z, 2, 0.2, 0.1, 0.2, 0.01);
                if (step % 3 == 0) level.playSound(null, p.x, p.y, p.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.6F, 1.4F);
                for (LivingEntity pl : playersNear(level, p, 1.4, 2.5)) {
                    if (alreadyHit.add(pl.getUUID())) {
                        hurtPlayer(level, pl, 10.0F, dir, 0.3, 1.0); // launched into the air
                    }
                }
            }
        }
        if (step > 20) finish(60);
    }

    // ------------------------------------------------------------------ 6. grab

    /**
     * He reaches out and picks you up, holding you high in the air in front of him.
     * Hit him 5-15 times (random) to break free: he staggers and becomes vulnerable.
     * If you don't break free within 5 seconds, he slams you into the ground.
     */
    private void tickGrab(ServerLevel level) {
        attackTicks++;
        freeze();
        LivingEntity target = this.getTarget();
        if (grabbed == null) {
            if (attackTicks < 8) return; // reaching out
            if (target != null && canHit(target) && target.getBbWidth() <= 1.5F && target.getBbHeight() <= 3.0F
                    && this.distanceTo(target) <= 4.0) {
                grabbed = target.getUUID();
                grabHitsToFree = 5 + this.random.nextInt(11); // 5..15 hits
                grabHitsTaken = 0;
                sound(level, SoundEvents.ANVIL_PLACE, 1.2F, 0.5F);
            } else {
                finish(30); // missed the grab
            }
            return;
        }
        LivingEntity player = level.getEntity(grabbed) instanceof LivingEntity held ? held : null;
        if (player == null || !player.isAlive() || player.isSpectator()) {
            grabbed = null;
            finish(40);
            return;
        }
        // hold them up high in front of him
        Vec3 hand = this.position().add(this.getForward().scale(2.0)).add(0.0, 2.6, 0.0);
        player.teleportTo(hand.x, hand.y, hand.z);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        if (attackTicks % 20 == 0) player.hurtServer(level, this.damageSources().mobAttack(this), 2.0F);
        if (attackTicks % 4 == 0) level.sendParticles(ParticleTypes.SOUL, hand.x, hand.y + 1.0, hand.z, 2, 0.3, 0.4, 0.3, 0.01);
        // players get 5 s to break free; mobs can't fight back, so they're slammed after 2 s
        if (attackTicks >= 8 + (player instanceof Player ? 100 : 40)) {
            // too slow: slammed into the ground
            Vec3 ground = this.position().add(this.getForward().scale(2.0));
            player.teleportTo(ground.x, this.getY(), ground.z);
            grabbed = null;
            hurtPlayer(level, player, 12.0F, this.getForward(), 0.4, 0.2);
            level.sendParticles(ParticleTypes.EXPLOSION, ground.x, this.getY() + 0.3, ground.z, 2, 0.4, 0.1, 0.4, 0);
            sound(level, SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
            finish(60);
        }
    }

    private void breakFree(ServerLevel level) {
        LivingEntity player = level.getEntity(grabbed) instanceof LivingEntity held ? held : null;
        grabbed = null;
        if (player != null) {
            player.push(this.getForward().x * 0.5, 0.2, this.getForward().z * 0.5);
            player.hurtMarked = true;
        }
        sound(level, SoundEvents.IRON_GOLEM_DAMAGE, 1.5F, 0.7F);
        becomeVulnerable(level, 50); // staggered: your chance to hit him!
    }

    // ------------------------------------------------------------------ 5. summon Shadow Servants

    /** 5 servants; 10 once he has lost half his health; 20 once he has lost three quarters. */
    private int servantCount() {
        float lost = 1.0F - this.getHealth() / this.getMaxHealth();
        if (lost >= 0.75F) return 20;
        if (lost >= 0.5F) return 10;
        return 5;
    }

    private int servantsAlive(ServerLevel level) {
        return level.getEntitiesOfClass(ShadowServant.class, this.getBoundingBox().inflate(40.0), Entity::isAlive).size();
    }

    private void tickSummon(ServerLevel level) {
        attackTicks++;
        freeze();
        if (attackTicks % 2 == 0) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 2.0, getZ(), 12, 1.5, 1.5, 1.5, 0.05);
        }
        if (attackTicks < 30) return;

        LivingEntity target = this.getTarget();
        int count = servantCount();
        int spawned = 0;
        for (int tries = 0; tries < count * 4 && spawned < count; tries++) {
            double angle = this.random.nextDouble() * Math.PI * 2;
            double r = 2.5 + this.random.nextDouble() * 4.0;
            Vec3 pos = this.position().add(Math.cos(angle) * r, 0.0, Math.sin(angle) * r);
            ShadowServant servant = com.blackknight.BlackKnightMod.SHADOW_SERVANT.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
            if (servant == null) break;
            servant.setPos(pos.x, pos.y, pos.z);
            if (!level.noCollision(servant, servant.getBoundingBox())) continue; // no room here, try another spot
            servant.setOwner(this.getUUID());
            if (target != null) servant.setTarget(target);
            level.addFreshEntity(servant);
            level.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 1.5, pos.z, 20, 0.3, 1.0, 0.3, 0.3);
            spawned++;
        }
        sound(level, SoundEvents.ENDERMAN_TELEPORT, 2.0F, 0.5F);
        summonCooldown = 600; // 30 s
        finish(40);
    }

    // ------------------------------------------------------------------ helpers

    /** The Black Knight and his Shadow Servants never hurt each other. */
    public static boolean isTeam(Entity e) {
        return e instanceof BlackKnight || e instanceof ShadowServant;
    }

    /** Something his attacks can hit: players (not creative/spectator) and any other mob, but not his own team. */
    public static boolean canHit(LivingEntity e) {
        if (!e.isAlive() || isTeam(e) || e instanceof net.minecraft.world.entity.decoration.ArmorStand) return false;
        if (e instanceof Player p) return !p.isSpectator() && !p.isCreative();
        return true;
    }

    /** Mobs he goes after by himself: hostile mobs (zombies, skeletons, creepers...) and iron golems. */
    public static boolean isFoe(LivingEntity e) {
        return canHit(e) && !(e instanceof Player)
                && (e.getType().getCategory() == net.minecraft.world.entity.MobCategory.MONSTER || e.getType() == net.minecraft.world.entity.EntityTypes.IRON_GOLEM);
    }

    private List<LivingEntity> playersNear(ServerLevel level, Vec3 center, double radius, double height) {
        AABB area = new AABB(center, center).inflate(radius, height, radius);
        List<LivingEntity> result = new ArrayList<>();
        for (LivingEntity p : level.getEntitiesOfClass(LivingEntity.class, area, BlackKnight::canHit)) {
            double dx = p.getX() - center.x, dz = p.getZ() - center.z;
            if (dx * dx + dz * dz <= radius * radius) result.add(p);
        }
        return result;
    }

    private void hurtPlayer(ServerLevel level, LivingEntity victim, float damage, Vec3 pushDir, double push, double up) {
        victim.hurtServer(level, this.damageSources().mobAttack(this), damage);
        Vec3 flat = new Vec3(pushDir.x, 0, pushDir.z);
        if (flat.lengthSqr() > 1.0E-4) flat = flat.normalize();
        victim.push(flat.x * push, up, flat.z * push);
        victim.hurtMarked = true;
    }

    /** With no target, look for hostile mobs nearby to fight. Players still come first (vanilla target goals). */
    private void findMobTarget(ServerLevel level) {
        LivingEntity current = this.getTarget();
        if (current != null && current.isAlive() && !isTeam(current)) return;
        LivingEntity best = null;
        double bestDist = 16.0 * 16.0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(16.0, 6.0, 16.0), BlackKnight::isFoe)) {
            double d = this.distanceToSqr(e);
            if (d < bestDist && this.hasLineOfSight(e)) { best = e; bestDist = d; }
        }
        if (best != null) this.setTarget(best);
    }

    private void ring(ServerLevel level, Vec3 center, double radius, net.minecraft.core.particles.ParticleOptions type, int count) {
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * i / count;
            level.sendParticles(type, center.x + Math.cos(a) * radius, center.y + 0.2, center.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    private static Vec3 rotateY(Vec3 v, double angle) {
        double c = Math.cos(angle), s = Math.sin(angle);
        return new Vec3(v.x * c - v.z * s, 0, v.x * s + v.z * c);
    }

    private void sound(ServerLevel level, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        level.playSound(null, getX(), getY(), getZ(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    private void freeze() {
        this.getNavigation().stop();
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(0.0, v.y, 0.0);
    }

    // ================================================================== boss bar & cleanup

    private void refreshBossBarPlayers(ServerLevel level) {
        List<ServerPlayer> inRange = new ArrayList<>();
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isSpectator() && player.distanceToSqr(this) <= 48 * 48) inRange.add(player);
        }
        for (ServerPlayer player : List.copyOf(bossBar.getPlayers())) {
            if (!inRange.contains(player)) bossBar.removePlayer(player);
        }
        for (ServerPlayer player : inRange) bossBar.addPlayer(player);
    }

    @Override
    public void die(DamageSource source) {
        grabbed = null;
        // His weapon item doesn't drop: his axe comes from the loot table instead.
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
