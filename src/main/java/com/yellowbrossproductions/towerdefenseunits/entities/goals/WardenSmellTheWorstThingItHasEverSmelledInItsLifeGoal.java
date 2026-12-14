package com.yellowbrossproductions.towerdefenseunits.entities.goals;

import com.yellowbrossproductions.towerdefenseunits.TowerDefenseUnits;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Stinker;
import com.yellowbrossproductions.towerdefenseunits.init.TDUSoundEvents;
import com.yellowbrossproductions.towerdefenseunits.util.EntityUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class WardenSmellTheWorstThingItHasEverSmelledInItsLifeGoal extends Goal {
    private final Warden warden;

    public WardenSmellTheWorstThingItHasEverSmelledInItsLifeGoal(Warden warden) {
        this.warden = warden;
    }

    @Override
    public boolean canUse() {
        return this.warden.getPose() == Pose.SNIFFING && this.warden.getBrain().checkMemory(MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.VALUE_PRESENT);
    }

    @Override
    public boolean canContinueToUse() {
        return this.warden.getBrain().checkMemory(MemoryModuleType.SNIFF_COOLDOWN, MemoryStatus.VALUE_PRESENT);
    }

    @Override
    public void tick() {
        Brain<?> brain = warden.getBrain();

        double size = 8.0d;
        List<Stinker> list = this.warden.level().getEntitiesOfClass(Stinker.class, new AABB(
                this.warden.getX() - size, this.warden.getY() - size, this.warden.getZ() - size,
                this.warden.getX() + size, this.warden.getY() + size, this.warden.getZ() + size), stinker -> EntityUtil.isThatMobAnEnemy(stinker, this.warden));

        if (!list.isEmpty() && !this.warden.level().isClientSide) {
            if (brain.getTimeUntilExpiry(MemoryModuleType.SNIFF_COOLDOWN) > 100) brain.setMemoryWithExpiry(MemoryModuleType.SNIFF_COOLDOWN, Unit.INSTANCE, 100L);

            if (brain.getTimeUntilExpiry(MemoryModuleType.SNIFF_COOLDOWN) == 40) {
                brain.removeAllBehaviors();
                brain.eraseMemory(MemoryModuleType.IS_SNIFFING);
                this.warden.getNavigation().stop();
                this.warden.setPose(Pose.STANDING);
                this.warden.playSound(SoundEvents.WARDEN_HURT, 5.0F, 1.0F);
                this.warden.playSound(SoundEvents.GLASS_BREAK, 5.0F, 1.0F);
            }
            if (this.warden.getPose().equals(Pose.STANDING)) {
                this.warden.getLookControl().setLookAt(list.get(0), 100.0F, 100.0F);
                if (brain.getTimeUntilExpiry(MemoryModuleType.SNIFF_COOLDOWN) == 21) {
                    for (int i = 0; i < 5; ++i) {
                        this.warden.level().explode(this.warden, this.warden.getX(), this.warden.getY(), this.warden.getZ(), 50.0f, Level.ExplosionInteraction.NONE);
                    }
                    for (int i = 0; i < 100; ++i) {
                        EntityUtil.makeAParticle(this.warden.level(), ParticleTypes.LARGE_SMOKE, false, this.warden.getBoundingBox().getCenter(), new Vec3(
                                -0.5d + this.warden.getRandom().nextDouble(),
                                -0.5d + this.warden.getRandom().nextDouble(),
                                -0.5d + this.warden.getRandom().nextDouble()
                        ));
                    }
                    this.warden.playSound(TDUSoundEvents.HUGE_EXPLOSION.get(), 5.0F, 1.0F);
                    this.warden.discard();
                }
            }
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
