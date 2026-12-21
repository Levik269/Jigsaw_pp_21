package net.svisvi.jigsawpp.client.screen;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.client.screen.purgen_factory.PurgenFactoryMenu;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> REGISTRY = 
            DeferredRegister.create(Registries.MENU, JigsawPpMod.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<PurgenFactoryMenu>> PURGEN_FACTORY_MENU =
            registerMenuTypes("purgen_factory_menu", PurgenFactoryMenu::new);

    private static <T extends AbstractContainerMenu>DeferredHolder<MenuType<?>, MenuType<T>> registerMenuTypes(String name, IContainerFactory<T> factory) {
        return REGISTRY.register(name, () -> IMenuTypeExtension.create(factory));
    }

    public static void register(IEventBus eventBus){
        REGISTRY.register(eventBus);
    }
}
