package com.slayeradvisor.data;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

@Getter
public enum RequiredGearRule
{
	SLAYER_HELM_OR_FACEMASK(
		"Slayer Helm or Facemask",
		"Prevents severe stat drain from Dust Devils & Smoke Devils",
		ItemID.SLAYER_FACEMASK,
		true,
		true,
		combine(slayerHelms(), ItemID.SLAYER_FACEMASK)
	),
	SLAYER_HELM_OR_NOSEPEG(
		"Slayer Helm or Nose Peg",
		"Prevents massive stat drain from Aberrant & Deviant Spectres",
		ItemID.SLAYER_NOSEPEG,
		true,
		true,
		combine(slayerHelms(), ItemID.SLAYER_NOSEPEG)
	),
	SLAYER_HELM_OR_EARMUFFS(
		"Slayer Helm or Earmuffs",
		"Blocks stat-draining screams from Banshees",
		ItemID.SLAYER_EARMUFFS,
		true,
		true,
		combine(slayerHelms(), ItemID.SLAYER_EARMUFFS)
	),
	SLAYER_HELM_OR_SPINY(
		"Slayer Helm or Spiny Helmet",
		"Prevents Wall Beasts from grabbing your head",
		ItemID.WALLBEAST_SPIKE_HELMET,
		true,
		true,
		combine(slayerHelms(), ItemID.WALLBEAST_SPIKE_HELMET)
	),
	SLAYER_HELM_OR_GOGGLES(
		"Slayer Helm or Reinforced Goggles",
		"Blocks blinding acid spray from Sourhogs",
		ItemID.SLAYER_REINFORCED_GOGGLES,
		true,
		true,
		combine(slayerHelms(), ItemID.SLAYER_REINFORCED_GOGGLES)
	),
	SLAYER_HELM_BOOST(
		"Slayer Helmet (Recommended)",
		"+16.67% damage & accuracy boost on task",
		ItemID.SLAYER_HELM_I,
		false,
		true,
		slayerHelmsAndMasks()
	),
	ROCK_HAMMER(
		"Rock Hammer (or Granite Hammer)",
		"Required to finish Gargoyles (auto-smashes if unlocked)",
		ItemID.SLAYER_ROCK_HAMMER,
		true,
		false,
		setOf(ItemID.SLAYER_ROCK_HAMMER, ItemID.GRANITE_HAMMER, ItemID.SLAYER_ROCK_THROWNHAMMER)
	),
	MIRROR_SHIELD(
		"Mirror Shield or V's Shield",
		"Prevents fatal stat drain from Basilisks & Cockatrice",
		ItemID.SLAYER_MIRROR_SHIELD,
		true,
		true,
		setOf(ItemID.SLAYER_MIRROR_SHIELD, ItemID.V_SHIELD)
	),
	LEAF_BLADED_OR_BROAD(
		"Leaf-Bladed Weapon or Broad Ammo",
		"Kurask & Turoth are immune to normal weapons",
		ItemID.LEAFBLADED_BATTLEAXE,
		true,
		false,
		setOf(
			ItemID.LEAFBLADED_BATTLEAXE,
			ItemID.LEAFBLADED_SWORD,
			ItemID.SLAYER_LEAFBLADED_SPEAR,
			ItemID.SLAYER_STAFF,
			ItemID.SLAYER_STAFF_ENCHANTED,
			ItemID.SLAYER_BROAD_BOLT,
			ItemID.SLAYER_BROAD_BOLT_AMETHYST,
			ItemID.SLAYER_BROAD_ARROWS
		)
	),
	BOOTS_OF_STONE(
		"Boots of Stone / Brimstone / Granite",
		"Protects against burning floor in Karuulm Slayer Dungeon (skipped with Kourend Elite)",
		ItemID.BOOTS_OF_STONE,
		true,
		true,
		setOf(ItemID.BOOTS_OF_STONE, ItemID.BOOTS_OF_BRIMSTONE, ItemID.GRANITE_BOOTS)
	),
	DRAGONFIRE_PROTECTION(
		"Antifire Potion or Dragonfire Shield",
		"Required protection against Dragonfire breath",
		ItemID._4DOSE4ANTIDRAGON,
		true,
		false,
		setOf(
			ItemID.DRAGONFIRE_SHIELD,
			ItemID.DRAGONFIRE_SHIELD_UNCHARGED,
			ItemID.DRAGONFIRE_WARD,
			ItemID.DRAGONFIRE_WARD_UNCHARGED,
			ItemID.ANTIDRAGONBREATHSHIELD,
			ItemID._4DOSE4ANTIDRAGON, ItemID._3DOSE4ANTIDRAGON, ItemID._2DOSE4ANTIDRAGON, ItemID._1DOSE4ANTIDRAGON,
			ItemID._4DOSE3ANTIDRAGON, ItemID._3DOSE3ANTIDRAGON, ItemID._2DOSE3ANTIDRAGON, ItemID._1DOSE3ANTIDRAGON,
			ItemID._4DOSE2ANTIDRAGON, ItemID._3DOSE2ANTIDRAGON, ItemID._2DOSE2ANTIDRAGON, ItemID._1DOSE2ANTIDRAGON,
			ItemID._4DOSE1ANTIDRAGON, ItemID._3DOSE1ANTIDRAGON, ItemID._2DOSE1ANTIDRAGON, ItemID._1DOSE1ANTIDRAGON
		)
	),
	WYVERN_SHIELD(
		"Elemental / Mind / DFS / Wyvern Shield",
		"Blocks freezing icy breath from Skeletal & Fossil Island Wyverns",
		ItemID.ELEMENTAL_MIND_SHIELD,
		true,
		true,
		setOf(
			ItemID.WYVERN_SHIELD,
			ItemID.WYVERN_SHIELD_UNCHARGED,
			ItemID.DRAGONFIRE_SHIELD,
			ItemID.DRAGONFIRE_SHIELD_UNCHARGED,
			ItemID.DRAGONFIRE_WARD,
			ItemID.DRAGONFIRE_WARD_UNCHARGED,
			ItemID.ELEMENTAL_MIND_SHIELD,
			ItemID.ELEMENTAL_SHIELD
		)
	),
	ANTIPOISON_OR_VENOM(
		"Antipoison / Antivenom",
		"Cures or prevents Poison / Venom damage on this task",
		ItemID.ANTIVENOM_4,
		true,
		false,
		setOf(
			ItemID.EXTENDED_ANTIVENOM_4, ItemID.EXTENDED_ANTIVENOM_3, ItemID.EXTENDED_ANTIVENOM_2, ItemID.EXTENDED_ANTIVENOM_1,
			ItemID.ANTIVENOM_4, ItemID.ANTIVENOM_3, ItemID.ANTIVENOM_2, ItemID.ANTIVENOM_1,
			ItemID.ANTIVENOM4, ItemID.ANTIVENOM3, ItemID.ANTIVENOM2, ItemID.ANTIVENOM1,
			ItemID.SERPENTINE_HELM_CHARGED, ItemID.SERPENTINE_HELM_CHARGED_CYAN, ItemID.SERPENTINE_HELM_CHARGED_RED,
			ItemID.ANTIDOTE__4, ItemID.ANTIDOTE__3, ItemID.ANTIDOTE__2, ItemID.ANTIDOTE__1,
			ItemID.ANTIDOTE_4, ItemID.ANTIDOTE_3, ItemID.ANTIDOTE_2, ItemID.ANTIDOTE_1,
			ItemID.SANFEW_SALVE_4_DOSE, ItemID.SANFEW_SALVE_3_DOSE, ItemID.SANFEW_SALVE_2_DOSE, ItemID.SANFEW_SALVE_1_DOSE,
			ItemID._4DOSE2ANTIPOISON, ItemID._3DOSE2ANTIPOISON, ItemID._2DOSE2ANTIPOISON, ItemID._1DOSE2ANTIPOISON,
			ItemID._4DOSEANTIPOISON, ItemID._3DOSEANTIPOISON, ItemID._2DOSEANTIPOISON, ItemID._1DOSEANTIPOISON
		)
	),
	BLISTERWOOD_OR_IVANDIS(
		"Blisterwood / Ivandis Flail / Sunspear",
		"Required to damage Vyrewatch Sentinels, Vampyre Juvinates, & Venators",
		ItemID.BLISTERWOOD_FLAIL,
		true,
		false,
		setOf(ItemID.BLISTERWOOD_FLAIL, ItemID.IVANDIS_FLAIL, ItemID.SUNSPEAR)
	),
	WITCHWOOD_ICON(
		"Witchwood Icon",
		"Blocks lethal 10% max-HP howl from Cave Horrors",
		ItemID.WITCHWOOD_ICON,
		true,
		true,
		setOf(ItemID.WITCHWOOD_ICON)
	),
	LIGHT_SOURCE(
		"Lit Light Source",
		"Required in Lumbridge Swamp Caves & Mos Le'Harmless Caves",
		ItemID.BULLSEYE_LANTERN_LIT,
		true,
		false,
		setOf(
			ItemID.BULLSEYE_LANTERN_LIT,
			ItemID.CANDLE_LANTERN_LIT,
			ItemID.CANDLE_LANTERN_BLACK_LIT,
			ItemID.OIL_LANTERN_LIT,
			ItemID.TOG_SAPPHIRE_LANTERN_LIT,
			ItemID.CAVE_GOBLIN_MINING_HELMET_LIT,
			ItemID.ABYSSAL_LANTERN,
			ItemID.ABYSSAL_LANTERN_NORMAL, ItemID.ABYSSAL_LANTERN_NORMAL_BLUE, ItemID.ABYSSAL_LANTERN_NORMAL_RED,
			ItemID.ABYSSAL_LANTERN_NORMAL_WHITE, ItemID.ABYSSAL_LANTERN_NORMAL_PURPLE, ItemID.ABYSSAL_LANTERN_NORMAL_GREEN,
			ItemID.ABYSSAL_LANTERN_OAK, ItemID.ABYSSAL_LANTERN_WILLOW, ItemID.ABYSSAL_LANTERN_MAPLE,
			ItemID.ABYSSAL_LANTERN_YEW, ItemID.ABYSSAL_LANTERN_BLISTERWOOD, ItemID.ABYSSAL_LANTERN_MAGIC,
			ItemID.ABYSSAL_LANTERN_REDWOOD,
			ItemID.SKILLCAPE_FIREMAKING,
			ItemID.SKILLCAPE_FIREMAKING_TRIMMED,
			ItemID.SKILLCAPE_MAX,
			ItemID.SKILLCAPE_MAX_WORN,
			ItemID.SKILLCAPE_MAX_FIRECAPE,
			ItemID.SKILLCAPE_MAX_INFERNALCAPE,
			ItemID.SKILLCAPE_MAX_ARDY,
			ItemID.SKILLCAPE_MAX_ASSEMBLER,
			ItemID.WINT_TORCH,
			ItemID.WINT_TORCH_OFFHAND,
			ItemID.SEERS_HEADBAND_ELITE,
			ItemID.SEERS_HEADBAND_HARD,
			ItemID.SEERS_HEADBAND_MEDIUM,
			ItemID.SEERS_HEADBAND_EASY,
			ItemID.SLAYER_BUGLAN_ON,
			ItemID.LIT_CANDLE,
			ItemID.TORCH_LIT
		)
	),
	LIT_BUG_LANTERN(
		"Lit Bug Lantern",
		"Required to damage Harpie Bug Swarms (33 Firemaking to light)",
		ItemID.SLAYER_BUGLAN_ON,
		true,
		true,
		setOf(ItemID.SLAYER_BUGLAN_ON)
	),
	FUNGICIDE_SPRAY(
		"Fungicide Spray (Charged)",
		"Required to finish Mutated Zygomites",
		ItemID.SLAYER_SPRAY_PUMP_10,
		true,
		false,
		setOf(
			ItemID.SLAYER_SPRAY_PUMP_10, ItemID.SLAYER_SPRAY_PUMP_9, ItemID.SLAYER_SPRAY_PUMP_8,
			ItemID.SLAYER_SPRAY_PUMP_7, ItemID.SLAYER_SPRAY_PUMP_6, ItemID.SLAYER_SPRAY_PUMP_5,
			ItemID.SLAYER_SPRAY_PUMP_4, ItemID.SLAYER_SPRAY_PUMP_3, ItemID.SLAYER_SPRAY_PUMP_2,
			ItemID.SLAYER_SPRAY_PUMP_1
		)
	),
	BAG_OF_SALT(
		"Bag of Salt",
		"Required to finish Rockslugs",
		ItemID.SLAYER_BAG_OF_SALT,
		true,
		false,
		setOf(ItemID.SLAYER_BAG_OF_SALT)
	),
	ICE_COOLER(
		"Ice Cooler",
		"Required to finish Desert Lizards",
		ItemID.SLAYER_ICY_WATER,
		true,
		false,
		setOf(ItemID.SLAYER_ICY_WATER)
	),
	INSULATED_BOOTS(
		"Insulated Boots",
		"Reduces shock damage from Killerwatts",
		ItemID.SLAYER_BOOTS,
		true,
		true,
		setOf(ItemID.SLAYER_BOOTS)
	),
	SLAYER_GLOVES(
		"Slayer Gloves",
		"Prevents Fever Spider disease attacks",
		ItemID.DEAL_SLAYER_GLOVES,
		true,
		true,
		setOf(ItemID.DEAL_SLAYER_GLOVES)
	),
	FISHING_EXPLOSIVE(
		"Fishing Explosive",
		"Required to lure Mogres from ominous fishing spots",
		ItemID.FISHING_EXPLOSIVE,
		true,
		false,
		setOf(ItemID.FISHING_EXPLOSIVE)
	),
	SLAYER_BELL(
		"Slayer Bell",
		"Required to draw Molanisks off cavern walls",
		ItemID.MOLANISK_BELL,
		true,
		false,
		setOf(ItemID.MOLANISK_BELL)
	),
	WATERSKIN(
		"Waterskin / Desert Amulet 4 / Circlet",
		"Protects against Kharidian Desert heat damage",
		ItemID.WATER_SKIN4,
		true,
		false,
		setOf(
			ItemID.WATER_SKIN4, ItemID.WATER_SKIN3, ItemID.WATER_SKIN2, ItemID.WATER_SKIN1,
			ItemID.DESERT_AMULET_ELITE,
			ItemID.WATER_CIRCLET_CHARGED
		)
	),
	LOOTING_BAG(
		"Looting Bag (Wilderness)",
		"Stores extra Wilderness Slayer drops safely while farming",
		ItemID.LOOTING_BAG_OPEN,
		false,
		false,
		setOf(ItemID.LOOTING_BAG_OPEN, ItemID.LOOTING_BAG)
	);

