package com.oblivioussp.spartanshields.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModItemTags {
   private static TagKey<Item> tag(String ns, String path) {
      return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(ns, path));
   }

   private static TagKey<Item> tag(String path) {
      return tag("spartanshields", path);
   }

   private static TagKey<Item> forgeTag(String path) {
      return tag("forge", path);
   }

   // Repair / crafting material tags.
   //
   // Note: the Forge release pointed these at Forge's common tags
   // (`forge:ingots/tin`, `forge:gems/diamond`, ...). Forge's tag layer does not exist on
   // Fabric, and Forge's `forge:not + forge:tag_empty` recipe conditions cannot be parsed by
   // vanilla either, so every material tag now lives in this mod's own namespace and is
   // pre-populated with the item ids of the known provider mods. Entries pointing at
   // uninstalled mods are silently dropped by the tag loader, so this stays forward
   // compatible.
   public static final TagKey<Item> TIN_INGOT = forgeTag("ingots/tin");
   public static final TagKey<Item> BRONZE_INGOT = forgeTag("ingots/bronze");
   public static final TagKey<Item> STEEL_INGOT = forgeTag("ingots/steel");
   public static final TagKey<Item> SILVER_INGOT = forgeTag("ingots/silver");
   public static final TagKey<Item> ELECTRUM_INGOT = forgeTag("ingots/electrum");
   public static final TagKey<Item> LEAD_INGOT = forgeTag("ingots/lead");
   public static final TagKey<Item> NICKEL_INGOT = forgeTag("ingots/nickel");
   public static final TagKey<Item> INVAR_INGOT = forgeTag("ingots/invar");
   public static final TagKey<Item> CONSTANTAN_INGOT = forgeTag("ingots/constantan");
   public static final TagKey<Item> PLATINUM_INGOT = forgeTag("ingots/platinum");
   public static final TagKey<Item> ALUMINUM_INGOT = forgeTag("ingots/aluminum");
   public static final TagKey<Item> MANASTEEL_INGOT = forgeTag("ingots/manasteel");
   public static final TagKey<Item> TERRASTEEL_INGOT = forgeTag("ingots/terrasteel");
   public static final TagKey<Item> ELEMENTIUM_INGOT = forgeTag("ingots/elementium");
   public static final TagKey<Item> OSMIUM_INGOT = forgeTag("ingots/osmium");
   public static final TagKey<Item> REFINED_GLOWSTONE_INGOT = forgeTag("ingots/refined_glowstone");
   public static final TagKey<Item> REFINED_OBSIDIAN_INGOT = forgeTag("ingots/refined_obsidian");
   public static final TagKey<Item> SIGNALUM_INGOT = forgeTag("ingots/signalum");
   public static final TagKey<Item> LUMIUM_INGOT = forgeTag("ingots/lumium");
   public static final TagKey<Item> ENDERIUM_INGOT = forgeTag("ingots/enderium");
   public static final TagKey<Item> COBBLESTONE = forgeTag("cobblestone");
   public static final TagKey<Item> OBSIDIAN = forgeTag("obsidian");
   public static final TagKey<Item> WOODEN_ROD = forgeTag("rods/wooden");

   // Vanilla material tags.
   public static final TagKey<Item> PLANKS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("minecraft", "planks"));
   public static final TagKey<Item> INGOTS_COPPER = forgeTag("ingots/copper");
   public static final TagKey<Item> INGOTS_IRON = forgeTag("ingots/iron");
   public static final TagKey<Item> INGOTS_GOLD = forgeTag("ingots/gold");
   public static final TagKey<Item> INGOTS_NETHERITE = forgeTag("ingots/netherite");
   public static final TagKey<Item> GEMS_DIAMOND = forgeTag("gems/diamond");
   public static final TagKey<Item> GEMS_LAPIS = forgeTag("gems/lapis");

   // Mod-owned behaviour tags.
   public static final TagKey<Item> BASIC_SHIELDS = tag("basic_shields");
   public static final TagKey<Item> TOWER_SHIELDS = tag("tower_shields");
   public static final TagKey<Item> SHIELDS_WITH_BASH = tag("shields_with_bash");
   public static final TagKey<Item> MANA_USING_ITEMS = tag("botania", "mana_using_items");

   private ModItemTags() {
   }
}
