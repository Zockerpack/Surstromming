package com.zocker160.surstromming;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAreaEffectCloud;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.SPacketChangeGameState;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Everything that happens to you after eating Surströmming. */
@EventBusSubscriber(modid = Surstromming.MODID)
public final class SurstrommingEffects {
    private static final String STINK = "surstromming.stink";
    private static final int STINK_TICKS = 30 * 20;
    private static final int EFFECTS_PER_MEAL = 3;
    private static final int SCREAMS = 6;
    private static final float VOMIT_CHANCE = 0.5F;

    private interface Effect {
        void apply(EntityPlayerMP player, WorldServer world, Random rand);
    }

    private static final class Named {
        final String key;
        final Effect effect;

        Named(String key, Effect effect) {
            this.key = key;
            this.effect = effect;
        }
    }

    private static final List<Named> EFFECTS = new ArrayList<>();

    static {
        add("stench_cloud", SurstrommingEffects::stenchCloud);
        add("fart_jet", SurstrommingEffects::fartJet);
        add("elder_curse", SurstrommingEffects::elderCurse);
        add("fish_rain", SurstrommingEffects::fishRain);
        add("spin", SurstrommingEffects::spin);
        add("cocktail", SurstrommingEffects::cocktail);
        add("lightning", SurstrommingEffects::lightning);
        add("fishworks", SurstrommingEffects::fishworks);
        add("fumble", SurstrommingEffects::fumble);
        add("shockwave", SurstrommingEffects::shockwave);
        add("scream", SurstrommingEffects::scream);
    }

    private static void add(String key, Effect effect) {
        EFFECTS.add(new Named(key, effect));
    }

    private SurstrommingEffects() {
    }