	private final String displayName;
	private final String reason;
	private final int iconItemId;
	private final boolean mandatory;
	private final boolean mustEquip;
	private final Set<Integer> matchingItemIds;

	RequiredGearRule(
		String displayName,
		String reason,
		int iconItemId,
		boolean mandatory,
		boolean mustEquip,
		Set<Integer> matchingItemIds)
	{
		this.displayName = displayName;
		this.reason = reason;
		this.iconItemId = iconItemId;
		this.mandatory = mandatory;
		this.mustEquip = mustEquip;
		this.matchingItemIds = matchingItemIds;
	}

	private static Set<Integer> setOf(int... ids)
	{
		Set<Integer> set = new LinkedHashSet<>(ids.length * 2);
		for (int id : ids)
		{
			set.add(id);
		}
		return Collections.unmodifiableSet(set);
	}

	private static Set<Integer> combine(Set<Integer> base, int... extras)
	{
		Set<Integer> set = new LinkedHashSet<>(base.size() + extras.length);
		set.addAll(base);
		for (int id : extras)
		{
			set.add(id);
		}
		return Collections.unmodifiableSet(set);
	}

	private static Set<Integer> slayerHelms()
	{
		return setOf(
			ItemID.SLAYER_HELM, ItemID.SLAYER_HELM_I, ItemID.SW_SLAYER_HELM_I, ItemID.PVPA_SLAYER_HELM_I,
			ItemID.SLAYER_HELM_BLACK, ItemID.SLAYER_HELM_I_BLACK, ItemID.SW_SLAYER_HELM_I_BLACK, ItemID.PVPA_SLAYER_HELM_I_BLACK,
			ItemID.SLAYER_HELM_GREEN, ItemID.SLAYER_HELM_I_GREEN, ItemID.SW_SLAYER_HELM_I_GREEN, ItemID.PVPA_SLAYER_HELM_I_GREEN,
			ItemID.SLAYER_HELM_RED, ItemID.SLAYER_HELM_I_RED, ItemID.SW_SLAYER_HELM_I_RED, ItemID.PVPA_SLAYER_HELM_I_RED,
			ItemID.SLAYER_HELM_PURPLE, ItemID.SLAYER_HELM_I_PURPLE, ItemID.SW_SLAYER_HELM_I_PURPLE, ItemID.PVPA_SLAYER_HELM_I_PURPLE,
			ItemID.SLAYER_HELM_TURQUOISE, ItemID.SLAYER_HELM_I_TURQUOISE, ItemID.SW_SLAYER_HELM_I_TURQUOISE, ItemID.PVPA_SLAYER_HELM_I_TURQUOISE,
			ItemID.SLAYER_HELM_HYDRA, ItemID.SLAYER_HELM_I_HYDRA, ItemID.SW_SLAYER_HELM_I_HYDRA, ItemID.PVPA_SLAYER_HELM_I_HYDRA,
			ItemID.SLAYER_HELM_TWISTED, ItemID.SLAYER_HELM_I_TWISTED, ItemID.SW_SLAYER_HELM_I_TWISTED, ItemID.PVPA_SLAYER_HELM_I_TWISTED,
			ItemID.SLAYER_HELM_JAD, ItemID.SLAYER_HELM_I_JAD, ItemID.SW_SLAYER_HELM_I_JAD, ItemID.PVPA_SLAYER_HELM_I_JAD,
			ItemID.SLAYER_HELM_VERZIK, ItemID.SLAYER_HELM_I_VERZIK, ItemID.SW_SLAYER_HELM_I_VERZIK, ItemID.PVPA_SLAYER_HELM_I_VERZIK,
			ItemID.SLAYER_HELM_ZUK, ItemID.SLAYER_HELM_I_ZUK, ItemID.SW_SLAYER_HELM_I_ZUK, ItemID.PVPA_SLAYER_HELM_I_ZUK,
			ItemID.SLAYER_HELM_ARAXYTE, ItemID.SLAYER_HELM_I_ARAXYTE, ItemID.SW_SLAYER_HELM_I_ARAXYTE, ItemID.PVPA_SLAYER_HELM_I_ARAXYTE,
			ItemID.SLAYER_HELM_HOODED, ItemID.SLAYER_HELM_I_HOODED, ItemID.SW_SLAYER_HELM_I_HOODED, ItemID.PVPA_SLAYER_HELM_I_HOODED,
			ItemID.LEAGUE_6_SLAYER_HELM1, ItemID.LEAGUE_6_SLAYER_HELM1_I, ItemID.SW_LEAGUE_6_SLAYER_HELM1_I, ItemID.PVPA_LEAGUE_6_SLAYER_HELM1_I,
			ItemID.LEAGUE_6_SLAYER_HELM2, ItemID.LEAGUE_6_SLAYER_HELM2_I, ItemID.SW_LEAGUE_6_SLAYER_HELM2_I, ItemID.PVPA_LEAGUE_6_SLAYER_HELM2_I
		);
	}

