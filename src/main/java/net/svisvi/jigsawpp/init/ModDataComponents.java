package net.svisvi.jigsawpp.init;

import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.BundleContents;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.svisvi.jigsawpp.JigsawPpMod;

import java.util.UUID;

/**
 * ItemStack data that 1.20.1 kept in the stack's CompoundTag. One typed component per old key;
 * all of them are saved and synced to clients like the tag was. Absent component = absent key,
 * readers use the same default the tag getters returned (0 / 0.0 / false / "").
 * See PORTING.md, table "NBT стаков → Data Components".
 */
public class ModDataComponents {
    public static final DeferredRegister.DataComponents REGISTRY =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, JigsawPpMod.MODID);

    // AbstractPiluleItem / PurgenPiluleBuilder: "purity", "duration_buff"
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> PURITY = REGISTRY.registerComponentType("purity",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> DURATION_BUFF = REGISTRY.registerComponentType("duration_buff",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    // PurgenGrenadeItem: "amplifier"
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> AMPLIFIER = REGISTRY.registerComponentType("amplifier",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    // AbstractPurgenRecipeHelperItem: "to_display", "int", "float", "float_alt"
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> TO_DISPLAY = REGISTRY.registerComponentType("to_display",
            b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> INT = REGISTRY.registerComponentType("int",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> FLOAT = REGISTRY.registerComponentType("float",
            b -> b.persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> FLOAT_ALT = REGISTRY.registerComponentType("float_alt",
            b -> b.persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT));

    // ChickMaskItem, Honk: "penis", "sus", "chick"
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> PENIS = REGISTRY.registerComponentType("penis",
            b -> b.persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SUS = REGISTRY.registerComponentType("sus",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> CHICK = REGISTRY.registerComponentType("chick",
            b -> b.persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE));

    // OnionItem: "cc2"
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> CC2 = REGISTRY.registerComponentType("cc2",
            b -> b.persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE));

    // ElephantPickaxeItem: "DigSpeed" (registry paths must be lower case)
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> DIG_SPEED = REGISTRY.registerComponentType("dig_speed",
            b -> b.persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE));

    // BeaverKnifeItem, EntityHurtWithBeaverKnife: "chance"
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> CHANCE = REGISTRY.registerComponentType("chance",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    // BeaverStaffItem: "victim"
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> VICTIM = REGISTRY.registerComponentType("victim",
            b -> b.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    // PurgenBundleItem: list tag "jigsaw_pp:pilules" -> list of stacks (vanilla BundleContents value: immutable, compares stacks by content)
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BundleContents>> PILULES = REGISTRY.registerComponentType("pilules",
            b -> b.persistent(BundleContents.CODEC).networkSynchronized(BundleContents.STREAM_CODEC).cacheEncoding());
}
