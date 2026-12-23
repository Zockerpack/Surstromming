package com.zocker160.surstromming;

import java.util.List;
import net.minecraft.entity.EntityAreaEffectCloud;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * A thrown can that bursts on impact: a tiny blast that shoves what's next to it and hurts
 * whatever it hit directly (it never breaks blocks), plus a lingering cloud of stench.
 */
public class EntityThrownSurstromming extends EntityThrowable {
    /** Damage to an entity hit directly by the can. */
    private static final float DIRECT_DAMAGE = 3.0F;

    public EntityThrownSurstromming(World world) {
        super(world);
    }

    public EntityThrownSurstromming(World world, EntityLivingBase thrower) {
        super(world, thrower);
    }

    public EntityThrownSurstromming(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        if (world.isRemote) {
            return;
        }
        EntityLivingBase thrower = getThrower();

        if (result.typeOfHit == RayTraceResult.Type.ENTITY && result.entityHit != null) {
            if (result.entityHit == thrower && ticksExisted < 5) {
                return; // don't burst in the thrower's face right after leaving the hand
            }
            result.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), DIRECT_DAMAGE);
        }

        burst(thrower);
        world.setEntityState(this, (byte) 3);
        setDead();
    }

    private void burst(EntityLivingBase thrower) {
        world.playSound(null, posX, posY, posZ, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.NEUTRAL,
                0.7F, 1.6F + rand.nextFloat() * 0.3F);
        world.playSound(null, posX, posY, posZ, SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.NEUTRAL, 1.0F, 0.6F);

        if (world instanceof WorldServer) {
            WorldServer ws = (WorldServer) world;
            ws.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, posX, posY, posZ, 1, 0.0, 0.0, 0.0, 0.0);
            ws.spawnParticle(EnumParticleTypes.SLIME, posX, posY, posZ, 30, 0.4, 0.4, 0.4, 0.2);
        }

        // Light shove and nausea for everything right next to the can (only a direct hit does damage).
        List<EntityLivingBase> near = world.getEntitiesWithinAABB(EntityLivingBase.class, getEntityBoundingBox().grow(2.0));
        for (EntityLivingBase e : near) {
            double dx = e.posX - posX, dz = e.posZ - posZ;
            double dist = Math.max(0.3, Math.sqrt(dx * dx + dz * dz));
            e.addVelocity(dx / dist * 0.4, 0.3, dz / dist * 0.4);
            e.velocityChanged = true;
            e.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 200, 0));
        }

        EntityAreaEffectCloud cloud = new EntityAreaEffectCloud(world, posX, posY, posZ);
        cloud.setOwner(thrower);
        cloud.setRadius(2.5F);
        cloud.setRadiusOnUse(-0.1F);
        cloud.setWaitTime(5);
        cloud.setDuration(160);
        cloud.setRadiusPerTick(-cloud.getRadius() / cloud.getDuration());
        cloud.setColor(0x8FA33B);
        cloud.addEffect(new PotionEffect(MobEffects.NAUSEA, 240, 0));
        cloud.addEffect(new PotionEffect(MobEffects.POISON, 60, 0));
        cloud.addEffect(new PotionEffect(MobEffects.HUNGER, 200, 1));
        world.spawnEntity(cloud);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleStatusUpdate(byte id) {
        if (id == 3) {
            int itemId = Item.getIdFromItem(Surstromming.surstromming);
            for (int i = 0; i < 12; i++) {
                world.spawnParticle(EnumParticleTypes.ITEM_CRACK, posX, posY, posZ,
                        (rand.nextDouble() - 0.5) * 0.3, rand.nextDouble() * 0.3, (rand.nextDouble() - 0.5) * 0.3, itemId);
            }
        } else {
            super.handleStatusUpdate(id);
        }
    }
}
