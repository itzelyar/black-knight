package com.blackknight.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Shadow Servant: a black shadow (1.5 blocks tall, walks on legs) summoned by the Black Knight. Attacks with its sword.
 *
 * Special attack: SHADOW STAB. It teleports right behind you and stabs you: diamond-sword damage
 * and you're PINNED for 3 seconds (can't move). While you're pinned, the other servants keep
 * attacking and the Black Knight hits 1.5x harder.
 * All servants of one Black Knight share ONE stab cooldown: only one stab every 15 seconds.
 *
 * It can drop its sword (the Shadow Sword). It vanishes when its Black Knight is gone.
 */
public class ShadowServant extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_STABBING =
            SynchedEntityData.defineId(ShadowServant.class, EntityDataSerializers.BOOLEAN);
    private static final float STAB_DAMAGE = 7.0F;   // same as a diamond sword

    private UUID owner;
    private int stabWindup;   // > 0: just teleported behind the target, about to stab
    private int stabPose;     // ticks left showing the stab pose

    public ShadowServant(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STABBING, false);
    }

    public boolean isStabbing() {
        return this.entityData.get(DATA_STABBING);
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    @Override
    public boolean hurtServer(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (BlackKnight.isTeam(source.getEntity())) return false; // no friendly fire
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);

        BlackKnight knight = owner != null && level.getEntity(owner) instanceof BlackKnight k && k.isAlive() ? k : null;
        if (this.tickCount % 40 == 0 && knight == null) { // vanish when the Black Knight is gone
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.8, getZ(), 20, 0.3, 0.8, 0.3, 0.05);
            this.discard();
            return;
        }
        if (stabPose > 0 && --stabPose == 0) this.entityData.set(DATA_STABBING, false);
        if (this.tickCount % 6 == 0) {
            level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.8, getZ(), 1, 0.2, 0.4, 0.2, 0.0);
        }

        // fight whatever their Black Knight is fighting
        if (knight != null && knight.getTarget() != null && knight.getTarget().isAlive() && BlackKnight.canHit(knight.getTarget())
                && (this.getTarget() == null || !this.getTarget().isAlive() || !(this.getTarget() instanceof Player))) {
            this.setTarget(knight.getTarget());
        }
        if (this.getTarget() != null && BlackKnight.isTeam(this.getTarget())) this.setTarget(null);
        LivingEntity target = this.getTarget();
        if (target == null || !BlackKnight.canHit(target)) {
            stabWindup = 0;
            return;
        }
        LivingEntity player = target;
        if (stabWindup > 0) {
            this.getNavigation().stop();
            this.getLookControl().setLookAt(player);
            if (--stabWindup == 0) stab(level, player);
            return;
        }
        // Group cooldown: ask our knight whether any servant may stab right now
        if (knight != null && this.distanceTo(player) < 16 && this.random.nextInt(20) == 0
                && knight.tryClaimServantStab(level.getGameTime())) {
            teleportBehind(level, player);
        }
    }

    private void teleportBehind(ServerLevel level, LivingEntity player) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        flat = flat.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : flat.normalize();
        Vec3 behind = player.position().subtract(flat.scale(1.4));
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.8, getZ(), 20, 0.3, 0.8, 0.3, 0.05);
        this.teleportTo(behind.x, behind.y, behind.z);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, behind.x, behind.y + 0.8, behind.z, 20, 0.3, 0.8, 0.3, 0.05);
        level.playSound(null, behind.x, behind.y, behind.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.6F);
        stabWindup = 8; // a short moment to react
    }

    private void stab(ServerLevel level, LivingEntity player) {
        this.entityData.set(DATA_STABBING, true);
        stabPose = 12;
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (this.distanceTo(player) > 3.0) return; // they got away
        player.hurtServer(level, this.damageSources().mobAttack(this), STAB_DAMAGE);
        if (player instanceof Player p) Pins.pin(p, level.getGameTime()); // mobs aren't pinned
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_HIT, SoundSource.HOSTILE, 1.5F, 0.6F);
        level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.3, 0.4, 0.3, 0.3);
    }
}
