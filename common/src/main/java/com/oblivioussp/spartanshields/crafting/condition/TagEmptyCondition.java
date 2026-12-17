package com.oblivioussp.spartanshields.crafting.condition;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.oblivioussp.spartanshields.SpartanShields;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TagEmptyCondition implements SpartanCondition {
   public static final String ID = SpartanShields.ID + ":tag_empty";
   private static final ThreadLocal<ResourceManager> ACTIVE_RESOURCE_MANAGER = new ThreadLocal<>();

   private ResourceLocation tagLocation;

   public TagEmptyCondition() {
   }

   public TagEmptyCondition(ResourceLocation tagLocation) {
      this.tagLocation = tagLocation;
   }

   public static void beginResourceContext(ResourceManager resourceManager) {
      ACTIVE_RESOURCE_MANAGER.set(resourceManager);
   }

   public static void endResourceContext() {
      ACTIVE_RESOURCE_MANAGER.remove();
   }

   public ResourceLocation getTagLocation() {
      return this.tagLocation;
   }

   @Override
   public JsonObject write() {
      JsonObject json = new JsonObject();
      json.addProperty("type", ID);
      json.addProperty("tag", this.tagLocation == null ? "" : this.tagLocation.toString());
      return json;
   }

   @Override
   public TagEmptyCondition read(JsonObject json) {
      String raw = json.get("tag").getAsString();
      this.tagLocation = ResourceLocation.tryParse(raw);
      return this;
   }

   @Override
   public boolean test() {
      if (this.tagLocation == null) {
         return true;
      }

      ResourceManager rm = ACTIVE_RESOURCE_MANAGER.get();
      if (rm != null) {
         return !hasRegisteredItemInResourceManager(rm, this.tagLocation, new HashSet<>());
      }
      // Offline/unit-test fast path (before touching BuiltInRegistries in unbootstrapped JUnit environments)
      if (hasVanillaItemOnClasspath(this.tagLocation, new HashSet<>())) {
         return false;
      }
      try {
      TagKey<Item> key = TagKey.create(Registries.ITEM, this.tagLocation);
      boolean boundNonEmpty = BuiltInRegistries.ITEM.getTag(key).map(set -> set.size() > 0).orElse(false);
      if (boundNonEmpty) {
         return false;
      }
      } catch (Throwable ignored) {
      }
      return true;
   }

   private static ResourceLocation makeId(String ns, String path) {
      return ResourceLocation.fromNamespaceAndPath(ns, path);
   }

   private static ResourceLocation parseId(String raw) {
      return ResourceLocation.tryParse(raw);
   }

   private static boolean hasRegisteredItemInResourceManager(ResourceManager rm, ResourceLocation tagId, Set<String> visited) {
      if (tagId == null || !visited.add(tagId.toString())) {
         return false;
      }

      String[] dirs = new String[] { "tags/item", "tags/items" };
      List<String> entries = new ArrayList<>();
      for (String dir : dirs) {
         ResourceLocation fileId = makeId(tagId.getNamespace(), dir + "/" + tagId.getPath() + ".json");
         List<Resource> stack = rm.getResourceStack(fileId);
         if (stack.isEmpty()) {
            continue;
         }
         for (Resource res : stack) {
            try (InputStream in = res.open();
                 InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
               JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();
               if (obj.has("replace") && obj.get("replace").getAsBoolean()) {
                  entries.clear();
               }
               JsonArray values = obj.getAsJsonArray("values");
               if (values != null) {
                  for (JsonElement el : values) {
                     if (el.isJsonPrimitive()) {
                        entries.add(el.getAsString());
                     } else if (el.isJsonObject() && el.getAsJsonObject().has("id")) {
                        entries.add(el.getAsJsonObject().get("id").getAsString());
                     }
                  }
               }
            } catch (Exception ignored) {
            }
         }
         if (!entries.isEmpty()) {
            break;
         }
      }

      for (String entry : entries) {
         if (entry.startsWith("#")) {
            ResourceLocation subTag = parseId(entry.substring(1));
            if (hasRegisteredItemInResourceManager(rm, subTag, visited)) {
               return true;
            }
         } else {
            ResourceLocation itemId = parseId(entry);
            if (itemId != null && BuiltInRegistries.ITEM.containsKey(itemId)) {
               return true;
            }
         }
      }
      return false;
   }

   private static boolean hasVanillaItemOnClasspath(ResourceLocation tagId, Set<String> visited) {
      if (tagId == null || !visited.add(tagId.toString())) {
         return false;
      }
      String[] dirs = new String[] { "tags/item", "tags/items" };
      for (String dir : dirs) {
         String cpPath = "/data/" + tagId.getNamespace() + "/" + dir + "/" + tagId.getPath() + ".json";
         try (InputStream in = TagEmptyCondition.class.getResourceAsStream(cpPath)) {
            if (in == null) {
               continue;
            }
            JsonObject obj = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonArray values = obj.getAsJsonArray("values");
            if (values != null) {
               for (JsonElement el : values) {
                  String entry = el.isJsonPrimitive() ? el.getAsString()
                        : (el.isJsonObject() && el.getAsJsonObject().has("id") ? el.getAsJsonObject().get("id").getAsString() : "");
                  if (entry.startsWith("#")) {
                     ResourceLocation sub = parseId(entry.substring(1));
                     if (hasVanillaItemOnClasspath(sub, visited)) {
                        return true;
                     }
                  } else if (entry.startsWith("minecraft:")) {
                     return true;
                  }
               }
            }
         } catch (Exception ignored) {
         }
      }
      return false;
   }
}
