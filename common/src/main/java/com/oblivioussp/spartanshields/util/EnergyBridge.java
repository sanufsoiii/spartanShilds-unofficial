package com.oblivioussp.spartanshields.util;

import net.minecraft.world.item.ItemStack;

import java.util.function.ToIntFunction;

public final class EnergyBridge {
   private static volatile ToIntFunction<ItemStack> externalEnergyReader = stack -> 0;

   public static void setExternalEnergyReader(ToIntFunction<ItemStack> reader) {
      if (reader != null) {
         externalEnergyReader = reader;
      }
   }

   public static int getExternalEnergy(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return 0;
      }
      try {
         return Math.max(0, externalEnergyReader.applyAsInt(stack));
      } catch (Throwable ignored) {
         return 0;
      }
   }

   private EnergyBridge() {
   }
}
