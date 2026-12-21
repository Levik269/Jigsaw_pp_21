package net.svisvi.jigsawpp.event;

import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.svisvi.jigsawpp.item.armor.SuicideVestItem;


@EventBusSubscriber
public class DamagedWithVestEvent {
    @SubscribeEvent
    // 1.20.1 LivingDamageEvent (after armor/absorption, before health changes) -> LivingDamageEvent.Pre (same place in actuallyHurt)
    public static void onEntityDeath(LivingDamageEvent.Pre event) {
        if (event != null && event.getEntity() != null) {
            //f (event.getEntity() instanceof Player player){
                if (event.getEntity().getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof SuicideVestItem vest){
                    if (event.getEntity().level().random.nextFloat() >= 0.95) {
                        vest.activate(event.getEntity().level(), event.getEntity().blockPosition(), event.getEntity(), event.getEntity(), event.getEntity(), event.getEntity().getItemBySlot(EquipmentSlot.CHEST));
                    }
//                    event.setResult(Event.Result.ALLOW);
                    return;
                }
            //} else if (event.getEntity().getItemBySlot(EquipmentSlot.CHEST))
                
        }
    }

}