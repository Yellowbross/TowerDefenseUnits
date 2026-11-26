package com.yellowbrossproductions.towerdefenseunits.entities.units;

import com.yellowbrossproductions.towerdefenseunits.config.TowerDefenseConfig;
import com.yellowbrossproductions.towerdefenseunits.entities.AbstractUnit;
import com.yellowbrossproductions.towerdefenseunits.init.TDUEffects;
import com.yellowbrossproductions.towerdefenseunits.init.TDUItemsAndBlocks;
import com.yellowbrossproductions.towerdefenseunits.init.TDUSoundEvents;
import com.yellowbrossproductions.towerdefenseunits.util.EntityUtil;
import com.yellowbrossproductions.towerdefenseunits.util.UnitExplosion;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.AngerLevel;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Angerer extends AbstractUnit {
    private static final EntityDataAccessor<Float> FORCEFIELD_HEALTH = SynchedEntityData.defineId(Angerer.class, EntityDataSerializers.FLOAT);

    public Angerer(EntityType<? extends AbstractGolem> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FORCEFIELD_HEALTH, 0.0F);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.setForcefieldHealth(pCompound.getFloat("ForcefieldHealth"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putFloat("ForcefieldHealth", this.getForcefieldHealth());
    }

    public float getForcefieldHealth() {
        return this.entityData.get(FORCEFIELD_HEALTH);
    }

    public void setForcefieldHealth(float value) {
        this.entityData.set(FORCEFIELD_HEALTH, value);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.0F)
                .add(Attributes.MAX_HEALTH, 35.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public ItemStack getDropItem() {
        return TDUItemsAndBlocks.ANGERER.get().getDefaultInstance();
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (!pSource.is(DamageTypes.GENERIC_KILL) && !(pSource.getEntity() instanceof Player player && player.getMainHandItem().getItem() instanceof PickaxeItem)) {
            if (this.getForcefieldHealth() > 0) return false;

            ItemStack stack = this.getMainHandItem();
            if (stack.getItem() instanceof ShieldItem shield && shield.canBeDepleted() && !pSource.is(DamageTypeTags.BYPASSES_SHIELD)) {
                if (this.invulnerableTime < 1 && !pSource.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
                    stack.setDamageValue(stack.getDamageValue() + (int)pAmount);
                    if (stack.getDamageValue() >= stack.getMaxDamage()) {
                        this.broadcastBreakEvent(EquipmentSlot.MAINHAND);
                        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                    }
                    this.invulnerableTime = 10;
                    this.playSound(SoundEvents.SHIELD_BLOCK, 1.0F, this.getVoicePitch());
                    this.setDeltaMovement(this.getDeltaMovement().add(0, 0.2, 0));
                    if (pSource.getEntity() instanceof LivingEntity enemy) this.blockUsingShield(enemy);
                }
                return false;
            }
        }
        return super.hurt(pSource, pAmount);
    }

    @Override
    protected InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
        ItemStack stack = pPlayer.getItemInHand(pHand);
        if (pPlayer.isCrouching()) {
            if (stack.getItem() instanceof ShieldItem) {
                if (!this.level().isClientSide) {
                    if (!this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
                        ItemEntity oldItem = new ItemEntity(this.level(), pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), this.getItemBySlot(EquipmentSlot.MAINHAND));
                        oldItem.setNoPickUpDelay();
                        this.level().addFreshEntity(oldItem);
                    }

                    this.setItemSlot(EquipmentSlot.MAINHAND, stack.copy());
                    if (!pPlayer.getAbilities().instabuild) stack.shrink(1);
                }

                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (stack.is(Items.TNT)) {
                if (!this.level().isClientSide) {
                    if (!this.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty()) {
                        ItemEntity oldItem = new ItemEntity(this.level(), pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), this.getItemBySlot(EquipmentSlot.OFFHAND));
                        oldItem.setNoPickUpDelay();
                        this.level().addFreshEntity(oldItem);
                    }

                    this.setItemSlot(EquipmentSlot.OFFHAND, stack.copy());
                    if (!pPlayer.getAbilities().instabuild) stack.shrink(1);
                    this.setFusionType(1);
                }
                this.playSound(SoundEvents.NOTE_BLOCK_PLING.get(), 1.0F, 1.0F);
                for (int i = 0; i < 24; ++i) {
                    EntityUtil.makeAParticle(this.level(), ParticleTypes.HAPPY_VILLAGER, false, new Vec3(this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D)), new Vec3(this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D)));
                }

                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        }
        return super.mobInteract(pPlayer, pHand);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.tickCount % 20 == 0) {
            this.pistonOffMobs();
        }

        if (this.getForcefieldHealth() > 0) {
            double size = 3.0d;
            List<Entity> list = this.level().getEntities(this, new AABB(
                    this.getX() - size, this.getY() - size, this.getZ() - size,
                    this.getX() + size, this.getY() + size, this.getZ() + size), Entity::isAlive);

            for (Entity entity : list) {
                if (entity instanceof LivingEntity living) {
                    if (living instanceof Enemy && EntityUtil.isThatMobAnEnemy(entity, this)) {
                        entity.setDeltaMovement(entity.getDeltaMovement().add(entity.position().subtract(this.position()).normalize().scale(2.0f)));
                        living.hurt(this.damageSources().indirectMagic(this, this), 1.0F);
                        living.invulnerableTime = 0;
                        if (this.getForcefieldHealth() > 0) this.damageForcefield(living.getMaxHealth() / 10.0f);
                    } else {
                        MobEffectInstance shielded = new MobEffectInstance(TDUEffects.SHIELDED.get(), 5, 0, false, false, true);
                        living.addEffect(shielded);
                    }
                }
                if (entity instanceof Projectile projectile) {
                    Entity owner = projectile.getOwner();
                    if (owner instanceof LivingEntity living && living instanceof Enemy && EntityUtil.isThatMobAnEnemy(living, this)) {
                        if (projectile instanceof Arrow arrow && this.getForcefieldHealth() > 0) this.damageForcefield((float) arrow.getBaseDamage());
                        else if (this.getForcefieldHealth() > 0) this.damageForcefield(living.getMaxHealth() / 10.0f);

                        entity.setDeltaMovement(entity.getDeltaMovement().add(entity.position().subtract(this.position()).normalize().scale(2.0f)));
                        entity.hurtMarked = true;
                    }
                }
            }
        }
    }

    private void damageForcefield(float damage) {
        this.playSound(TDUSoundEvents.ENTITY_FORCEFIELD_DAMAGE.get(), 2.0F, this.getVoicePitch());
        this.setForcefieldHealth(this.getForcefieldHealth() - damage);
        if (this.getForcefieldHealth() <= 0) {
            UnitExplosion.create(this, 6.0F);
            this.playSound(TDUSoundEvents.ENTITY_FORCEFIELD_EXPLODE.get(), 4.0F, this.getVoicePitch());
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (this.getForcefieldHealth() > 0) return TDUSoundEvents.ENTITY_FORCEFIELD_IDLE.get();
        return super.getAmbientSound();
    }

    @Override
    public void tickUltra() {
        this.endUltra();
    }

    @Override
    public void endUltra() {
        super.endUltra();
        UnitExplosion.create(this, 6.0F);
        this.setForcefieldHealth(2000.0f);

        double size = 3.0d;
        List<Entity> list = this.level().getEntities(this, new AABB(
                this.getX() - size, this.getY() - size, this.getZ() - size,
                this.getX() + size, this.getY() + size, this.getZ() + size), Entity::isAlive);
        for (Entity entity : list) {
            if (entity instanceof Projectile projectile && (projectile.getOwner() instanceof Enemy && EntityUtil.isThatMobAnEnemy(projectile.getOwner(), this))) projectile.discard();
        }
    }

    private void pistonOffMobs() {
        List<Mob> list = this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(100.0F), p ->
                p instanceof Enemy && EntityUtil.isThatMobAnEnemy(p, this) && !EntityUtil.doesMobHaveIgnoredTarget(p) && p.hasLineOfSight(this) &&
                p.level().getEntities(p, p.getBoundingBox().inflate(p.getAttributeValue(Attributes.FOLLOW_RANGE))).contains(this) &&
                        TowerDefenseConfig.mobAngererlist_whiteorblack.get() == (TowerDefenseConfig.mobAngererList.get().contains(p.getEncodeId()) || TowerDefenseConfig.mobAngererList.get().contains(EntityType.getKey(p.getType()).getNamespace())));
        for (Mob attacker : list) {
            attacker.setTarget(this);

            attacker.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, this.getUUID(), 600);
            attacker.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_TARGET, this, 600);
            if (attacker instanceof Warden warden) {
                warden.increaseAngerAt(this, AngerLevel.ANGRY.getMinimumAnger() + 20, false);
                warden.setAttackTarget(this);
            }
        }
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.STONE_BREAK;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.STONE_BREAK;
    }

    @Override
    public void die(DamageSource pDamageSource) {
        this.level().levelEvent(2001, this.blockPosition(), Block.getId(Blocks.STONE_SLAB.defaultBlockState()));
        this.level().levelEvent(2001, this.blockPosition(), Block.getId(Blocks.OAK_FENCE.defaultBlockState()));
        this.level().levelEvent(2001, this.blockPosition().above(), Block.getId(Blocks.DISPENSER.defaultBlockState()));
        if (!this.level().isClientSide) {
            if (this.getFusionType() == 1 && this.canDoSpecialDeathMoves) {
                UnitExplosion.create(this, 4.0F);
            }
            this.remove(RemovalReason.KILLED);
        }
        super.die(pDamageSource);
    }

    public static void information(List<Component> tooltip, boolean cutTheCrap) {
        tooltip.add(Component.translatable("tooltip.towerdefenseunits.angerer_hint"));
        if (!cutTheCrap) tooltip.add(Component.translatable("tooltip.towerdefenseunits.angerer_shield_hint"));
        tooltip.add(Component.translatable("tooltip.towerdefenseunits.feedable_hint"));
        if (!cutTheCrap) tooltip.add(Component.translatable("tooltip.towerdefenseunits.angerer_feedable_hint"));
        if (!cutTheCrap) tooltip.add(Component.translatable("tooltip.towerdefenseunits.angerer_ultimate_hint"));
    }
}
