package net.svisvi.jigsawpp.fluid.ponos;
import net.svisvi.jigsawpp.client.extensions.ClientExtensionsProvider;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.svisvi.jigsawpp.JigsawPpMod;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.function.Consumer;

public class PonosFluidType extends FluidType implements ClientExtensionsProvider<IClientFluidTypeExtensions> {
//    private final ResourceLocation stillTexture; //текстуры и дрисня кароче нахой
//    private final ResourceLocation flowingTexure;
//    private final ResourceLocation overlayTexture;
//    private final int tintColor;
//    private final Vector3f fogColor; //цвет затемнения в воде нахой

    public PonosFluidType(
//            final ResourceLocation stillTexture, final  ResourceLocation flowingTexure, final ResourceLocation overlayTexture,
//                          final int tintColor, final Vector3f fogColor, final Properties properties
    ) {
        super(FluidType.Properties.create().fallDistanceModifier(0F).canExtinguish(true).supportsBoating(true).canHydrate(true).motionScale(-0.014D).temperature(400).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("entity.cow.milk"))).sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH));



//        super(FluidType.Properties.create().fallDistanceModifier(0F).canExtinguish(false).supportsBoating(true).canHydrate(true).motionScale(-0.014D).temperature(400).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
//                .sound(SoundActions.BUCKET_EMPTY, BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("entity.cow.milk"))).sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH));
//        this.stillTexture =stillTexture;
//        this.flowingTexure =flowingTexure;
//        this.overlayTexture = overlayTexture;
//        this.tintColor = tintColor;
//        this.fogColor = fogColor;
    }


    @Override
    // 1.20.1 initializeClient (Forge); registered through RegisterClientExtensionsEvent since NeoForge 21
        public void registerClientExtensions(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = ResourceLocation.parse("jigsaw_pp:block/drist_ponos_still"),
                    FLOWING_TEXTURE = ResourceLocation.parse("jigsaw_pp:block/drist_ponos_flow");

            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }

//            @Override
//            public int getTintColor() {
//                return 0xFFFFFF;
//            }
//
            @Override
            public ResourceLocation getOverlayTexture() {
                return ResourceLocation.withDefaultNamespace("textures/misc/underwater.png");
            }

            @Override
            public @NotNull Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
                return new Vector3f(56f / 255f, 30f / 255f, 05f / 255f);
            }

            @Override
            public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance, float partialTick, float nearDistance, float farDistance, FogShape shape) {
                RenderSystem.setShaderFogStart(0.0f);   // сразу начинается туман
                RenderSystem.setShaderFogEnd(3.0f);     // очень близко → непрозрачность
                RenderSystem.setShaderFogShape(FogShape.SPHERE);
                //индусы братья человеков
            }
        });
    }
}
