package com.yellowbrossproductions.towerdefenseunits.entities.units;

import com.yellowbrossproductions.towerdefenseunits.entities.AbstractUnit;
import com.yellowbrossproductions.towerdefenseunits.init.TDUItemsAndBlocks;
import com.yellowbrossproductions.towerdefenseunits.init.TDUSoundEvents;
import com.yellowbrossproductions.towerdefenseunits.util.EntityUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Stinker extends AbstractUnit {

    public Stinker(EntityType<? extends AbstractGolem> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.0F)
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public ItemStack getDropItem() {
        return TDUItemsAndBlocks.STINKER.get().getDefaultInstance();
    }

    @Override
    public void tick() {
        super.tick();

        double size = 8.0d;
        List<Entity> list = this.level().getEntities(this, new AABB(
                this.getX() - size, this.getY() - size, this.getZ() - size,
                this.getX() + size, this.getY() + size, this.getZ() + size), Entity::isAlive);

        for (Entity entity : list) {
            if (entity instanceof LivingEntity living && entity instanceof Enemy && EntityUtil.isThatMobAnEnemy(living, this)) {
                MobEffectInstance poison = new MobEffectInstance(MobEffects.POISON);
                if (!(entity instanceof Warden) && living.canBeAffected(poison) && living.getHealth() > 1.0F && this.random.nextInt(12) == 0) {
                    living.hurt(this.damageSources().magic(), 0.25f);
                    living.invulnerableTime = 0;
                }
                if (entity instanceof Warden warden && EntityUtil.isThatMobAnEnemy(warden, this) && !this.level().isClientSide) {
                    Brain<?> brain = warden.getBrain();

                    if (warden.getPose() == Pose.SNIFFING && brain.checkMemory(MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.VALUE_PRESENT)) {
                        if (brain.getTimeUntilExpiry(MemoryModuleType.SNIFF_COOLDOWN) > 100) brain.setMemoryWithExpiry(MemoryModuleType.SNIFF_COOLDOWN, Unit.INSTANCE, 100L);

                        if (brain.getTimeUntilExpiry(MemoryModuleType.SNIFF_COOLDOWN) == 40) {
                            brain.removeAllBehaviors();
                            brain.eraseMemory(MemoryModuleType.IS_SNIFFING);
                            warden.getNavigation().stop();
                            warden.setPose(Pose.STANDING);
                            warden.playSound(SoundEvents.WARDEN_HURT, 5.0F, 1.0F);
                            warden.playSound(SoundEvents.GLASS_BREAK, 5.0F, 1.0F);
                        }
                    }
                    if (warden.getPose().equals(Pose.STANDING) && brain.checkMemory(MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.VALUE_PRESENT)) {
                        warden.getLookControl().setLookAt(this, 100.0F, 100.0F);
                        if (brain.getTimeUntilExpiry(MemoryModuleType.SNIFF_COOLDOWN) == 21) {
                            for (int i = 0; i < 5; ++i) {
                                this.level().explode(warden, warden.getX(), warden.getY(), warden.getZ(), 50.0f, Level.ExplosionInteraction.NONE);
                            }
                            for (int i = 0; i < 100; ++i) {
                                EntityUtil.makeAParticle(this.level(), ParticleTypes.LARGE_SMOKE, false, warden.getBoundingBox().getCenter(), new Vec3(
                                        -0.5d + this.random.nextDouble(),
                                        -0.5d + this.random.nextDouble(),
                                        -0.5d + this.random.nextDouble()
                                ));
                            }
                            warden.playSound(TDUSoundEvents.HUGE_EXPLOSION.get(), 5.0F, 1.0F);
                            warden.discard();
                        }
                    }
                }
            }
        }
    }

    public static void information(List<Component> tooltip, boolean cutTheCrap) {
        tooltip.add(Component.translatable("tooltip.towerdefenseunits.stinker_hint"));
        if (!cutTheCrap) tooltip.add(Component.translatable("tooltip.towerdefenseunits.stinker_ultimate_hint"));
    }

    @Override
    public boolean canBeAffected(MobEffectInstance pEffectInstance) {
        if (pEffectInstance.getEffect() == MobEffects.POISON) return false;
        return super.canBeAffected(pEffectInstance);
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.MUD_HIT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.MUD_HIT;
    }

    @Override
    public void die(DamageSource pDamageSource) {
        this.level().levelEvent(2001, this.blockPosition(), Block.getId(Blocks.SLIME_BLOCK.defaultBlockState()));
        this.level().levelEvent(2001, this.blockPosition(), Block.getId(Blocks.BROWN_MUSHROOM.defaultBlockState()));
        this.level().levelEvent(2001, this.blockPosition().above(), Block.getId(Blocks.MUD.defaultBlockState()));
        if (!this.level().isClientSide) {
            this.remove(RemovalReason.KILLED);
        }
        super.die(pDamageSource);
    }
}
