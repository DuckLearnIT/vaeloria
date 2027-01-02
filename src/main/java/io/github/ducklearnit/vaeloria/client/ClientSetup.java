package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.block.ShallowWaterBlock;
import io.github.ducklearnit.vaeloria.block.SpellIceBlock;
import io.github.ducklearnit.vaeloria.block.VeinBlock;
import io.github.ducklearnit.vaeloria.block.WheelBlock;
import io.github.ducklearnit.vaeloria.client.fx.Arms;
import io.github.ducklearnit.vaeloria.client.fx.BodyModel;
import io.github.ducklearnit.vaeloria.client.fx.Bows;
import io.github.ducklearnit.vaeloria.client.fx.Bulks;
import io.github.ducklearnit.vaeloria.client.fx.Staffs;
import io.github.ducklearnit.vaeloria.client.fx.Swords;
import io.github.ducklearnit.vaeloria.combat.Bulwark;
import io.github.ducklearnit.vaeloria.combat.Hunt;
import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.item.RpgBow;
import io.github.ducklearnit.vaeloria.item.RpgShield;
import io.github.ducklearnit.vaeloria.item.RpgWeapon;
import io.github.ducklearnit.vaeloria.item.StaffItem;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.lwjgl.glfw.GLFW;

/** Đăng ký hình, phím và HUD. Không bao giờ gán phím K. */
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
        return new KeyMapping("key.vaeloria." + id, InputConstants.Type.KEYSYM, code, "key.categories.vaeloria");
    }

    /** Hình cung theo độ kéo, hình khiên lúc đang giơ. */
    private static void models() {
        io.github.ducklearnit.vaeloria.magic.PropEntity.look = io.github.ducklearnit.vaeloria.client.fx.Auras::tick;
        io.github.ducklearnit.vaeloria.combat.SpellEntity.trace = spell -> io.github.ducklearnit.vaeloria.client.fx.Shots.tick(spell, spell.element(), spell.size());
        io.github.ducklearnit.vaeloria.combat.Shaft.trace = io.github.ducklearnit.vaeloria.client.fx.Draws::trace;
        io.github.ducklearnit.vaeloria.mob.RpgMob.fade = io.github.ducklearnit.vaeloria.client.fx.Shots::fade;
        io.github.ducklearnit.vaeloria.mob.BoltEntity.trace = bolt -> {
            if (bolt.element() != null) {
                io.github.ducklearnit.vaeloria.client.fx.Shots.tick(bolt, bolt.element(), 0.75f);
            }
        };
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item instanceof RpgBow) {
                ItemProperties.register(item, ResourceLocation.withDefaultNamespace("pull"), (stack, level, holder, seed) ->
                        holder == null || holder.getUseItem() != stack ? 0 : (stack.getUseDuration(holder) - holder.getUseItemRemainingTicks()) / 20f);
                ItemProperties.register(item, ResourceLocation.withDefaultNamespace("pulling"), (stack, level, holder, seed) -> holder != null && holder.isUsingItem() && holder.getUseItem() == stack ? 1 : 0);
            } else if (item instanceof RpgShield) {
                ItemProperties.register(item, ResourceLocation.withDefaultNamespace("blocking"), (stack, level, holder, seed) -> holder != null && holder.isUsingItem() && holder.getUseItem() == stack ? 1 : 0);
            }
        });
    }

    private static void keys() {
        KeyBindingHelper.registerKeyBinding(DODGE);
        KeyBindingHelper.registerKeyBinding(ULTIMATE);
        KeyBindingHelper.registerKeyBinding(SKILL);
        KeyBindingHelper.registerKeyBinding(MOUNT);
        KeyBindingHelper.registerKeyBinding(MAP);
        KeyBindingHelper.registerKeyBinding(JOURNAL);
    }

    static {
        io.github.ducklearnit.vaeloria.client.fx.Effects.onGround(Footprints::draw);
    }

    private static ModelLayerLocation layer(MobKind kind) {
        return new ModelLayerLocation(Vaeloria.id(kind.skin), "main");
    }

    private static void layers() {
        for (MobKind kind : MobKind.values()) {
            if (kind.look != MobKind.Look.HUMAN) {
                EntityModelLayerRegistry.registerModelLayer(layer(kind), () -> BeastModel.layer(kind.skin));
            }
        }
        EntityModelLayerRegistry.registerModelLayer(ARMOR, () -> LayerDefinition.create(net.minecraft.client.model.PlayerModel.createMesh(new CubeDeformation(0.28f), false), 64, 64));
    }

    private static void renderers() {
        EntityRendererRegistry.register(ModEntities.NPC.get(), NpcRenderer::new);
        EntityRendererRegistry.register(ModEntities.FILM_ACTOR.get(), FilmActorRenderer::new);
        EntityRendererRegistry.register(ModEntities.SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        EntityRendererRegistry.register(ModEntities.HORSE.get(), LanternHorseRenderer::new);
        BlockEntityRenderers.register(io.github.ducklearnit.vaeloria.registry.ModBlocks.WHEEL.get(), WheelRenderer::new);
        EntityRendererRegistry.register(ModEntities.SPELL.get(), SpellRenderer::new);
        EntityRendererRegistry.register(ModEntities.PROP.get(), PropRenderer::new);
        EntityRendererRegistry.register(ModEntities.ARROW.get(), PlayerArrowRenderer::new);
        EntityRendererRegistry.register(ModEntities.SHAFT.get(), ShaftRenderer::new);
        EntityRendererRegistry.register(ModEntities.SNARE.get(), SnareRenderer::new);
        EntityRendererRegistry.register(ModEntities.BOLT.get(), BoltRenderer::new);
        ModEntities.MOBS.forEach((kind, type) -> EntityRendererRegistry.register(type.get(), context -> kind.look == MobKind.Look.HUMAN
                ? MobRenderer.person(context, kind)
                : new MobRenderer<>(context, new BeastModel(context.bakeLayer(layer(kind)), kind.skin), kind, 1)));
    }

    private static void colors() {
        ColorProviderRegistry.BLOCK.register((state, level, pos, index) -> level == null || pos == null ? 0x3F76E4 : net.minecraft.client.renderer.BiomeColors.getAverageWaterColor(level, pos),
                io.github.ducklearnit.vaeloria.registry.ModBlocks.SHALLOW_WATER.get());
    }

    private static void playerLayers() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerRenderer player) {
                boolean slim = player.getModel().slim;
                player.model = new BodyModel(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
                helper.register(new Arms<>(player));
                helper.register(new ArmorOverlay(player, context.bakeLayer(ARMOR)));
            }
        });
    }

    /** Vũ khí có hình dựng riêng bằng mã thay cho hình trong file model. */
    private static void weapons() {
        BuiltInRegistries.ITEM.forEach(item -> {
            Supplier<BlockEntityWithoutLevelRenderer> look = item instanceof StaffItem ? Staffs::get
                    : !(item instanceof RpgWeapon weapon) ? null
                    : Bulwark.is(weapon.styleId()) ? Bulks::get : Hunt.is(weapon.styleId()) ? Bows::get : Art.sword(weapon.styleId()) ? Swords::get : null;
            if (look != null) { // các bộ vẽ chỉ dựng được khi game đã mở xong, nên hỏi lúc vẽ
                BuiltinItemRendererRegistry.INSTANCE.register(item, (stack, mode, pose, buffers, light, overlay) -> look.get().renderByItem(stack, mode, pose, buffers, light, overlay));
            }
        });
    }

    /** Fabric không đọc render_type trong file model như Forge, nên lớp vẽ của từng khối khai ở đây. Khối mới mặc định là cutout: điểm ảnh trong suốt thì bỏ. */
    private static void blockLayers() {
        for (Block block : BuiltInRegistries.BLOCK) {
            if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(Vaeloria.MOD_ID) && !(block instanceof VeinBlock) && !(block instanceof WheelBlock)) {
                BlockRenderLayerMap.INSTANCE.putBlock(block, block instanceof ShallowWaterBlock || block instanceof SpellIceBlock ? RenderType.translucent() : RenderType.cutout());
            }
        }
    }

    static void register() {
        keys();
        blockLayers();
        models();
        layers();
        renderers();
        colors();
        playerLayers();
        weapons();
    }
}
