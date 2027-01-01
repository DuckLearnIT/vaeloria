package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.item.RpgBow;
import io.github.ducklearnit.vaeloria.item.RpgShield;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.lwjgl.glfw.GLFW;

/** Đăng ký hình, phím và HUD. Không bao giờ gán phím K. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    static final KeyMapping DODGE = key("dodge", GLFW.GLFW_KEY_LEFT_ALT);
    static final KeyMapping ULTIMATE = key("ultimate", GLFW.GLFW_KEY_R);
    static final KeyMapping SKILL = key("skill", GLFW.GLFW_KEY_G);
    static final KeyMapping MOUNT = key("mount", GLFW.GLFW_KEY_V);
    static final KeyMapping MAP = key("map", GLFW.GLFW_KEY_M);
    static final KeyMapping JOURNAL = key("journal", GLFW.GLFW_KEY_J);
    private static final ModelLayerLocation ARMOR = new ModelLayerLocation(Vaeloria.id("armor"), "main");

    private ClientSetup() {}

    private static KeyMapping key(String id, int code) {
        return new KeyMapping("key.vaeloria." + id, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, code, "key.categories.vaeloria");
    }

    /** Hình cung theo độ kéo, hình khiên lúc đang giơ. */
    @SubscribeEvent
    public static void onSetup(FMLClientSetupEvent event) {
        io.github.ducklearnit.vaeloria.magic.PropEntity.look = io.github.ducklearnit.vaeloria.client.fx.Auras::tick;
        io.github.ducklearnit.vaeloria.combat.SpellEntity.trace = spell -> io.github.ducklearnit.vaeloria.client.fx.Shots.tick(spell, spell.element(), spell.size());
        io.github.ducklearnit.vaeloria.combat.Shaft.trace = io.github.ducklearnit.vaeloria.client.fx.Draws::trace;
        io.github.ducklearnit.vaeloria.mob.RpgMob.fade = io.github.ducklearnit.vaeloria.client.fx.Shots::fade;
        io.github.ducklearnit.vaeloria.mob.BoltEntity.trace = bolt -> {
            if (bolt.element() != null) {
                io.github.ducklearnit.vaeloria.client.fx.Shots.tick(bolt, bolt.element(), 0.75f);
            }
        };
        event.enqueueWork(() -> ForgeRegistries.ITEMS.getValues().forEach(item -> {
            if (item instanceof RpgBow) {
                ItemProperties.register(item, new ResourceLocation("pull"), (stack, level, holder, seed) ->
                        holder == null || holder.getUseItem() != stack ? 0 : (stack.getUseDuration() - holder.getUseItemRemainingTicks()) / 20f);
                ItemProperties.register(item, new ResourceLocation("pulling"), (stack, level, holder, seed) -> holder != null && holder.isUsingItem() && holder.getUseItem() == stack ? 1 : 0);
            } else if (item instanceof RpgShield) {
                ItemProperties.register(item, new ResourceLocation("blocking"), (stack, level, holder, seed) -> holder != null && holder.isUsingItem() && holder.getUseItem() == stack ? 1 : 0);
            }
        }));
    }

    @SubscribeEvent
    public static void onKeys(RegisterKeyMappingsEvent event) {
        event.register(DODGE);
        event.register(ULTIMATE);
        event.register(SKILL);
        event.register(MOUNT);
        event.register(MAP);
        event.register(JOURNAL);
    }

    static {
        io.github.ducklearnit.vaeloria.client.fx.Effects.onGround(Footprints::draw);
    }

    private static ModelLayerLocation layer(MobKind kind) {
        return new ModelLayerLocation(Vaeloria.id(kind.skin), "main");
    }

    @SubscribeEvent
    public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (MobKind kind : MobKind.values()) {
            if (kind.look != MobKind.Look.HUMAN) {
                event.registerLayerDefinition(layer(kind), () -> BeastModel.layer(kind.skin));
            }
        }
        event.registerLayerDefinition(ARMOR, () -> LayerDefinition.create(net.minecraft.client.model.PlayerModel.createMesh(new CubeDeformation(0.28f), false), 64, 64));
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.NPC.get(), NpcRenderer::new);
        event.registerEntityRenderer(ModEntities.FILM_ACTOR.get(), FilmActorRenderer::new);
        event.registerEntityRenderer(ModEntities.SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.HORSE.get(), LanternHorseRenderer::new);
        event.registerBlockEntityRenderer(io.github.ducklearnit.vaeloria.registry.ModBlocks.WHEEL.get(), WheelRenderer::new);
        event.registerEntityRenderer(ModEntities.SPELL.get(), SpellRenderer::new);
        event.registerEntityRenderer(ModEntities.PROP.get(), PropRenderer::new);
        event.registerEntityRenderer(ModEntities.ARROW.get(), PlayerArrowRenderer::new);
        event.registerEntityRenderer(ModEntities.SHAFT.get(), ShaftRenderer::new);
        event.registerEntityRenderer(ModEntities.SNARE.get(), SnareRenderer::new);
        event.registerEntityRenderer(ModEntities.BOLT.get(), BoltRenderer::new);
        ModEntities.MOBS.forEach((kind, type) -> event.registerEntityRenderer(type.get(), context -> kind.look == MobKind.Look.HUMAN
                ? MobRenderer.person(context, kind)
                : new MobRenderer<>(context, new BeastModel(context.bakeLayer(layer(kind)), kind.skin), kind, 1)));
    }

    @SubscribeEvent
    public static void onColors(net.minecraftforge.client.event.RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, index) -> level == null || pos == null ? 0x3F76E4 : net.minecraft.client.renderer.BiomeColors.getAverageWaterColor(level, pos),
                io.github.ducklearnit.vaeloria.registry.ModBlocks.SHALLOW_WATER.get());
    }

    @SubscribeEvent
    public static void onPlayerLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                boolean slim = skin.equals("slim");
                net.minecraftforge.fml.util.ObfuscationReflectionHelper.setPrivateValue(net.minecraft.client.renderer.entity.LivingEntityRenderer.class, renderer,
                        new io.github.ducklearnit.vaeloria.client.fx.BodyModel(event.getEntityModels().bakeLayer(slim ? net.minecraft.client.model.geom.ModelLayers.PLAYER_SLIM : net.minecraft.client.model.geom.ModelLayers.PLAYER), slim), "f_115290_");
                renderer.addLayer(new io.github.ducklearnit.vaeloria.client.fx.Arms<>(renderer));
                renderer.addLayer(new ArmorOverlay(renderer, event.getEntityModels().bakeLayer(ARMOR)));
            }
        }
    }

    @SubscribeEvent
    public static void onOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("rpg", Hud::render);
    }
}
