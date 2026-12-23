package com.zocker160.surstromming;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * A can of fermented herring. Hold right-click to eat it (and regret it),
 * sneak + right-click to throw it as a tiny stink bomb.
 */
public class ItemSurstromming extends ItemFood {
    public ItemSurstromming() {
        super(4, 0.3F, true);
        setAlwaysEdible();
        setRegistryName(Surstromming.MODID, "surstromming");
        setUnlocalizedName(Surstromming.MODID + ".surstromming");
        setCreativeTab(CreativeTabs.FOOD);
        setMaxStackSize(16);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        if (!player.isSneaking()) {
            return super.onItemRightClick(world, player, hand);
        }
        ItemStack stack = player.getHeldItem(hand);
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_SNOWBALL_THROW,
                SoundCategory.PLAYERS, 0.6F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            EntityThrownSurstromming can = new EntityThrownSurstromming(world, player);
            can.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 1.4F, 1.0F);
            world.spawnEntity(can);
        }
        if (!player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
        player.getCooldownTracker().setCooldown(this, 10);
        player.addStat(StatList.getObjectUseStats(this));
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote && player instanceof EntityPlayerMP) {
            SurstrommingEffects.applyRandom((EntityPlayerMP) player);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.format("item.surstromming.surstromming.tooltip1"));
        tooltip.add(I18n.format("item.surstromming.surstromming.tooltip2"));
    }
}
