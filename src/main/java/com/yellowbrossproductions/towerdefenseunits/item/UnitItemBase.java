package com.yellowbrossproductions.towerdefenseunits.item;

import com.mojang.blaze3d.platform.InputConstants;
import com.yellowbrossproductions.towerdefenseunits.entities.AbstractUnit;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Angerer;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Stinker;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Turret;
import com.yellowbrossproductions.towerdefenseunits.init.TDUEntityTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class UnitItemBase extends Item {
    private final String name;
    private boolean canBePlacedInWater = false;

    public UnitItemBase(String name) {
        super(new Properties());
        this.name = name;
    }

    public UnitItemBase(String name, boolean canBePlacedInWater) {
        this(name);
        this.canBePlacedInWater = canBePlacedInWater;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, level, tooltip, flagIn);

        boolean holdingShift = !InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT);
        this.information(tooltip, holdingShift);
        if (holdingShift) tooltip.add(Component.translatable("tooltip.towerdefenseunits.shift"));
    }

    public void information(List<Component> tooltip, boolean cutTheCrap) {
        switch (this.name) {
            case "turret" -> Turret.information(tooltip, cutTheCrap);
            case "angerer" -> Angerer.information(tooltip, cutTheCrap);
            case "stinker" -> Stinker.information(tooltip, cutTheCrap);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        BlockPos blockPos1;
        Direction direction = context.getClickedFace();
        Player player = context.getPlayer();
        BlockState blockState = level.getBlockState(blockPos);
        ItemStack itemStack = context.getItemInHand();
        if (blockState.getCollisionShape(level, blockPos).isEmpty()) {
            blockPos1 = blockPos;
        } else {
            blockPos1 = blockPos.relative(direction);
        }

        this.placeUnit(level, blockPos1, player, itemStack);

        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pUsedHand);
        BlockHitResult blockhitresult = getPlayerPOVHitResult(pLevel, pPlayer, ClipContext.Fluid.SOURCE_ONLY);
        if (blockhitresult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(itemstack);
        } else if (!(pLevel instanceof ServerLevel)) {
            return InteractionResultHolder.success(itemstack);
        } else {
            BlockPos blockpos = blockhitresult.getBlockPos();
            if (!(pLevel.getBlockState(blockpos).getBlock() instanceof LiquidBlock)) {
                return InteractionResultHolder.pass(itemstack);
            } else if (pLevel.mayInteract(pPlayer, blockpos) && pPlayer.mayUseItemAt(blockpos, blockhitresult.getDirection(), itemstack) && this.canBePlacedInWater) {
                if (!pPlayer.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }

                pPlayer.awardStat(Stats.ITEM_USED.get(this));
                pLevel.gameEvent(pPlayer, GameEvent.ENTITY_PLACE, blockpos);
                return InteractionResultHolder.consume(itemstack);
            } else {
                return InteractionResultHolder.fail(itemstack);
            }
        }
    }

    // code borrowed from Mowzie's Mobs
    private double getAngleBetweenEntities(Entity first, Entity second) {
        return Math.atan2(second.getZ() - first.getZ(), second.getX() - first.getX()) * (180 / Math.PI) + 90;
    }

    private float getUnitRotation(Player player, AbstractUnit unit) {
        float angle = (float) getAngleBetweenEntities(unit, player) + 225;
        int direction = (int) (angle / 90) % 4 + 1;
        return (direction - 1) * 90;
    }

    private void placeUnit(Level level, BlockPos blockPos1, Player player, ItemStack itemStack) {
        AbstractUnit entity = null;
        CompoundTag compoundNBT = player.getMainHandItem().getTagElement("unit_data");
        if (compoundNBT == null) {
            compoundNBT = new CompoundTag();
        }

        switch (this.name) {
            case "turret" -> {
                entity = TDUEntityTypes.Turret.get().create(level);
                player.playSound(SoundEvents.STONE_PLACE, 1.0F, 1.0F);
            }
            case "angerer" -> {
                entity = TDUEntityTypes.Angerer.get().create(level);
                player.playSound(SoundEvents.STONE_PLACE, 1.0F, 1.0F);
            }
            case "stinker" -> {
                entity = TDUEntityTypes.Stinker.get().create(level);
                player.playSound(SoundEvents.MUD_PLACE, 1.0F, 0.7F);
            }
        }
        if (entity != null) {
            entity.moveTo(blockPos1, 0.0F, 0.0F);
            if (itemStack.hasCustomHoverName()) entity.setCustomName(itemStack.getHoverName());
            entity.readAdditionalSaveData(compoundNBT);
            level.addFreshEntity(entity);
            entity.setUnitDirection(this.getUnitRotation(player, entity));
            player.awardStat(Stats.ITEM_USED.get(this));
            level.gameEvent(player, GameEvent.ENTITY_PLACE, entity.position());
        }

        if (!player.getAbilities().instabuild) itemStack.shrink(1);

        player.swing(player.getUsedItemHand());
    }
}
