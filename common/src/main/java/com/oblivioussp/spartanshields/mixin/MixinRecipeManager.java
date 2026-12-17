package com.oblivioussp.spartanshields.mixin;

import com.google.gson.JsonElement;
import com.oblivioussp.spartanshields.SpartanShields;
import com.oblivioussp.spartanshields.crafting.condition.SpartanConditions;
import com.oblivioussp.spartanshields.crafting.condition.TagEmptyCondition;
import com.oblivioussp.spartanshields.util.Log;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;
import java.util.Map;

@Mixin(RecipeManager.class)
public abstract class MixinRecipeManager {
   @Inject(method = "apply", at = @At("HEAD"))
   private void spartanshields$filterByConditions(Map<ResourceLocation, JsonElement> recipes, ResourceManager resourceManager,
                                                  ProfilerFiller profiler, CallbackInfo callback) {
      if (recipes.isEmpty()) {
         return;
      }

      TagEmptyCondition.beginResourceContext(resourceManager);
      try {
         Map<ResourceLocation, JsonElement> filtered = new Object2ObjectOpenHashMap<>(recipes);
         Iterator<Map.Entry<ResourceLocation, JsonElement>> iterator = filtered.entrySet().iterator();
         int removed = 0;

         while (iterator.hasNext()) {
            Map.Entry<ResourceLocation, JsonElement> entry = iterator.next();
            if (!SpartanShields.ID.equals(entry.getKey().getNamespace())) {
               continue;
            }
            if (!entry.getValue().isJsonObject()) {
               continue;
            }

            if (!SpartanConditions.testRecipe(entry.getValue().getAsJsonObject())) {
               iterator.remove();
               removed++;
            }
         }

         int spartanTotal = 0;
         for (ResourceLocation id : recipes.keySet()) {
            if (SpartanShields.ID.equals(id.getNamespace())) {
               spartanTotal++;
            }
         }
         Log.info("Loaded " + (spartanTotal - removed) + " Spartan Shields recipe(s) (" + removed + " disabled by conditions out of " + spartanTotal + " total)");

         recipes.clear();
         recipes.putAll(filtered);
      } finally {
         TagEmptyCondition.endResourceContext();
      }
   }
}
