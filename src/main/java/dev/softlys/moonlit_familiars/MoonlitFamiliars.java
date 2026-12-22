package dev.softlys.moonlit_familiars;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.*;

@Mod(MoonlitFamiliars.ID)
@GameTestHolder(MoonlitFamiliars.ID)
@PrefixGameTestTemplate(false)
public final class MoonlitFamiliars {
    public static final String ID = "moonlit_familiars";
    private static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS =
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final RegistryObject<net.minecraft.sounds.SoundEvent> SIGNAL =
        SOUNDS.register("signal", () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ID, "signal")));

    private static void signal(Entity source) {
        source.level().playSound(null, source.blockPosition(), SIGNAL.get(),
            net.minecraft.sounds.SoundSource.PLAYERS, .65f, 1f);
    }


    public MoonlitFamiliars(FMLJavaModLoadingContext context) {
        SOUNDS.register(context.getModEventBus());
        MinecraftForge.EVENT_BUS.register(this);
    }

    static final String RANK=ID+"_trust", LAST=ID+"_last";
    static UUID owner(LivingEntity pet){
        if(pet instanceof net.minecraft.world.entity.animal.Cat || pet instanceof net.minecraft.world.entity.animal.Wolf)
            return ((TamableAnimal)pet).getOwnerUUID();
        if(pet instanceof net.minecraft.world.entity.animal.horse.Horse horse)return horse.getOwnerUUID();
        return null;
    }

    static boolean train(LivingEntity pet,UUID player,long now){
        var d=pet.getPersistentData();
        if(!player.equals(owner(pet)) || d.getInt(RANK)>=10)return false;
        if(d.contains(LAST) && now-d.getLong(LAST)<1200)return false;
        d.putInt(RANK,d.getInt(RANK)+1);
        d.putLong(LAST,now);
        return true;
    }

    static boolean trail(LivingEntity pet,Player owner,long now){
        var d=pet.getPersistentData();
        if(!owner.getUUID().equals(owner(pet)) || !d.contains(LAST) || d.getInt(RANK)>=10 ||
            !d.contains(ID+"_origin") || d.getBoolean(ID+"_trek") ||
            !pet.level().dimension().location().toString().equals(d.getString(ID+"_dimension")))return false;
        BlockPos start=BlockPos.of(d.getLong(ID+"_origin"));
        if(start.distSqr(pet.blockPosition())<1024 || owner.distanceToSqr(pet)>36 || now-d.getLong(LAST)>=1200)return false;
        d.putLong(LAST,now-1200);
        d.putBoolean(ID+"_trek",true);
        return true;
    }

    @SubscribeEvent
    public void offer(PlayerInteractEvent.EntityInteract e){
        Player p=e.getEntity();
        if(!p.isShiftKeyDown() || !e.getItemStack().is(Items.AMETHYST_SHARD)
           || !(e.getTarget() instanceof LivingEntity pet) || !p.getUUID().equals(owner(pet)))return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if(!(p instanceof ServerPlayer))return;
        boolean ok=train(pet,p.getUUID(),p.level().getGameTime());
        if(ok){
            var d=pet.getPersistentData();
            d.putLong(ID+"_origin",pet.blockPosition().asLong());
            d.putString(ID+"_dimension",pet.level().dimension().location().toString());
            d.putBoolean(ID+"_trek",false);
            signal(pet);
            if(!p.isCreative())e.getItemStack().shrink(1);
        }
        p.displayClientMessage(Component.literal("Trust "+pet.getPersistentData().getInt(RANK)+"/10"+(ok?"":" | Resting or fully bonded")),true);
    }

    static void pulse(LivingEntity pet,Player p,int rank){
        if(pet instanceof net.minecraft.world.entity.animal.Cat){
            p.removeEffect(MobEffects.DARKNESS);
            p.removeEffect(MobEffects.CONFUSION);
            if(p.level().isNight())
                for(Monster m:p.level().getEntitiesOfClass(Monster.class,pet.getBoundingBox().inflate(6)))
                    if(!m.hasCustomName() && m.getMobType()==MobType.UNDEAD && m.getTarget()==p)m.setTarget(null);
        }
        if(pet instanceof net.minecraft.world.entity.animal.Wolf wolf && wolf.getTarget()!=null){
            p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,600));
            if(rank>=5)wolf.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,60));
        }
        if(pet instanceof net.minecraft.world.entity.animal.horse.Horse && p.getVehicle()==pet){
            pet.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,60,rank>=5?2:0));
            pet.addEffect(new MobEffectInstance(MobEffects.JUMP,60,rank>=5?1:0));
        }
        if(rank>=10)p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,60));
    }

    @SubscribeEvent
    public void tick(LivingEvent.LivingTickEvent e){
        LivingEntity pet=e.getEntity();
        if(pet.tickCount%40!=0 || !(pet.level() instanceof ServerLevel level) || owner(pet)==null)return;
        int rank=pet.getPersistentData().getInt(RANK);
        if(rank==0)return;
        Player p=level.getPlayerByUUID(owner(pet));
        if(p==null || p.distanceToSqr(pet)>(rank==10?100:36))return;
        if(trail(pet,p,level.getGameTime())){
            p.displayClientMessage(Component.literal("Trail complete | Ready to train"),true);
            signal(pet);
        }
        pulse(pet,p,rank);
        level.sendParticles(ParticleTypes.ENCHANT,pet.getX(),pet.getY()+1,pet.getZ(),9,.35,.2,.35,.1);
    }

    @GameTest(template = "empty")
    public static void ownerAndCooldown(GameTestHelper test) {
        var cat=test.spawn(EntityType.CAT,2,1,2);
        var owner=UUID.randomUUID();
        cat.setOwnerUUID(owner);
        test.assertTrue(!train(cat,UUID.randomUUID(),0),"Wrong owner");
        test.assertTrue(train(cat,owner,0) && !train(cat,owner,1199) && train(cat,owner,1200),"Cooldown");
        for(int i=2;i<10;i++)train(cat,owner,1200L*i);
        test.assertTrue(!train(cat,owner,20000) && cat.getPersistentData().getInt(RANK)==10,"Trust cap");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void catAura(GameTestHelper test) {
        var cat=test.spawn(EntityType.CAT,2,1,2);
        var p=test.makeMockPlayer();
        p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,80));
        pulse(cat,p,10);
        test.assertTrue(!p.hasEffect(MobEffects.DARKNESS) && p.hasEffect(MobEffects.DAMAGE_RESISTANCE),"Cat pulse failed");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void trailBoundaries(GameTestHelper test) {
        var cat=test.spawn(EntityType.CAT,2,1,2);
        var p=test.makeMockPlayer();
        p.setPos(cat.position());
        cat.setOwnerUUID(p.getUUID());
        train(cat,p.getUUID(),0);
        var d=cat.getPersistentData();
        d.putString(ID+"_dimension",cat.level().dimension().location().toString());
        d.putLong(ID+"_origin",cat.blockPosition().east(31).asLong());
        test.assertTrue(!trail(cat,p,100),"Short trip counted");
        d.putLong(ID+"_origin",cat.blockPosition().east(32).asLong());
        test.assertTrue(trail(cat,p,100) && !trail(cat,p,100) && train(cat,p.getUUID(),100),"Trail reward");
        test.succeed();
    }
}
