package com.oblivioussp.spartanshields.fabric;

import com.oblivioussp.spartanshields.SpartanShields;
import com.oblivioussp.spartanshields.config.Config;
import com.oblivioussp.spartanshields.event.CommonEventHandler;
import com.oblivioussp.spartanshields.init.ModCreativeTabs;
import com.oblivioussp.spartanshields.init.ModEnchantments;
import com.oblivioussp.spartanshields.init.ModItems;
import com.oblivioussp.spartanshields.init.ModRecipes;
import com.oblivioussp.spartanshields.init.ModSounds;
import com.oblivioussp.spartanshields.init.ModStats;
import com.oblivioussp.spartanshields.network.NetworkHandler;
import com.oblivioussp.spartanshields.util.Log;
import net.fabricmc.api.ModInitializer;

/**
 * Fabric entrypoint. Mirrors the Forge one; everything below the platform boundary is shared code
 * from :common.
 */
public class SpartanShieldsFabric implements ModInitializer {
   @Override
   public void onInitialize() {
      Log.info("Constructing Mod: " + SpartanShields.NAME);

      ModItems.register();
      ModSounds.register();
      ModEnchantments.register();
      ModRecipes.register();
      ModCreativeTabs.register();

      NetworkHandler.init();
      ModStats.register();
      Config.INSTANCE.applyDurabilities();

      CommonEventHandler.register();
      com.oblivioussp.spartanshields.util.EnergyBridge.setExternalEnergyReader(stack -> {
         try {
            Class<?> esClass = Class.forName("team.reborn.energy.api.EnergyStorage");
            Object itemLookup = esClass.getField("ITEM").get(null);
            Class<?> ctxClass = Class.forName("net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext");
            Object ctx = ctxClass.getMethod("withConstant", net.minecraft.world.item.ItemStack.class).invoke(null, stack);
            Object storage = itemLookup.getClass().getMethod("find", net.minecraft.world.item.ItemStack.class, Object.class).invoke(itemLookup, stack, ctx);
            if (storage != null) {
               long amt = (Long) storage.getClass().getMethod("getAmount").invoke(storage);
               return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, amt));
            }
         } catch (Throwable ignored) {
         }
         return 0;
      });
   }
}