	private static Set<Integer> slayerHelmsAndMasks()
	{
		return combine(slayerHelms(),
			ItemID.HARMLESS_BLACK_MASK, ItemID.HARMLESS_BLACK_MASK_1, ItemID.HARMLESS_BLACK_MASK_2,
			ItemID.HARMLESS_BLACK_MASK_3, ItemID.HARMLESS_BLACK_MASK_4, ItemID.HARMLESS_BLACK_MASK_5,
			ItemID.HARMLESS_BLACK_MASK_6, ItemID.HARMLESS_BLACK_MASK_7, ItemID.HARMLESS_BLACK_MASK_8,
			ItemID.HARMLESS_BLACK_MASK_9, ItemID.HARMLESS_BLACK_MASK_10,
			ItemID.NZONE_BLACK_MASK, ItemID.NZONE_BLACK_MASK_1, ItemID.NZONE_BLACK_MASK_2,
			ItemID.NZONE_BLACK_MASK_3, ItemID.NZONE_BLACK_MASK_4, ItemID.NZONE_BLACK_MASK_5,
			ItemID.NZONE_BLACK_MASK_6, ItemID.NZONE_BLACK_MASK_7, ItemID.NZONE_BLACK_MASK_8,
			ItemID.NZONE_BLACK_MASK_9, ItemID.NZONE_BLACK_MASK_10,
			ItemID.SW_BLACK_MASK, ItemID.SW_BLACK_MASK_1, ItemID.SW_BLACK_MASK_2,
			ItemID.SW_BLACK_MASK_3, ItemID.SW_BLACK_MASK_4, ItemID.SW_BLACK_MASK_5,
			ItemID.SW_BLACK_MASK_6, ItemID.SW_BLACK_MASK_7, ItemID.SW_BLACK_MASK_8,
			ItemID.SW_BLACK_MASK_9, ItemID.SW_BLACK_MASK_10
		);
	}
}
