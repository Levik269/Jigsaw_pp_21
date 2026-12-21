package net.svisvi.jigsawpp.recipe;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.svisvi.jigsawpp.procedures.ut.LegacyPotionUtils;

import java.util.ArrayList;
import java.util.List;

public class ParsePotion {

    /**
     * 1.20.1 parseFromJson(JsonObject) read "potionStats" itself; the array is now decoded by
     * {@link RecipeCodecs#POTION_STATS} and this builds the same potion stack from it.
     */
    public static ItemStack parseFromJson(List<RecipeCodecs.PotionStat> potionStats){

        List<MobEffectInstance> efs = new ArrayList<MobEffectInstance>();

        for (int i = 0; i < potionStats.size(); i++){
            //System.out.println(PotionUtils.getMobEffects());
            Potion pot = byName(potionStats.get(i).potion());
            if (pot.getEffects().size() !=0) {
                Holder<MobEffect> me = pot.getEffects().get(0).getEffect();
                System.out.println(pot.getEffects().toString());
                efs.add(new MobEffectInstance(me, potionStats.get(i).duration(),
                        potionStats.get(i).amplifier()));
            }
        }

        ItemStack potionstack = new ItemStack(Items.POTION);
        potionstack = LegacyPotionUtils.setCustomEffects(potionstack, efs);
        return potionstack;
    }

    /**
     * 1.20.1 Potion#byName: the potion registry was defaulted, an unknown name gave the empty potion (no effects).
     * The 1.21 registry has no default, so an unknown name is mapped to "no effects" here.
     */
    private static final Potion NO_EFFECTS = new Potion();

    private static Potion byName(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        Potion potion = id == null ? null : BuiltInRegistries.POTION.get(id);
        return potion == null ? NO_EFFECTS : potion;
    }
}
