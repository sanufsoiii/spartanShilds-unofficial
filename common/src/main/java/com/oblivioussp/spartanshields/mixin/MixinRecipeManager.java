package com.oblivioussp.spartanshields.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.oblivioussp.spartanshields.SpartanShields;
import com.oblivioussp.spartanshields.crafting.condition.SpartanConditions;
import com.oblivioussp.spartanshields.crafting.condition.TagEmptyCondition;
import com.oblivioussp.spartanshields.util.Log;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Stream;

@Mixin(RecipeManager.class)
public abstract class MixinRecipeManager {
   @ModifyVariable(method = "prepare", at = @At("HEAD"), argsOnly = true)
   private ResourceManager spartanshields$filterRecipesInResourceManager(ResourceManager resourceManager) {
      return new ResourceManager() {
         @Override
         public Set<String> getNamespaces() {
            return resourceManager.getNamespaces();
         }

         @Override
         public Optional<Resource> getResource(ResourceLocation location) {
            return resourceManager.getResource(location);
         }

         @Override
         public List<Resource> getResourceStack(ResourceLocation location) {
            return resourceManager.getResourceStack(location);
         }

         @Override
         public Map<ResourceLocation, Resource> listResources(String path, Predicate<ResourceLocation> filter) {
            Map<ResourceLocation, Resource> raw = resourceManager.listResources(path, filter);
            if (!"recipe".equals(path) && !"recipes".equals(path)) {
               return raw;
            }
            Map<ResourceLocation, Resource> filtered = new TreeMap<>();
            int spartanTotal = 0;
            int removed = 0;
            TagEmptyCondition.beginResourceContext(resourceManager);
            try {
               for (Map.Entry<ResourceLocation, Resource> entry : raw.entrySet()) {
                  ResourceLocation id = entry.getKey();
                  if (!SpartanShields.ID.equals(id.getNamespace())) {
                     filtered.put(id, entry.getValue());
                     continue;
                  }
                  spartanTotal++;
                  boolean keep = true;
                  try (InputStreamReader reader = new InputStreamReader(entry.getValue().open(), StandardCharsets.UTF_8)) {
                     JsonElement parsed = JsonParser.parseReader(reader);
                     if (parsed != null && parsed.isJsonObject()) {
                        keep = SpartanConditions.testRecipe(parsed.getAsJsonObject());
                     }
                  } catch (Exception ignored) {
                  }
                  if (keep) {
                     filtered.put(id, entry.getValue());
                  } else {
                     removed++;
                  }
               }
            } finally {
               TagEmptyCondition.endResourceContext();
            }
            Log.info("Loaded " + (spartanTotal - removed) + " Spartan Shields recipe(s) (" + removed + " disabled by conditions out of " + spartanTotal + " total)");
            return filtered;
         }

         @Override
         public Map<ResourceLocation, List<Resource>> listResourceStacks(String path, Predicate<ResourceLocation> filter) {
            return resourceManager.listResourceStacks(path, filter);
         }

         @Override
         public Stream<PackResources> listPacks() {
            return resourceManager.listPacks();
         }
      };
   }
}