    /** Applies the base stink plus a few random effects. */
    public static void applyRandom(EntityPlayerMP player) {
        WorldServer world = player.getServerWorld();
        Random rand = player.getRNG();

        player.getEntityData().setInteger(STINK, STINK_TICKS);
        player.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 200, 0));
        player.sendStatusMessage(msg("surstromming.eaten", TextFormatting.DARK_GREEN), true);

        // Vomit has its own fixed chance and, when it happens, counts as one of the effects.
        List<Named> chosen = new ArrayList<>();
        if (rand.nextFloat() < VOMIT_CHANCE) {
            chosen.add(new Named("vomit", SurstrommingEffects::vomit));
        }
        List<Named> pool = new ArrayList<>(EFFECTS);
        Collections.shuffle(pool, rand);
        chosen.addAll(pool.subList(0, EFFECTS_PER_MEAL - chosen.size()));

        for (Named n : chosen) {
            n.effect.apply(player, world, rand);
            player.sendMessage(msg("surstromming.effect." + n.key, TextFormatting.GREEN));
        }
    }

    private static ITextComponent msg(String key, TextFormatting color, Object... args) {
        TextComponentTranslation c = new TextComponentTranslation(key, args);
        c.getStyle().setColor(color).setItalic(true);
        return c;
    }

    private static void sound(EntityPlayerMP p, SoundEvent sound, float volume, float pitch) {
        p.world.playSound(null, p.posX, p.posY, p.posZ, sound, SoundCategory.PLAYERS, volume, pitch);
    }

    private static void push(Entity e, double x, double y, double z) {
        e.motionX += x;
        e.motionY += y;
        e.motionZ += z;
        e.velocityChanged = true;
    }

    // ----------------------------------------------------------------- effects

    /** A poisonous green cloud around you. Everyone in it suffers (you included). */
    private static void stenchCloud(EntityPlayerMP p, WorldServer w, Random r) {
        EntityAreaEffectCloud cloud = new EntityAreaEffectCloud(w, p.posX, p.posY, p.posZ);
        cloud.setOwner(p);
        cloud.setRadius(4.0F);
        cloud.setDuration(200);
        cloud.setWaitTime(10);
        cloud.setRadiusPerTick(-cloud.getRadius() / cloud.getDuration());
        cloud.setColor(0x8FA33B);
        cloud.addEffect(new PotionEffect(MobEffects.NAUSEA, 300, 0));
        cloud.addEffect(new PotionEffect(MobEffects.BLINDNESS, 40, 0));
        cloud.addEffect(new PotionEffect(MobEffects.WEAKNESS, 200, 0));
        w.spawnEntity(cloud);
    }

    /** Gas propulsion: you shoot forward, leaving a cloud behind. Only a jump's height up (~1.25 blocks), so no fall damage. */
    private static void fartJet(EntityPlayerMP p, WorldServer w, Random r) {
        Vec3d look = p.getLookVec();
        push(p, look.x * 2.0, 0.42, look.z * 2.0);
        sound(p, SoundEvents.BLOCK_NOTE_BASS, 1.0F, 0.5F);
        sound(p, SoundEvents.ENTITY_LLAMA_SPIT, 1.0F, 0.5F);
        w.spawnParticle(EnumParticleTypes.SMOKE_LARGE, p.posX, p.posY + 0.5, p.posZ, 30, 0.3, 0.2, 0.3, 0.02);
    }

    /** The elder guardian ghost jump-scare. It knows what you did. */
    private static void elderCurse(EntityPlayerMP p, WorldServer w, Random r) {
        p.connection.sendPacket(new SPacketChangeGameState(10, 0.0F));
        p.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, 400, 1));
    }

    /** It's raining fish. You can't pick them up: they're too ashamed of their cousin. */
    private static void fishRain(EntityPlayerMP p, WorldServer w, Random r) {
        for (int i = 0; i < 24; i++) {
            EntityItem fish = new EntityItem(w,
                    p.posX + r.nextGaussian() * 4.0, p.posY + 8.0 + r.nextDouble() * 6.0, p.posZ + r.nextGaussian() * 4.0,
                    new ItemStack(Items.FISH, 1, r.nextInt(4)));
            fish.setInfinitePickupDelay();
            fish.lifespan = 100;
            w.spawnEntity(fish);
        }
    }

    /** Your head turns around on its own. */
    private static void spin(EntityPlayerMP p, WorldServer w, Random r) {
        p.connection.setPlayerLocation(p.posX, p.posY, p.posZ, p.rotationYaw + 180.0F, r.nextFloat() * 180.0F - 90.0F);
        p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 400, 0));
    }

    /** Your stomach says no. */
    private static void vomit(EntityPlayerMP p, WorldServer w, Random r) {
        p.addExhaustion(40.0F);
        p.addPotionEffect(new PotionEffect(MobEffects.HUNGER, 300, 2));
        sound(p, SoundEvents.ENTITY_PLAYER_BURP, 1.0F, 0.5F);
        sound(p, SoundEvents.ENTITY_SLIME_SQUISH, 1.0F, 0.7F);
        Vec3d look = p.getLookVec();
        w.spawnParticle(EnumParticleTypes.ITEM_CRACK, p.posX + look.x * 0.6, p.posY + p.getEyeHeight() - 0.2, p.posZ + look.z * 0.6,
                30, 0.1, 0.1, 0.1, 0.15, Item.getIdFromItem(Items.ROTTEN_FLESH));
    }

    /** Three random potion effects, good or bad. */
    private static void cocktail(EntityPlayerMP p, WorldServer w, Random r) {
        Potion[] potions = {MobEffects.SPEED, MobEffects.SLOWNESS, MobEffects.JUMP_BOOST, MobEffects.BLINDNESS,
                MobEffects.GLOWING, MobEffects.NIGHT_VISION, MobEffects.REGENERATION, MobEffects.WEAKNESS,
                MobEffects.STRENGTH, MobEffects.INVISIBILITY, MobEffects.HASTE, MobEffects.LUCK};
        List<Potion> list = new ArrayList<>();
        Collections.addAll(list, potions);
        Collections.shuffle(list, r);
        for (Potion potion : list.subList(0, 3)) {
            p.addPotionEffect(new PotionEffect(potion, 200 + r.nextInt(400), r.nextInt(3)));
        }
    }

    /** The gods disapprove. (Purely visual, no fire, no damage.) */
    private static void lightning(EntityPlayerMP p, WorldServer w, Random r) {
        w.addWeatherEffect(new EntityLightningBolt(w, p.posX, p.posY, p.posZ, true));
    }

    /** Celebratory sparks bursting out of you. */
    private static void fishworks(EntityPlayerMP p, WorldServer w, Random r) {
        w.spawnParticle(EnumParticleTypes.FIREWORKS_SPARK, p.posX, p.posY + 2.0, p.posZ, 150, 0.2, 0.2, 0.2, 0.35);
        sound(p, SoundEvents.ENTITY_FIREWORK_LARGE_BLAST, 2.0F, 1.0F);
        sound(p, SoundEvents.ENTITY_FIREWORK_TWINKLE, 2.0F, 1.0F);
        p.addPotionEffect(new PotionEffect(MobEffects.GLOWING, 400, 0));
    }

    /** Your hands are shaking: your hotbar is shuffled. */
    private static void fumble(EntityPlayerMP p, WorldServer w, Random r) {
        Collections.shuffle(p.inventory.mainInventory.subList(0, 9), r);
        p.inventoryContainer.detectAndSendChanges();
    }

    /** The smell is a physical force: everything nearby is flung away. */
    private static void shockwave(EntityPlayerMP p, WorldServer w, Random r) {
        for (EntityLivingBase e : w.getEntitiesWithinAABB(EntityLivingBase.class, p.getEntityBoundingBox().grow(8.0))) {
            if (e == p) {
                continue;
            }
            double dx = e.posX - p.posX, dz = e.posZ - p.posZ;
            double dist = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
            push(e, dx / dist * 1.8, 0.6, dz / dist * 1.8);
        }
        w.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, p.posX, p.posY + 0.5, p.posZ, 60, 2.0, 0.2, 2.0, 0.2);
        sound(p, SoundEvents.ENTITY_ENDERDRAGON_GROWL, 0.6F, 1.8F);
    }

    /** You can't help but scream something Swedish, server-wide. */
    private static void scream(EntityPlayerMP p, WorldServer w, Random r) {
        ITextComponent phrase = new TextComponentTranslation("surstromming.scream." + r.nextInt(SCREAMS));
        ITextComponent line = new TextComponentTranslation("surstromming.scream", p.getDisplayName(), phrase);
        line.getStyle().setColor(TextFormatting.YELLOW);
        p.mcServer.getPlayerList().sendMessage(line);
        sound(p, SoundEvents.ENTITY_GHAST_SCREAM, 1.0F, 1.2F);
    }

    // ------------------------------------------------------------ ongoing stink

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) {
            return;
        }
        EntityPlayerMP p = (EntityPlayerMP) event.player;
        NBTTagCompound data = p.getEntityData();
        int stink = data.getInteger(STINK);
        if (stink <= 0) {
            return;
        }
        data.setInteger(STINK, stink - 1);
        WorldServer w = p.getServerWorld();

        if (stink % 4 == 0) {
            // count 0: the offsets become the particle's color for mob spell particles.
            Random r = p.getRNG();
            for (int i = 0; i < 3; i++) {
                w.spawnParticle(EnumParticleTypes.SPELL_MOB,
                        p.posX + (r.nextDouble() - 0.5) * p.width * 2, p.posY + r.nextDouble() * p.height, p.posZ + (r.nextDouble() - 0.5) * p.width * 2,
                        0, 0.55, 0.65, 0.2, 1.0);
            }
        }

        if (stink % 20 == 0) {
            for (EntityLivingBase e : w.getEntitiesWithinAABB(EntityLivingBase.class, p.getEntityBoundingBox().grow(12.0))) {
                if (e == p) {
                    continue;
                }
                if (e instanceof EntityOcelot) {
                    ((EntityOcelot) e).getNavigator().tryMoveToEntityLiving(p, 1.2); // cats approve
                    continue;
                }
                if (e.getDistanceSq(p) < 36.0) {
                    e.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 100, 0));
                }
                if (e instanceof EntityCreature && !(e instanceof IMob)) {
                    EntityCreature c = (EntityCreature) e;
                    Vec3d away = RandomPositionGenerator.findRandomTargetBlockAwayFrom(c, 14, 6, p.getPositionVector());
                    if (away != null) {
                        c.getNavigator().tryMoveToXYZ(away.x, away.y, away.z, 1.5);
                    }
                }
            }
        }
    }

}
