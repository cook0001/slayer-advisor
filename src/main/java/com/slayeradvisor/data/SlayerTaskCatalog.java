package com.slayeradvisor.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.runelite.api.gameval.ItemID;

import static com.slayeradvisor.data.CombatStyleRecommendation.*;
import static com.slayeradvisor.data.RequiredGearRule.*;
import static com.slayeradvisor.data.SlayerLocations.*;
import static com.slayeradvisor.data.SlayerMaster.*;

public final class SlayerTaskCatalog
{
	private static final List<SlayerTaskInfo> ALL_TASKS;
	private static final Map<String, SlayerTaskInfo> BY_ID;
	private static final Map<String, SlayerTaskInfo> BY_NORMALIZED_NAME;

	static
	{
		List<SlayerTaskInfo> list = new ArrayList<>(150);
		registerBeginnerTasks(list);
		registerMidLevelTasks(list);
		registerHighAndEndgameTasks(list);
		registerWildernessTasks(list);
		registerBossTasks(list);

		ALL_TASKS = Collections.unmodifiableList(list);
		Map<String, SlayerTaskInfo> idMap = new HashMap<>(list.size() * 2);
		Map<String, SlayerTaskInfo> nameMap = new HashMap<>(list.size() * 4);
		for (SlayerTaskInfo t : list)
		{
			idMap.put(t.getId(), t);
			registerLookup(nameMap, t.getDisplayName(), t);
		}
		for (SlayerTaskInfo t : list)
		{
			for (String alias : t.getAliases())
			{
				registerLookup(nameMap, alias, t);
			}
		}
		BY_ID = Collections.unmodifiableMap(idMap);
		BY_NORMALIZED_NAME = Collections.unmodifiableMap(nameMap);
	}

	private SlayerTaskCatalog()
	{
	}

	public static List<SlayerTaskInfo> all()
	{
		return ALL_TASKS;
	}

	public static List<SlayerTaskInfo> tasksForMaster(SlayerMaster master)
	{
		List<SlayerTaskInfo> out = new ArrayList<>();
		for (SlayerTaskInfo t : ALL_TASKS)
		{
			if (t.isAssignedBy(master))
			{
				out.add(t);
			}
		}
		return out;
	}

	@Nullable
	public static SlayerTaskInfo findById(@Nullable String id)
	{
		return id != null ? BY_ID.get(id) : null;
	}

	@Nullable
	public static SlayerTaskInfo resolveByName(@Nullable String rawTaskName)
	{
		if (rawTaskName == null || rawTaskName.trim().isEmpty())
		{
			return null;
		}
		String key = normalize(rawTaskName);
		SlayerTaskInfo exact = lookupWithLeadingTheStripped(key);
		if (exact != null)
		{
			return exact;
		}
		if (key.endsWith("s"))
		{
			SlayerTaskInfo singular = lookupWithLeadingTheStripped(key.substring(0, key.length() - 1));
			if (singular != null)
			{
				return singular;
			}
		}
		else
		{
			SlayerTaskInfo plural = lookupWithLeadingTheStripped(key + "s");
			if (plural != null)
			{
				return plural;
			}
		}
		for (SlayerTaskInfo t : ALL_TASKS)
		{
			String dn = normalize(t.getDisplayName());
			if (dn.contains(key) || key.contains(dn))
			{
				return t;
			}
		}
		return null;
	}

	@Nullable
	private static SlayerTaskInfo lookupWithLeadingTheStripped(String normalizedKey)
	{
		SlayerTaskInfo hit = BY_NORMALIZED_NAME.get(normalizedKey);
		if (hit != null)
		{
			return hit;
		}
		if (normalizedKey.startsWith("the "))
		{
			return BY_NORMALIZED_NAME.get(normalizedKey.substring(4));
		}
		return null;
	}

	private static void registerLookup(Map<String, SlayerTaskInfo> map, String name, SlayerTaskInfo task)
	{
		if (name == null || name.trim().isEmpty())
		{
			return;
		}
		String norm = normalize(name);
		map.putIfAbsent(norm, task);
	}

	private static String normalize(String text)
	{
		return text.trim().toLowerCase(Locale.ROOT)
			.replace("'", "")
			.replace("-", " ")
			.replaceAll("\\s+", " ");
	}

	private static void registerBeginnerTasks(List<SlayerTaskInfo> list)
	{
		list.add(task("banshees", "Banshees", aliases("Twisted banshees"), 15, ItemID.SLAYER_EARMUFFS, MELEE,
			"Any melee / ranged", "None (Earmuffs / Slayer Helm mandatory)", true, false, "", "Beginner",
			"Twisted Banshees in Catacombs give great early herbs & prayer XP; Slayer Tower for quick kills.",
			gear(SLAYER_HELM_OR_EARMUFFS), locs(SLAYER_TOWER, CATACOMBS),
			w(TURAEL, 8, SPRIA, 8, MAZCHNA, 8, MORTIMER, 10)));

		list.add(task("bats", "Bats", aliases("Giant bats"), 1, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Any low-level weapon", "None", false, false, "", "Fast Points",
			"Kill Bats south-west of Silvarea (north of Paterdomus) for rapid Turael/Mazchna completion.",
			gear(SLAYER_HELM_BOOST), locs(CANIFIS_GHOULS, TAVERLEY_DUNGEON),
			w(TURAEL, 7, SPRIA, 7, MAZCHNA, 7)));

		list.add(task("bears", "Bears", aliases("Grizzly bears", "Black bears"), 1, ItemID.SLAYER_GEM, MELEE,
			"Any melee / ranged", "None (Protect from Melee vs Callisto/Artio)", false, false, "Callisto / Artio", "Fast Points",
			"Kill Bears east of Ardougne / south of Legends' Guild for Turael, or Artio/Callisto on Wilderness tasks.",
			gear(SLAYER_HELM_BOOST), locs(FELDIP_OGRES, WILDY_BOSS_CAVES, WILDY_OUTDOORS),
			w(TURAEL, 7, SPRIA, 7, MAZCHNA, 6, KRYSTILIA, 6)));

		list.add(task("birds", "Birds", aliases("Chickens", "Seagulls"), 1, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Fast weapon / darts", "None", false, false, "", "Fast Points",
			"Chickens at Lumbridge Farm or Terrorbirds at Gnome Stronghold finish in under 1 minute.",
			gear(SLAYER_HELM_BOOST), locs(PORT_SARIM_CHICKENS),
			w(TURAEL, 6, SPRIA, 6)));

		list.add(task("catablepon", "Catablepon", aliases("Catablepons"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Crush", "Protect from Magic (optional)", false, false, "", "Beginner",
			"Found on the 3rd level of Stronghold of Security.",
			gear(SLAYER_HELM_BOOST), locs(STRONGHOLD_SECURITY),
			w(MAZCHNA, 8)));

		list.add(task("cave-bugs", "Cave bugs", aliases(), 7, ItemID.BULLSEYE_LANTERN_LIT, MELEE,
			"Any fast weapon", "None", false, false, "", "Beginner",
			"Bring a lit Light Source (Bullseye lantern, Bruma torch, or Seers' headband) into Lumbridge Swamp Caves.",
			gear(LIGHT_SOURCE, SLAYER_HELM_BOOST), locs(LUMBRIDGE_SWAMP_CAVE),
			w(TURAEL, 8, SPRIA, 8, MAZCHNA, 8)));

		list.add(task("cave-crawlers", "Cave crawlers", aliases(), 10, ItemID.ANTIVENOM_4, MELEE,
			"Any melee / ranged", "None (bring Antipoison)", true, false, "", "Beginner",
			"Fast kills in Fremennik Slayer Dungeon or Lumbridge Swamp Caves; bring Antipoison.",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(FREMENNIK_CAVE, LUMBRIDGE_SWAMP_CAVE),
			w(TURAEL, 8, SPRIA, 8, MAZCHNA, 8, MORTIMER, 10)));

		list.add(task("cave-slimes", "Cave slimes", aliases(), 17, ItemID.ANTIVENOM_4, MELEE,
			"Any melee / ranged", "None (bring Antipoison + Light)", false, false, "", "Beginner",
			"Bring both a lit Light Source and Antipoison in Lumbridge Swamp Caves.",
			gear(LIGHT_SOURCE, ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(LUMBRIDGE_SWAMP_CAVE),
			w(TURAEL, 8, SPRIA, 8, MAZCHNA, 8)));

		list.add(task("cockatrice", "Cockatrice", aliases("Cockatrices"), 25, ItemID.SLAYER_MIRROR_SHIELD, MELEE,
			"Melee (1H weapon with Mirror Shield)", "None (Mirror / V's Shield mandatory)", true, false, "", "Beginner",
			"Always equip a Mirror Shield or V's Shield; drops Medium Clue Scrolls and Limpwurt Roots.",
			gear(MIRROR_SHIELD, SLAYER_HELM_BOOST), locs(FREMENNIK_CAVE),
			w(MAZCHNA, 8, VANNAKA, 8)));

		list.add(task("cows", "Cows", aliases("Cow calves"), 1, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Any fast weapon / darts", "None", false, false, "", "Fast Points",
			"Lumbridge Cow Field east of the river.",
			gear(SLAYER_HELM_BOOST), locs(LUMBRIDGE_COWS),
			w(TURAEL, 8, SPRIA, 8)));

		list.add(task("crabs", "Crabs", aliases("Sand crabs", "Rock crabs", "Ammonite crabs"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Ranged", "None", false, false, "", "AFK",
			"Very AFK at Hosidius Sand Crabs, Fossil Island Ammonite Crabs, or Waterbirth Rock Crabs.",
			gear(SLAYER_HELM_BOOST), locs(SAND_CRABS, WATERBIRTH),
			w(MAZCHNA, 8, VANNAKA, 8, CHAELDAR, 8)));

		list.add(task("crawling-hands", "Crawling Hands", aliases("Crawling hand"), 5, ItemID.SLAYER_GEM, MELEE,
			"Any fast weapon", "None", true, false, "", "Fast Points",
			"Ground floor of Slayer Tower right by the entrance.",
			gear(SLAYER_HELM_BOOST), locs(SLAYER_TOWER),
			w(TURAEL, 8, SPRIA, 8, MAZCHNA, 8, MORTIMER, 10)));

		list.add(task("desert-lizards", "Desert lizards", aliases("Lizards", "Sulphur lizards"), 22, ItemID.SLAYER_ICY_WATER, MELEE,
			"Melee", "None (Ice Cooler mandatory)", false, false, "", "Beginner",
			"Bring Ice Coolers & Waterskins in Kharidian Desert, or kill Sulphur Lizards in Karuulm (no Ice Cooler needed).",
			gear(ICE_COOLER, WATERSKIN, SLAYER_HELM_BOOST), locs(DESERT_LIZARDS, KARUULM),
			w(TURAEL, 8, SPRIA, 8, MAZCHNA, 8)));

		list.add(task("dogs", "Dogs", aliases("Jackals", "Guard dogs"), 1, ItemID.SLAYER_GEM, MELEE,
			"Any fast weapon", "None", false, false, "", "Fast Points",
			"Jackals north of Pollnivneach or Guard Dogs in Ardougne/Brimhaven Dungeon.",
			gear(SLAYER_HELM_BOOST), locs(DESERT_LIZARDS, BRIMHAVEN_DUNGEON),
			w(TURAEL, 7, SPRIA, 7, MAZCHNA, 7)));

		list.add(task("dwarves", "Dwarves", aliases("Dwarf"), 1, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Any fast weapon / cannon", "None", false, false, "", "Fast Points",
			"Dwarven Mine entrance or Keldagrim for quick Turael/Spria tasks.",
			gear(SLAYER_HELM_BOOST), locs(DWARVEN_MINE),
			w(TURAEL, 7, SPRIA, 7)));

		list.add(task("flesh-crawlers", "Flesh Crawlers", aliases("Flesh crawler", "Fleshcrawlers"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / AFK", "None", false, false, "", "AFK",
			"2nd level of Stronghold of Security; auto-aggressive and drops Ranarr weeds.",
			gear(SLAYER_HELM_BOOST), locs(STRONGHOLD_SECURITY),
			w(MAZCHNA, 7)));

		list.add(task("ghosts", "Ghosts", aliases("Ankou"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Salve Amulet", "None", false, false, "", "Fast Points",
			"Catacombs of Kourend or Taverley Dungeon; Ankous also count as Ghosts.",
			gear(SLAYER_HELM_BOOST), locs(CATACOMBS, TAVERLEY_DUNGEON, VARROCK_SEWERS),
			w(TURAEL, 7, SPRIA, 7, MAZCHNA, 7)));

		list.add(task("ghouls", "Ghouls", aliases("Ghoul"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Cannon", "None", false, false, "", "Beginner",
			"West of Canifis near the Paterdomus temple; cannonable.",
			gear(SLAYER_HELM_BOOST), locs(CANIFIS_GHOULS),
			w(MAZCHNA, 7, VANNAKA, 7)));

		list.add(task("goblins", "Goblins", aliases("Goblin"), 1, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Fast weapon / cannon", "None", false, false, "", "Fast Points",
			"Lumbridge Goblin Village east of the bridge.",
			gear(SLAYER_HELM_BOOST), locs(LUMBRIDGE_GOBLINS),
			w(TURAEL, 7, SPRIA, 7)));

		list.add(task("hill-giants", "Hill Giants", aliases("Hill giant", "Obor"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Cannon", "None", false, false, "Obor", "Beginner",
			"Catacombs of Kourend, Edgeville Dungeon, or Shayzien Giant Pit; drops Giant Keys for Obor.",
			gear(SLAYER_HELM_BOOST), locs(EDGEVILLE_DUNGEON, CATACOMBS, WILDY_OUTDOORS),
			w(MAZCHNA, 7, VANNAKA, 7, KRYSTILIA, 3)));

		list.add(task("hobgoblins", "Hobgoblins", aliases("Hobgoblin"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Cannon", "None", false, false, "", "Beginner",
			"Asgarnian Ice Dungeon, Edgeville Dungeon, or Crafting Guild peninsula.",
			gear(SLAYER_HELM_BOOST), locs(ASGARNIAN_ICE_DUNGEON, EDGEVILLE_DUNGEON),
			w(MAZCHNA, 7, VANNAKA, 7)));

		list.add(task("icefiends", "Icefiends", aliases("Icefiend"), 1, ItemID.SLAYER_GEM, MELEE,
			"Any fast weapon", "None", false, false, "", "Fast Points",
			"Top of Ice Mountain west of Edgeville / Barbarian Village.",
			gear(SLAYER_HELM_BOOST), locs(DWARVEN_MINE),
			w(TURAEL, 8, SPRIA, 8)));

		list.add(task("killerwatts", "Killerwatts", aliases("Killerwatt"), 37, ItemID.SLAYER_BOOTS, MELEE,
			"Melee", "Protect from Melee (Insulated Boots mandatory)", false, false, "", "Skip/Block",
			"Wear Insulated Boots; enter portal on the top floor of Draynor Manor.",
			gear(INSULATED_BOOTS, SLAYER_HELM_BOOST), locs(KILLERWATT_PLANE),
			w(MAZCHNA, 6)));

		list.add(task("minotaurs", "Minotaurs", aliases("Minotaur"), 1, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Any fast weapon", "None", false, false, "", "Fast Points",
			"1st level of Stronghold of Security right inside the entrance.",
			gear(SLAYER_HELM_BOOST), locs(STRONGHOLD_SECURITY),
			w(TURAEL, 7, SPRIA, 7)));

		list.add(task("mogres", "Mogres", aliases("Mogre"), 32, ItemID.FISHING_EXPLOSIVE, MELEE,
			"Melee", "None", false, false, "", "Beginner",
			"Throw Fishing Explosives at ominous fishing spots at Mudskipper Point; drops Flippers.",
			gear(FISHING_EXPLOSIVE, SLAYER_HELM_BOOST), locs(MUDSKIPPER_MOGRES),
			w(MAZCHNA, 8, VANNAKA, 7)));

		list.add(task("monkeys", "Monkeys", aliases("Monkey"), 1, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Fast weapon / darts", "None", false, false, "", "Fast Points",
			"Karamja Jungle south of the dock or Ardougne Zoo.",
			gear(SLAYER_HELM_BOOST), locs(KARAMJA_MONKEYS),
			w(TURAEL, 6, SPRIA, 6)));

		list.add(task("pyrefiends", "Pyrefiends", aliases("Pyrelords"), 30, ItemID.SLAYER_GEM, MELEE,
			"Melee (Magic-based melee attack)", "Wear Magic defence armour (Dragonhide)", true, false, "", "Beginner",
			"Fremennik Slayer Dungeon or Smoke Dungeon; wear Dragonhide for Magic defence.",
			gear(SLAYER_HELM_BOOST), locs(FREMENNIK_CAVE),
			w(MAZCHNA, 8, VANNAKA, 8, MORTIMER, 10)));

		list.add(task("rats", "Rats", aliases("Giant rats", "Scurrius"), 1, ItemID.SLAYER_GEM, MELEE,
			"Fast weapon / Spine weapon (Scurrius)", "None (overhead prayers at Scurrius)", false, false, "Scurrius", "Fast Points",
			"Varrock Sewers for fast Turael kills or Scurrius boss for huge combat XP.",
			gear(SLAYER_HELM_BOOST), locs(VARROCK_SEWERS),
			w(TURAEL, 7, SPRIA, 7)));

		list.add(task("rockslugs", "Rockslugs", aliases("Rockslug"), 20, ItemID.SLAYER_BAG_OF_SALT, MELEE,
			"Melee", "None (Bag of Salt mandatory)", true, false, "", "Beginner",
			"Bring Bags of Salt in Fremennik Slayer Dungeon or Lumbridge Swamp Caves (auto-salt if unlocked).",
			gear(BAG_OF_SALT, SLAYER_HELM_BOOST), locs(FREMENNIK_CAVE, LUMBRIDGE_SWAMP_CAVE),
			w(MAZCHNA, 8)));

		list.add(task("scorpions", "Scorpions", aliases("Scorpion"), 1, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Fast weapon / Magic (Scorpia)", "None", false, false, "Scorpia", "Fast Points",
			"Al Kharid Mine for Turael/Mazchna, or Scorpion Pit / Scorpia on Wilderness tasks.",
			gear(SLAYER_HELM_BOOST), locs(AL_KHARID_SCORPIONS, WILDY_OUTDOORS),
			w(TURAEL, 7, SPRIA, 7, MAZCHNA, 7, KRYSTILIA, 6)));

		list.add(task("shades", "Shades", aliases("Loar shades", "Urium shades"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Salve Amulet", "None", false, false, "", "Beginner",
			"Catacombs of Kourend (Loar/other shades) or Mort'ton Catacombs.",
			gear(SLAYER_HELM_BOOST), locs(CATACOMBS, CANIFIS_GHOULS),
			w(MAZCHNA, 8, VANNAKA, 8)));

		list.add(task("skeletons", "Skeletons", aliases("Skeleton", "Calvar'ion"), 1, ItemID.SLAYER_GEM, MELEE,
			"Crush / Salve Amulet", "None", false, false, "Vet'ion / Calvar'ion", "Fast Points",
			"Catacombs of Kourend / Edgeville Dungeon for normal tasks, or Calvar'ion/Vet'ion on Krystilia.",
			gear(SLAYER_HELM_BOOST), locs(CATACOMBS, EDGEVILLE_DUNGEON, VARROCK_SEWERS, WILDY_BOSS_CAVES),
			w(TURAEL, 7, SPRIA, 7, MAZCHNA, 7, KRYSTILIA, 5)));

		list.add(task("sourhogs", "Sourhogs", aliases("Sourhog"), 1, ItemID.SLAYER_REINFORCED_GOGGLES, MELEE,
			"Melee / Ranged", "None (Reinforced Goggles / Slayer Helm mandatory)", false, false, "", "Beginner",
			"Spria exclusive task in Draynor Sourhog Cave; wear Reinforced Goggles or Slayer Helm.",
			gear(SLAYER_HELM_OR_GOGGLES), locs(SOURHOG_CAVE),
			w(SPRIA, 6)));

		list.add(task("spiders", "Spiders", aliases("Giant spiders", "Sarachnis", "Spindel"), 1, ItemID.SLAYER_GEM, MELEE,
			"Crush (Sarachnis / Venenatis)", "Protect from Melee/Ranged (bosses)", false, false, "Sarachnis / Spindel / Venenatis", "Fast Points",
			"Lumbridge/Varrock spiders for Turael, Sarachnis for pet/cudgel, or Spindel/Venenatis on Wilderness.",
			gear(SLAYER_HELM_BOOST), locs(VARROCK_SEWERS, SARACHNIS, WILDY_BOSS_CAVES),
			w(TURAEL, 6, SPRIA, 6, KRYSTILIA, 6)));

		list.add(task("wall-beasts", "Wall beasts", aliases("Wall beast"), 35, ItemID.WALLBEAST_SPIKE_HELMET, MELEE,
			"Melee", "None (Spiny Helmet / Slayer Helm + Light mandatory)", false, false, "", "Beginner",
			"Walk past holes in Lumbridge Swamp Caves wearing a Spiny Helmet or Slayer Helm with a lit Light Source.",
			gear(SLAYER_HELM_OR_SPINY, LIGHT_SOURCE), locs(LUMBRIDGE_SWAMP_CAVE),
			w(MAZCHNA, 7)));

		list.add(task("wolves", "Wolves", aliases("Ice wolves", "Big wolves"), 1, ItemID.SLAYER_GEM, MELEE,
			"Any melee / ranged", "None", false, false, "", "Fast Points",
			"White Wolf Mountain between Catherby and Taverley.",
			gear(SLAYER_HELM_BOOST), locs(WHITE_WOLF_MOUNTAIN),
			w(TURAEL, 7, SPRIA, 7, MAZCHNA, 7)));

		list.add(task("zombies", "Zombies", aliases("Armoured zombies", "Zombie pirates"), 1, ItemID.SLAYER_GEM, MELEE,
			"Crush / Burst (Armoured Zombies)", "Protect from Melee (Armoured Zombies)", false, false, "Vorkath (Zombified Spawn)", "Fast Points",
			"Varrock Sewers for Turael, Armoured Zombies for Zombie Axe, or Zombie Pirates on Krystilia.",
			gear(SLAYER_HELM_BOOST), locs(VARROCK_SEWERS, WILDY_OUTDOORS),
			w(TURAEL, 7, SPRIA, 7, MAZCHNA, 7, KRYSTILIA, 3)));
	}

	private static void registerMidLevelTasks(List<SlayerTaskInfo> list)
	{
		list.add(task("aberrant-spectres", "Aberrant spectres", aliases("Deviant spectres"), 60, ItemID.SLAYER_NOSEPEG, RANGED_CANNON,
			"Ranged / Cannon / Melee", "Protect from Magic (Nose Peg / Slayer Helm mandatory)", true, true, "", "Great GP",
			"Stronghold Slayer Cave (cannon) or Slayer Tower; great herb & seed drops (bring Herb Sack).",
			gear(SLAYER_HELM_OR_NOSEPEG), locs(STRONGHOLD_CAVE, SLAYER_TOWER, CATACOMBS),
			w(VANNAKA, 8, CHAELDAR, 8, KONAR, 6, NIEVE, 6, DURADEL, 7, MORTIMER, 10)));

		list.add(task("ankou", "Ankou", aliases("Ankous"), 1, ItemID.SLAYER_GEM, BURST_BARRAGE,
			"Burst/Barrage (Catacombs) or Cannon (Wildy)", "Protect from Melee", false, true, "", "Fast Points",
			"Very fast burst task in Catacombs of Kourend or cannon in Wilderness Slayer Cave.",
			gear(SLAYER_HELM_BOOST), locs(CATACOMBS, STRONGHOLD_SECURITY, WILDY_SLAYER_CAVE),
			w(VANNAKA, 8, KONAR, 5, NIEVE, 5, DURADEL, 5, KRYSTILIA, 6)));

		list.add(task("aviansies", "Aviansies", aliases("Aviansie"), 1, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Ranged / Chinchompas (Kree'arra)", "Protect from Ranged + God protection items", false, true, "Kree'arra", "Boss Task",
			"Requires 'Watch the Birdie' unlock; drops noted Addy Bars with Fremennik Hard, or fight Kree'arra.",
			gear(SLAYER_HELM_BOOST), locs(GOD_WARS, WILDY_GWD),
			w(CHAELDAR, 9, KONAR, 6, NIEVE, 6, DURADEL, 8, KRYSTILIA, 7)));

		list.add(task("basilisks", "Basilisks", aliases("Basilisk knights"), 40, ItemID.SLAYER_MIRROR_SHIELD, RANGED_CANNON,
			"Ranged (Knights) / Melee (Regular)", "Protect from Magic (Knights) + Mirror/V's Shield", true, true, "", "Great GP",
			"Requires 'Basilocked' for Duradel/Nieve/Konar; kill Basilisk Knights in Jormungand's Prison for Basilisk Jaw.",
			gear(MIRROR_SHIELD, SLAYER_HELM_BOOST), locs(JORMUNGAND, FREMENNIK_CAVE),
			w(VANNAKA, 8, CHAELDAR, 7, KONAR, 5, NIEVE, 6, DURADEL, 7, MORTIMER, 10)));

		list.add(task("black-demons", "Black demons", aliases("Demonic gorillas"), 1, ItemID.ARCLIGHT, DEMONBANE,
			"Demonbane (Emberlight / Arclight / Scorching Bow)", "Protect from Melee (or switches at Demonic Gorillas)", false, true, "Demonic Gorillas / Skotizo", "Boss Task",
			"Kill Demonic Gorillas for Zenyte Shards, cannon in Chasm of Fire / Wildy Cave, or block if chasing pure XP.",
			gear(SLAYER_HELM_BOOST), locs(CRASH_SITE_CAVERN, CHASM_OF_FIRE, CATACOMBS, WILDY_SLAYER_CAVE, TAVERLEY_DUNGEON, BRIMHAVEN_DUNGEON),
			w(CHAELDAR, 10, KONAR, 9, NIEVE, 9, DURADEL, 8, KRYSTILIA, 7)));

		list.add(task("bloodvelds", "Bloodvelds", aliases("Bloodveld", "Mutated bloodvelds"), 50, ItemID.SLAYER_HELM_I, RANGED_CANNON,
			"Cannon + Venator Bow / Melee (Magic-based melee)", "Protect from Melee (or high Magic defence)", true, true, "", "Burst/Fast XP",
			"Meiyerditch Labs (cannon) is top-tier Slayer XP; Catacombs of Kourend is very AFK with Bonecrusher.",
			gear(SLAYER_HELM_BOOST), locs(MEIYERDITCH_LAB, CATACOMBS, STRONGHOLD_CAVE, SLAYER_TOWER, IORWERTH_DUNGEON, WILDY_GWD),
			w(VANNAKA, 8, CHAELDAR, 8, KONAR, 9, NIEVE, 9, DURADEL, 8, KRYSTILIA, 4, MORTIMER, 8)));

		list.add(task("blue-dragons", "Blue dragons", aliases("Baby blue dragons", "Vorkath"), 1, ItemID._4DOSE4ANTIDRAGON, DRAGONBANE,
			"Dragonbane (DHL / DHCB) / Ranged", "Protect from Magic + Antifire/DFS", false, false, "Vorkath", "Boss Task",
			"Kill Vorkath for top-tier GP/hr, Myths' Guild for banking bones, or Baby Blue Dragons for quick points.",
			gear(DRAGONFIRE_PROTECTION, SLAYER_HELM_BOOST), locs(VORKATH_LAIR, MYTHS_GUILD, TAVERLEY_DUNGEON, CATACOMBS),
			w(VANNAKA, 7, CHAELDAR, 8, KONAR, 4, NIEVE, 4, DURADEL, 4)));

		list.add(task("brine-rats", "Brine rats", aliases("Brine rat"), 47, ItemID.SPADE, RANGED_CANNON,
			"Cannon / Melee", "None", false, false, "", "Fast Points",
			"Bring a Spade to enter Brine Rat Cavern; cannonable and drops Brine Sabre.",
			gear(SLAYER_HELM_BOOST), locs(BRINE_RAT_CAVERN),
			w(VANNAKA, 7, CHAELDAR, 7, KONAR, 2, NIEVE, 3)));

		list.add(task("cave-horrors", "Cave horrors", aliases("Cave horror"), 58, ItemID.WITCHWOOD_ICON, MELEE,
			"Melee / Cannon", "Protect from Melee (Witchwood Icon + Light mandatory)", true, true, "", "Great GP",
			"Drops Black Mask (core Ironman grind); always equip Witchwood Icon & carry a lit Light Source.",
			gear(WITCHWOOD_ICON, LIGHT_SOURCE, SLAYER_HELM_BOOST), locs(MOS_LE_HARMLESS_CAVE),
			w(CHAELDAR, 10, NIEVE, 5, DURADEL, 4, MORTIMER, 10)));

		list.add(task("crocodiles", "Crocodiles", aliases("Crocodile"), 1, ItemID.WATER_SKIN4, RANGED_CANNON,
			"Ranged / Melee", "None (bring Waterskins)", false, false, "", "Skip/Block",
			"Found along the River Elid in Kharidian Desert; bring Waterskins.",
			gear(WATERSKIN, SLAYER_HELM_BOOST), locs(DESERT_LIZARDS),
			w(VANNAKA, 6)));

		list.add(task("custodian-stalkers", "Custodian stalkers", aliases("Custodian stalker"), 54, ItemID.SLAYER_HELM_I, MELEE,
			"Melee / Ranged", "Protect from Melee / Magic", true, false, "", "Great GP",
			"Varlamore Slayer creatures unlocked via Shadows of Custodia.",
			gear(SLAYER_HELM_BOOST), locs(CUSTODIAN_CAVERN),
			w(CHAELDAR, 11, NIEVE, 8, MORTIMER, 8)));

		list.add(task("dagannoths", "Dagannoths", aliases("Dagannoth", "Dagannoth kings"), 1, ItemID.MCANNONBALL, RANGED_CANNON,
			"Cannon (Lighthouse) or Tribrid (DKs)", "Protect from Melee / Ranged", false, false, "Dagannoth Kings", "Burst/Fast XP",
			"Lighthouse basement with a Cannon is one of the fastest Slayer tasks in OSRS, or solo Dagannoth Kings.",
			gear(SLAYER_HELM_BOOST), locs(LIGHTHOUSE, CATACOMBS, WATERBIRTH),
			w(VANNAKA, 7, CHAELDAR, 11, KONAR, 8, NIEVE, 8, DURADEL, 9)));

		list.add(task("dust-devils", "Dust devils", aliases("Dust devil"), 65, ItemID.SLAYER_FACEMASK, BURST_BARRAGE,
			"Ice Burst / Barrage (Ancients)", "Protect from Melee (Slayer Helm / Facemask mandatory)", true, true, "", "Burst/Fast XP",
			"Top-tier Burst/Barrage XP & profit in Catacombs of Kourend or Wilderness Slayer Cave; extend this task.",
			gear(SLAYER_HELM_OR_FACEMASK), locs(CATACOMBS, WILDY_SLAYER_CAVE),
			w(VANNAKA, 8, CHAELDAR, 9, KONAR, 6, NIEVE, 6, DURADEL, 5, KRYSTILIA, 5, MORTIMER, 8)));

		list.add(task("elves", "Elves", aliases("Iorwerth warriors", "Mourner"), 1, ItemID.SLAYER_HELM_I, RANGED_CANNON,
			"Cannon + Melee/Ranged (Iorwerth Dungeon)", "Protect from Melee", false, false, "", "Fast Points",
			"Iorwerth Dungeon (Prifddinas) is cannonable and drops Crystal Shards & Enhanced Crystal Teleport Seeds.",
			gear(SLAYER_HELM_BOOST), locs(IORWERTH_DUNGEON),
			w(VANNAKA, 7, CHAELDAR, 8, NIEVE, 4, DURADEL, 4)));

		list.add(task("fever-spiders", "Fever spiders", aliases("Fever spider"), 42, ItemID.DEAL_SLAYER_GLOVES, MELEE,
			"Melee", "Wear Slayer Gloves (mandatory)", false, false, "", "Beginner",
			"Braindeath Island brewery basement; always wear Slayer Gloves.",
			gear(SLAYER_GLOVES, SLAYER_HELM_BOOST), locs(BRAINSTORM_BREWERY),
			w(VANNAKA, 7, CHAELDAR, 7)));

		list.add(task("fire-giants", "Fire giants", aliases("Fire giant", "Royal Titans"), 1, ItemID.SLAYER_HELM_I, MELEE,
			"Melee / Cannon (Stronghold) / Venator Bow", "Protect from Melee (or tank)", false, false, "Royal Titans", "AFK",
			"Very AFK in Catacombs of Kourend or fast with a cannon in Stronghold Slayer Cave; Royal Titans also count.",
			gear(SLAYER_HELM_BOOST), locs(CATACOMBS, STRONGHOLD_CAVE, KARUULM, BRIMHAVEN_DUNGEON, WILDY_OUTDOORS),
			w(VANNAKA, 7, CHAELDAR, 12, KONAR, 9, NIEVE, 9, DURADEL, 7, KRYSTILIA, 7)));

		list.add(task("greater-demons", "Greater demons", aliases("Tormented demons"), 1, ItemID.EMBERLIGHT, DEMONBANE,
			"Demonbane (Emberlight / Scorching Bow / Purging Staff)", "Protect from Melee (or switches at Tormented Demons)", false, true, "Tormented Demons / K'ril Tsutsaroth", "Great GP",
			"Kill Tormented Demons for huge Slayer XP + Tormented Synapses, K'ril at GWD, or cannon Chasm of Fire / Wildy Cave.",
			gear(SLAYER_HELM_BOOST), locs(TORMENTED_TEMPLE, CHASM_OF_FIRE, CATACOMBS, KARUULM, WILDY_SLAYER_CAVE, GOD_WARS, BRIMHAVEN_DUNGEON),
			w(CHAELDAR, 9, KONAR, 7, NIEVE, 7, DURADEL, 9, KRYSTILIA, 8)));

		list.add(task("gryphons", "Gryphons", aliases("Gryphon", "Shellbane gryphon"), 51, ItemID.SLAYER_HELM_I, MELEE,
			"Melee / Ranged", "Protect from Melee", false, true, "Shellbane Gryphon", "Boss Task",
			"Assigned by Vannaka through Duradel & Mortimer; fight Shellbane Gryphon for boss drops.",
			gear(SLAYER_HELM_BOOST), locs(GRYPHON_PEAK),
			w(VANNAKA, 10, CHAELDAR, 10, NIEVE, 7, DURADEL, 7, MORTIMER, 10)));

		list.add(taskWithWiki("harpie-bug-swarms", "Harpie Bug Swarms", "Harpie Bug Swarm", aliases("Harpie bug swarm"), 33, ItemID.SLAYER_BUGLAN_ON, MELEE,
			"Melee (1H weapon + Lit Bug Lantern)", "None (Lit Bug Lantern mandatory)", false, false, "", "Beginner",
			"East of Karamja; requires 33 Firemaking to light Bug Lantern and hold it in your off-hand.",
			gear(LIT_BUG_LANTERN, SLAYER_HELM_BOOST), locs(KARAMJA_MONKEYS),
			w(VANNAKA, 8)));

		list.add(task("hellhounds", "Hellhounds", aliases("Hellhound", "Cerberus"), 1, ItemID.SLAYER_HELM_I, MELEE,
			"Melee / Cannon (Stronghold) / Crush (Cerberus)", "Protect from Melee (or Cerberus ghost prayers)", false, false, "Cerberus", "Boss Task",
			"Fight Cerberus (91 Slayer) for Primordial/Pegasian/Eternal crystals, or AFK Catacombs / cannon Stronghold.",
			gear(SLAYER_HELM_BOOST), locs(CERBERUS_LAIR, CATACOMBS, STRONGHOLD_CAVE, TAVERLEY_DUNGEON, KARUULM, WILDY_SLAYER_CAVE),
			w(VANNAKA, 7, CHAELDAR, 9, KONAR, 8, NIEVE, 8, DURADEL, 10, KRYSTILIA, 7)));

		list.add(task("ice-giants", "Ice giants", aliases("Ice giant", "Royal Titans"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Fire spells", "None", false, false, "Royal Titans", "Beginner",
			"Asgarnian Ice Dungeon, Wilderness Slayer Cave, or Royal Titans.",
			gear(SLAYER_HELM_BOOST), locs(ASGARNIAN_ICE_DUNGEON, WILDY_SLAYER_CAVE),
			w(VANNAKA, 7, KRYSTILIA, 6)));

		list.add(task("ice-warriors", "Ice warriors", aliases("Ice warrior"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Crush", "None", false, false, "", "Beginner",
			"Asgarnian Ice Dungeon or Frozen Waste Plateau on Wilderness tasks.",
			gear(SLAYER_HELM_BOOST), locs(ASGARNIAN_ICE_DUNGEON, WILDY_OUTDOORS),
			w(MAZCHNA, 7, VANNAKA, 7, KRYSTILIA, 7)));

		list.add(task("infernal-mages", "Infernal Mages", aliases("Infernal mage"), 45, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Ranged / Melee with Magic defence", "Protect from Magic or high Magic defence", true, false, "", "Beginner",
			"Slayer Tower 1st floor; drops Mystic Boots (dark) and Mystic Hat (dark).",
			gear(SLAYER_HELM_BOOST), locs(SLAYER_TOWER),
			w(VANNAKA, 8, MORTIMER, 10)));

		list.add(task("jellies", "Jellies", aliases("Warped jellies"), 52, ItemID.SLAYER_HELM_I, BURST_BARRAGE,
			"Ice Burst / Barrage (Catacombs / Wildy)", "Protect from Melee (Magic-based melee attack)", true, false, "", "Burst/Fast XP",
			"Burst Warped Jellies in Catacombs of Kourend or Wilderness Slayer Cave; great Hard Clue drop rate.",
			gear(SLAYER_HELM_BOOST), locs(CATACOMBS, WILDY_SLAYER_CAVE, FREMENNIK_CAVE),
			w(VANNAKA, 8, CHAELDAR, 10, KONAR, 6, KRYSTILIA, 5, MORTIMER, 10)));

		list.add(task("jungle-horrors", "Jungle horrors", aliases("Jungle horror"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Cannon", "Protect from Melee", false, false, "", "Beginner",
			"South of Mos Le'Harmless town (no Witchwood Icon needed unlike Cave Horrors).",
			gear(SLAYER_HELM_BOOST), locs(MOS_LE_HARMLESS_CAVE),
			w(VANNAKA, 8, CHAELDAR, 10)));

		list.add(task("kalphite", "Kalphite", aliases("Kalphites"), 1, ItemID.KERIS_PARTISAN, RANGED_CANNON,
			"Cannon + Keris Partisan / Melee", "Protect from Melee (Soldiers/Guardians); Antipoison", false, false, "Kalphite Queen", "Fast Points",
			"Cannon Kalphite Workers in Kalphite Cave for 3-minute tasks, Soldiers for fast XP, or KQ for boss loot.",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(KALPHITE_CAVE, KALPHITE_LAIR),
			w(TURAEL, 6, SPRIA, 6, MAZCHNA, 6, VANNAKA, 7, CHAELDAR, 11, KONAR, 9, NIEVE, 9, DURADEL, 9)));

		list.add(task("kurasks", "Kurasks", aliases("Kurask"), 70, ItemID.LEAFBLADED_BATTLEAXE, MELEE,
			"Leaf-Bladed Battleaxe / Broad Bolts", "None (Leaf-bladed or Broad ammo mandatory)", true, false, "", "Great GP",
			"Iorwerth Dungeon (Prifddinas) or Fremennik Slayer Dungeon; good alchs & herbs (bring Herb Sack).",
			gear(LEAF_BLADED_OR_BROAD, SLAYER_HELM_BOOST), locs(IORWERTH_DUNGEON, FREMENNIK_CAVE),
			w(VANNAKA, 7, CHAELDAR, 12, KONAR, 3, NIEVE, 3, DURADEL, 4, MORTIMER, 10)));

		list.add(task("lesser-demons", "Lesser demons", aliases("Lesser demon"), 1, ItemID.ARCLIGHT, DEMONBANE,
			"Demonbane / Cannon", "Protect from Melee", false, false, "", "Beginner",
			"Chasm of Fire (cannon), Catacombs, Karuulm, or Wilderness Slayer Cave.",
			gear(SLAYER_HELM_BOOST), locs(CHASM_OF_FIRE, CATACOMBS, KARUULM, WILDY_SLAYER_CAVE),
			w(VANNAKA, 7, CHAELDAR, 9, KRYSTILIA, 6)));

		list.add(task("lesser-nagua", "Lesser Nagua", aliases("Sulphur nagua", "Frost nagua", "Earthen nagua"), 48, ItemID.SLAYER_HELM_I, MELEE,
			"Crush / Dual-hit Melee (Macuahuitl / Sulphur Blades)", "Protect from Melee (free prayer pots in Neypotzli)", false, false, "", "Burst/Fast XP",
			"Huge melee XP/hr in Neypotzli using free Moonlight potions crafted inside the dungeon.",
			gear(SLAYER_HELM_BOOST), locs(VARLAMORE_NEYPOTZLI),
			w(CHAELDAR, 4, KONAR, 2)));

		list.add(task("molanisks", "Molanisks", aliases("Molanisk"), 39, ItemID.MOLANISK_BELL, MELEE,
			"Melee", "None (Slayer Bell + Light Source mandatory)", false, false, "", "Skip/Block",
			"Dorgesh-Kaan South Dungeon; ring Slayer Bell to pull them off cavern walls.",
			gear(SLAYER_BELL, LIGHT_SOURCE, SLAYER_HELM_BOOST), locs(DORGESH_KAAN_CAVE),
			w(VANNAKA, 7)));

		list.add(task("moss-giants", "Moss giants", aliases("Moss giant", "Bryophyta"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Cannon (Iorwerth / Wildy)", "None", false, false, "Bryophyta", "Beginner",
			"Iorwerth Dungeon (cannonable), Catacombs, Varrock Sewers, or Wilderness; drops Mossy Keys for Bryophyta.",
			gear(SLAYER_HELM_BOOST), locs(IORWERTH_DUNGEON, CATACOMBS, VARROCK_SEWERS, WILDY_OUTDOORS),
			w(VANNAKA, 7, KRYSTILIA, 4)));

		list.add(task("ogres", "Ogres", aliases("Ogress warriors"), 1, ItemID.SLAYER_GEM, RANGED_CANNON,
			"Cannon / Ranged / Melee", "None", false, false, "", "Beginner",
			"Combat Training Camp (cannonable) or Corsair Cove Ogress Warriors.",
			gear(SLAYER_HELM_BOOST), locs(FELDIP_OGRES),
			w(VANNAKA, 7)));

		list.add(task("otherworldly-beings", "Otherworldly beings", aliases("Otherworldly being"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Ranged", "None", false, false, "", "Beginner",
			"Zanaris west of the bank.",
			gear(SLAYER_HELM_BOOST), locs(ZANARIS_OTHERWORLDLY),
			w(VANNAKA, 8)));

		list.add(task("sea-snakes", "Sea snakes", aliases("Sea snake"), 40, ItemID.ANTIVENOM_4, MELEE,
			"Melee", "Protect from Melee + Antipoison", false, false, "", "Beginner",
			"Miscellania Dungeon (Royal Trouble); bring Antipoison.",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(ROYAL_TROUBLE_SNAKES),
			w(VANNAKA, 6)));

		list.add(task("shadow-warriors", "Shadow warriors", aliases("Shadow warrior"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee", "None", false, false, "", "Beginner",
			"Legends' Guild basement.",
			gear(SLAYER_HELM_BOOST), locs(LEGENDS_SHADOW),
			w(VANNAKA, 8, CHAELDAR, 8)));

		list.add(task("terror-dogs", "Terror dogs", aliases("Terror dog"), 40, ItemID.SLAYER_RING_8, MELEE,
			"Melee", "Protect from Melee", false, false, "", "Fast Points",
			"Teleport directly via Slayer Ring to Tarn's Lair.",
			gear(SLAYER_HELM_BOOST), locs(HAUNTED_MINE_TERROR),
			w(VANNAKA, 6)));

		list.add(task("trolls", "Trolls", aliases("Ice trolls", "Mountain trolls"), 1, ItemID.MCANNONBALL, RANGED_CANNON,
			"Cannon + Melee (Jatizso Ice Trolls)", "Protect from Ranged (Ice Trolls) / Melee", false, false, "", "Fast Points",
			"Cannon Ice Trolls north of Jatizso for super fast Slayer XP and profitable rune/granite drops.",
			gear(SLAYER_HELM_BOOST), locs(JATIZSO_TROLLS, DEATH_PLATEAU),
			w(VANNAKA, 7, CHAELDAR, 11, KONAR, 6, NIEVE, 6, DURADEL, 6)));

		list.add(task("turoths", "Turoths", aliases("Turoth"), 55, ItemID.LEAFBLADED_BATTLEAXE, MELEE,
			"Leaf-Bladed Battleaxe / Broad Bolts / Magic Dart", "None (Leaf-bladed / Broad mandatory)", true, false, "", "Beginner",
			"Fremennik Slayer Dungeon; bring Herb Sack for frequent herb drops.",
			gear(LEAF_BLADED_OR_BROAD, SLAYER_HELM_BOOST), locs(FREMENNIK_CAVE),
			w(VANNAKA, 8, CHAELDAR, 10, KONAR, 3, NIEVE, 3, MORTIMER, 10)));

		list.add(task("vampyres", "Vampyres", aliases("Vyrewatch sentinels", "Vampyre juvinates"), 1, ItemID.BLISTERWOOD_FLAIL, MELEE,
			"Blisterwood Flail (Vyrewatch Sentinels)", "Protect from Melee (altar next to spot)", false, true, "", "AFK",
			"Requires 'Actual Vampyre Slayer' unlock; Vyrewatch Sentinels in Darkmeyer are ultra-AFK and drop Blood Shards.",
			gear(BLISTERWOOD_OR_IVANDIS, SLAYER_HELM_BOOST), locs(DARKMEYER),
			w(MAZCHNA, 6, VANNAKA, 7, CHAELDAR, 6, KONAR, 4, NIEVE, 6, DURADEL, 8)));

		list.add(task("warped-creatures", "Warped creatures", aliases("Warped terrorbirds", "Warped tortoises"), 56, ItemID.WARPED_SCEPTRE, MELEE,
			"Melee / Ranged (wear Chime on Terrorbirds/Tortoises)", "Protect from Ranged (Terrorbirds) / Melee", false, false, "", "Great GP",
			"Poison Waste Dungeon (Path of Glouphrie); drops Warped Sceptre.",
			gear(SLAYER_HELM_BOOST), locs(WARPED_DUNGEON),
			w(CHAELDAR, 6, KONAR, 4, NIEVE, 6, DURADEL, 8, MORTIMER, 10)));

		list.add(task("werewolves", "Werewolves", aliases("Werewolf"), 1, ItemID.SLAYER_GEM, MELEE,
			"Melee / Wolfbane", "None", false, false, "", "Beginner",
			"Canifis townsfolk (bring Wolfbane dagger if you don't want them transforming).",
			gear(SLAYER_HELM_BOOST), locs(CANIFIS_GHOULS),
			w(VANNAKA, 7)));
	}

	private static void registerHighAndEndgameTasks(List<SlayerTaskInfo> list)
	{
		list.add(task("abyssal-demons", "Abyssal demons", aliases("Abyssal demon", "Abyssal sire"), 85, ItemID.ABYSSAL_WHIP, BURST_BARRAGE,
			"Barrage / Venator Bow / Emberlight", "Protect from Melee (bring Ash Sanctifier)", true, true, "Abyssal Sire", "Burst/Fast XP",
			"Barrage in Catacombs of Kourend or Wilderness Slayer Cave, Venator Bow in Catacombs, or kill Abyssal Sire.",
			gear(SLAYER_HELM_BOOST), locs(CATACOMBS, SLAYER_TOWER, ABYSSAL_NEXUS, WILDY_SLAYER_CAVE),
			w(VANNAKA, 5, CHAELDAR, 12, KONAR, 9, NIEVE, 9, DURADEL, 12, KRYSTILIA, 5, MORTIMER, 8)));

		list.add(task("aquanites", "Aquanites", aliases("Aquanite"), 78, ItemID.SLAYER_HELM_I, RANGED_CANNON,
			"Ranged / Magic Defence", "Protect from Magic", true, false, "", "Great GP",
			"Requires Aquanite unlock; use Protect from Magic and Ranged.",
			gear(SLAYER_HELM_BOOST), locs(AQUANITE_CAVERN),
			w(NIEVE, 5, DURADEL, 5, MORTIMER, 10)));

		list.add(task("araxytes", "Araxytes", aliases("Araxyte", "Araxxor"), 92, ItemID.SLAYER_HELM_I_ARAXYTE, RANGED_CANNON,
			"Venator Bow / Cannon (Araxytes) or Crush (Araxxor)", "Protect from Melee + Antivenom+", true, true, "Araxxor", "Boss Task",
			"High-level Venom task in Darkmeyer Araxyte Lair; fight Araxxor for Noxious Halberd & Amulet of Rancour.",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(ARAXYTE_LAIR),
			w(NIEVE, 8, DURADEL, 10, MORTIMER, 8)));

		list.add(task("black-dragons", "Black dragons", aliases("Baby black dragons", "Brutal black dragons", "King black dragon"), 1, ItemID._4DOSE4ANTIDRAGON, DRAGONBANE,
			"Dragonbane (DHL / DHCB) / Ranged", "Protect from Magic (Brutals) + Antifire/DFS", false, true, "King Black Dragon", "Fast Points",
			"Kill Baby Black Dragons in Taverley for 2-minute tasks, Brutal Black Dragons in Catacombs for AFK GP, or KBD.",
			gear(DRAGONFIRE_PROTECTION, SLAYER_HELM_BOOST), locs(TAVERLEY_DUNGEON, CATACOMBS, MYTHS_GUILD, KBD_LAIR, WILDY_SLAYER_CAVE),
			w(KONAR, 6, NIEVE, 6, DURADEL, 9, KRYSTILIA, 4)));

		list.add(task("cave-kraken", "Cave kraken", aliases("Cave krakens"), 87, ItemID.SLAYER_HELM_I, MAGIC,
			"Magic (Trident / Sanguinesti / Tumeken's Shadow)", "None (high Magic defence armour)", false, true, "Kraken Boss", "AFK",
			"Very chill AFK boss task in Kraken Cove; private instance costs 25k gp (bring Fishing Explosives to wake boss).",
			gear(SLAYER_HELM_BOOST), locs(KRAKEN_COVE),
			w(CHAELDAR, 12, KONAR, 9, NIEVE, 6, DURADEL, 9)));

		list.add(task("dark-beasts", "Dark beasts", aliases("Dark beast"), 90, ItemID.SLAYER_HELM_I, MELEE,
			"Melee / Cannon (Iorwerth Dungeon)", "Protect from Melee (permanently aggressive)", true, true, "", "Fast Points",
			"Super fast 10-20 kill point task (or AFK extended) in Iorwerth Dungeon / Mourner Tunnels; drops Dark Bow.",
			gear(SLAYER_HELM_BOOST), locs(IORWERTH_DUNGEON),
			w(KONAR, 5, NIEVE, 5, DURADEL, 11, MORTIMER, 10)));

		list.add(task("drakes", "Drakes", aliases("Drake"), 84, ItemID.BOOTS_OF_STONE, RANGED_CANNON,
			"Dragonbane (DHCB / DHL) / Ranged / Melee", "Protect from Ranged + Antifire + Boots of Stone", true, false, "", "Great GP",
			"Karuulm Slayer Dungeon only; step 1 tile away from orange floor attack; drops Drake's Tooth & Claw.",
			gear(BOOTS_OF_STONE, DRAGONFIRE_PROTECTION, SLAYER_HELM_BOOST), locs(KARUULM),
			w(KONAR, 10, NIEVE, 7, DURADEL, 8, MORTIMER, 10)));

		list.add(task("fossil-island-wyverns", "Fossil Island Wyverns", aliases("Spitting wyverns", "Taloned wyverns", "Long-tailed wyverns", "Ancient wyverns"), 66, ItemID.WYVERN_SHIELD, MELEE,
			"Dragonbane (DHL) / Melee / Ranged", "Protect from Melee + Wyvern/Elemental/DFS Shield", false, true, "", "Fast Points",
			"Short task in Fossil Island Wyvern Cave; always equip Elemental, Mind, DFS, or Ancient Wyvern Shield.",
			gear(WYVERN_SHIELD, SLAYER_HELM_BOOST), locs(FOSSIL_WYVERN_CAVE),
			w(CHAELDAR, 7, KONAR, 5, NIEVE, 5, DURADEL, 7)));

		list.add(task("frost-dragons", "Frost dragons", aliases("Frost dragon"), 1, ItemID._4DOSE4ANTIDRAGON, DRAGONBANE,
			"Dragonbane (DHL / DHCB) / Fire Magic", "Protect from Magic + Antifire/DFS", false, true, "", "Great GP",
			"High-value Frost Dragon Bones; bring Antifire and Dragonfire protection.",
			gear(DRAGONFIRE_PROTECTION, SLAYER_HELM_BOOST), locs(FROST_DRAGON_CAVERN),
			w(NIEVE, 5, DURADEL, 5)));

		list.add(task("gargoyles", "Gargoyles", aliases("Gargoyle", "Grotesque guardians"), 75, ItemID.SLAYER_ROCK_HAMMER, MELEE,
			"Crush Melee (Bludgeon / Zombie Axe / Scythe)", "None (Guthan's / Blood Fury) + Rock Hammer mandatory", true, true, "Grotesque Guardians", "Great GP",
			"Great AFK alchables & GP in Slayer Tower basement (unlock Gargoyle Smasher); or fight Grotesque Guardians.",
			gear(ROCK_HAMMER, SLAYER_HELM_BOOST), locs(SLAYER_TOWER),
			w(VANNAKA, 5, CHAELDAR, 11, KONAR, 6, NIEVE, 6, DURADEL, 8, MORTIMER, 10)));

		list.add(task("hydras", "Hydras", aliases("Alchemical hydra", "Hydra"), 95, ItemID.SLAYER_HELM_I_HYDRA, RANGED_CANNON,
			"Dragonbane (DHCB / DHL) / Bowfa / Tbow", "Prayer switching (Ranged/Magic) + Antivenom+ + Boots of Stone", true, false, "Alchemical Hydra", "Boss Task",
			"Konar/Mortimer task; Alchemical Hydra is one of the highest GP/hr bosses in OSRS (Hydra Claw & Leather).",
			gear(BOOTS_OF_STONE, ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(KARUULM),
			w(KONAR, 10, MORTIMER, 10)));

		list.add(task("lizardmen", "Lizardmen", aliases("Lizardman shamans", "Lizardman brutes"), 1, ItemID.ANTIVENOM_4, RANGED_CANNON,
			"Ranged / Cannon (Canyon) or Bowfa (Shamans)", "Protect from Ranged (Shamans) + Antipoison/Antivenom", false, false, "Lizardman Shamans", "Great GP",
			"Requires 'Reptile Got Ripped' unlock; kill Shamans (wear Shayzien 5 or Slayer Helm w/ Kourend Hard) for Dragon Warhammer.",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(LIZARDMAN_CANYON),
			w(CHAELDAR, 8, KONAR, 8, NIEVE, 8, DURADEL, 10)));

		list.add(task("metal-dragons", "Metal dragons", aliases("Bronze dragons", "Iron dragons", "Steel dragons", "Mithril dragons", "Adamant dragons", "Rune dragons"), 1, ItemID._4DOSE4ANTIDRAGON, DRAGONBANE,
			"Dragonbane (DHL / DHCB / DHW) / Earth Magic", "Extended Super Antifire + DFS/Anti-dragon Shield", false, true, "", "Fast Points",
			"Kill Rune/Adamant Dragons in Lithkren for GP, or fast Iron/Steel/Bronze Dragons in Catacombs/Brimhaven.",
			gear(DRAGONFIRE_PROTECTION, SLAYER_HELM_BOOST), locs(CATACOMBS, BRIMHAVEN_DUNGEON, LITHKREN_VAULT, ANCIENT_CAVERN),
			w(KONAR, 15, NIEVE, 12, DURADEL, 14)));

		list.add(task("mutated-zygomites", "Mutated zygomites", aliases("Zygomites", "Ancient zygomites"), 57, ItemID.SLAYER_SPRAY_PUMP_10, MELEE,
			"Melee", "Protect from Melee/Magic + Fungicide Spray mandatory", false, false, "", "Fast Points",
			"Super fast 8-15 kill task in Zanaris or Fossil Island; bring Fungicide Spray (10).",
			gear(FUNGICIDE_SPRAY, SLAYER_HELM_BOOST), locs(ZANARIS_ZYGOMITES),
			w(CHAELDAR, 7, KONAR, 2, NIEVE, 2, DURADEL, 2)));

		list.add(task("nechryael", "Nechryael", aliases("Greater nechryael", "Nechryaels"), 80, ItemID.SLAYER_HELM_I, BURST_BARRAGE,
			"Ice Burst / Barrage (Ancients)", "Protect from Melee (bring Ash Sanctifier)", true, true, "", "Burst/Fast XP",
			"S-tier Burst/Barrage XP & alch profit in Catacombs of Kourend or Wilderness Slayer Cave; always extend.",
			gear(SLAYER_HELM_BOOST), locs(CATACOMBS, WILDY_SLAYER_CAVE, SLAYER_TOWER, IORWERTH_DUNGEON),
			w(VANNAKA, 5, CHAELDAR, 12, KONAR, 7, NIEVE, 7, DURADEL, 9, KRYSTILIA, 5, MORTIMER, 8)));

		list.add(task("red-dragons", "Red dragons", aliases("Baby red dragons", "Brutal red dragons"), 1, ItemID._4DOSE4ANTIDRAGON, DRAGONBANE,
			"Dragonbane / Ranged", "Antifire + Anti-dragon Shield / DFS", false, false, "", "Skip/Block",
			"Requires 'Seeing Red' unlock; Myths' Guild or Forthos Dungeon (tanner & altar nearby).",
			gear(DRAGONFIRE_PROTECTION, SLAYER_HELM_BOOST), locs(MYTHS_GUILD, BRIMHAVEN_DUNGEON, CATACOMBS),
			w(KONAR, 5, NIEVE, 5, DURADEL, 8)));

		list.add(task("scabarites", "Scabarites", aliases("Scabaras"), 1, ItemID.ANTIVENOM_4, RANGED_CANNON,
			"Cannon / Melee", "Protect from Melee + Antipoison", false, true, "", "Fast Points",
			"Sophanem Dungeon; fast cannon task (bring Antipoison).",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(SOPHANEM_SCABARITES),
			w(NIEVE, 4)));

		list.add(taskWithWiki("skeletal-wyverns", "Skeletal Wyverns", "Skeletal Wyvern", aliases("Skeletal wyvern"), 72, ItemID.ELEMENTAL_MIND_SHIELD, DRAGONBANE,
			"Dragonbane (DHL / DHCB) / Melee / Ranged", "Protect from Melee + Elemental/Mind/DFS/Wyvern Shield", false, true, "", "Great GP",
			"Asgarnian Ice Dungeon; always equip Elemental, Mind, DFS, or Wyvern Shield.",
			gear(WYVERN_SHIELD, SLAYER_HELM_BOOST), locs(ASGARNIAN_ICE_DUNGEON),
			w(CHAELDAR, 7, KONAR, 5, NIEVE, 5, DURADEL, 7)));

		list.add(task("smoke-devils", "Smoke devils", aliases("Thermonuclear smoke devil"), 93, ItemID.SLAYER_FACEMASK, BURST_BARRAGE,
			"Ice Barrage + Cannon (Smoke Devil Dungeon)", "Protect from Ranged (Slayer Helm / Facemask mandatory)", true, false, "Thermonuclear Smoke Devil", "Burst/Fast XP",
			"Highest Slayer XP/hr task in OSRS with Cannon + Ice Barrage; or kill Thermy for Occult/Smoke Staff/pet.",
			gear(SLAYER_HELM_OR_FACEMASK), locs(SMOKE_DEVIL_DUNGEON),
			w(KONAR, 7, NIEVE, 7, DURADEL, 9, MORTIMER, 8)));

		list.add(task("spiritual-creatures", "Spiritual creatures", aliases("Spiritual mages", "Spiritual rangers", "Spiritual warriors"), 63, ItemID.SLAYER_HELM_I, MELEE,
			"Melee / Ranged (Nex Bank Spiritual Mages)", "Protect from Magic (Mages) + God protection items", false, true, "", "Skip/Block",
			"Kill Spiritual Mages (83 Slayer) near Nex bank or Zamorak/Saradomin encampment for Dragon Boots; commonly skipped.",
			gear(SLAYER_HELM_BOOST), locs(GOD_WARS, WILDY_GWD),
			w(VANNAKA, 8, CHAELDAR, 12, NIEVE, 6, DURADEL, 7, KRYSTILIA, 6)));

		list.add(task("suqahs", "Suqahs", aliases("Suqah"), 1, ItemID.MCANNONBALL, RANGED_CANNON,
			"Cannon + Melee (Lunar Isle)", "Protect from Melee", false, true, "", "Burst/Fast XP",
			"Fast cannon Slayer XP on north-east Lunar Isle (bring food/prayer pots).",
			gear(SLAYER_HELM_BOOST), locs(LUNAR_ISLE),
			w(NIEVE, 8, DURADEL, 8)));

		list.add(task("tzhaar", "TzHaar", aliases("TzTok-Jad", "TzKal-Zuk", "TzHaar-Ket"), 1, ItemID.SLAYER_HELM_I_JAD, HYBRID_BOSS,
			"Ranged (Fight Caves / Inferno) or Ice Barrage (Mor Ul Rek)", "Boss prayer switching", false, false, "TzTok-Jad / TzKal-Zuk", "Burst/Fast XP",
			"Requires 'Hot Stuff' unlock; picking TzTok-Jad grants +25k bonus Slayer XP and high pet chance.",
			gear(SLAYER_HELM_BOOST), locs(MOR_UL_REK),
			w(CHAELDAR, 8, NIEVE, 10, DURADEL, 10)));

		list.add(task("waterfiends", "Waterfiends", aliases("Waterfiend"), 1, ItemID.SLAYER_HELM_I, RANGED_CANNON,
			"Crush Melee / Ranged", "Protect from Magic/Ranged", false, false, "", "Skip/Block",
			"Ancient Cavern, Kraken Cove, or Iorwerth Dungeon; high defence & low XP/hr (commonly skipped).",
			gear(SLAYER_HELM_BOOST), locs(IORWERTH_DUNGEON, ANCIENT_CAVERN, KRAKEN_COVE),
			w(KONAR, 2, DURADEL, 2)));

		list.add(task("wyrms", "Wyrms", aliases("Wyrm", "Wyrmling"), 62, ItemID.BOOTS_OF_STONE, MELEE,
			"Dragonbane (DHL / DHCB) / Melee / Ranged", "Protect from Magic + Boots of Stone", true, true, "", "AFK",
			"Karuulm Slayer Dungeon; drops Dragon Harpoon & Dragon Sword; bring Boots of Stone/Brimstone.",
			gear(BOOTS_OF_STONE, SLAYER_HELM_BOOST), locs(KARUULM),
			w(CHAELDAR, 6, KONAR, 10, NIEVE, 7, DURADEL, 8, MORTIMER, 10)));

		list.add(task("venators", "Venators", aliases("Venator"), 74, ItemID.SLAYERGUIDE_VENATOR, MELEE,
			"Ivandis/Blisterwood Flail or Sunspear", "Protect from Melee", true, true, "", "Great GP",
			"Vampyrium Slayer creatures unlocked at 74 Slayer; bring an Ivandis/Blisterwood Flail or Sunspear.",
			gear(BLISTERWOOD_OR_IVANDIS, SLAYER_HELM_BOOST), locs(VAMPYRIUM),
			w(MORTIMER, 10)));

		list.add(task("bosses", "Bosses", aliases("Boss", "Like a Boss"), 1, ItemID.SLAYER_HELM_I, HYBRID_BOSS,
			"Boss-Specific Loadout", "Check specific assigned boss", false, false, "Any Boss (3-35 kc)", "Boss Task",
			"Requires 'Like a Boss' unlock; grants +5,000 bonus Slayer XP upon task completion.",
			gear(SLAYER_HELM_BOOST), locs(GOD_WARS, VORKATH_LAIR, ZULRAH_SHRINE, MUSPAH_LAIR, WILDY_BOSS_CAVES),
			w(KONAR, 8, NIEVE, 8, DURADEL, 12, KRYSTILIA, 8)));
	}

	private static void registerWildernessTasks(List<SlayerTaskInfo> list)
	{
		list.add(task("bandits", "Bandits", aliases("Bandit"), 1, ItemID.LOOTING_BAG_OPEN, MELEE,
			"Cannon / Melee (Wilderness Bandit Camp)", "Protect from Melee", false, false, "", "Fast Points",
			"Krystilia task at Wilderness Bandit Camp (lvl 22 Wildy); bring Looting Bag.",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(WILDY_OUTDOORS),
			w(KRYSTILIA, 4)));

		list.add(task("black-knights", "Black Knights", aliases("Black knight"), 1, ItemID.LOOTING_BAG_OPEN, MELEE,
			"Melee / Cannon", "Protect from Melee", false, false, "", "Fast Points",
			"South of Lava Maze / Silk Chasm in Wilderness.",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(WILDY_OUTDOORS),
			w(KRYSTILIA, 3)));

		list.add(task("chaos-druids", "Chaos druids", aliases("Elder chaos druids"), 1, ItemID.LOOTING_BAG_OPEN, MELEE,
			"Melee / Cannon (Edgeville Wildy / Chaos Temple)", "Protect from Magic (Elder Chaos Druids)", false, false, "", "Great GP",
			"Elder Chaos Druids drop Elder Chaos Robes right next to an altar; bring Herb Sack & Looting Bag.",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(EDGEVILLE_DUNGEON, WILDY_OUTDOORS),
			w(KRYSTILIA, 5)));

		list.add(task("dark-warriors", "Dark warriors", aliases("Dark warrior"), 1, ItemID.LOOTING_BAG_OPEN, MELEE,
			"Melee / Cannon", "None", false, false, "", "Fast Points",
			"Dark Warriors' Fortress (lvl 15 Wilderness).",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(WILDY_OUTDOORS),
			w(KRYSTILIA, 4)));

		list.add(task("earth-warriors", "Earth warriors", aliases("Earth warrior"), 1, ItemID.LOOTING_BAG_OPEN, MELEE,
			"Melee / Cannon", "None", false, false, "", "Fast Points",
			"Edgeville Dungeon Wilderness section; low risk, fast points.",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(EDGEVILLE_DUNGEON),
			w(KRYSTILIA, 6)));

		list.add(task("ents", "Ents", aliases("Ent"), 1, ItemID.LOOTING_BAG_OPEN, RANGED_CANNON,
			"Ranged / Fire Spells (bring Axe to chop corpse)", "Protect from Melee", false, false, "", "Great GP",
			"Bring a Woodcutting Axe to chop dead Ent trunks for noted logs (lvl 15-35 Wildy).",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(WILDY_OUTDOORS),
			w(KRYSTILIA, 5)));

		list.add(task("green-dragons", "Green dragons", aliases("Green dragon"), 1, ItemID._4DOSE4ANTIDRAGON, DRAGONBANE,
			"Melee / Wildy Weapon + Antifire/Shield", "Antifire + Anti-dragon Shield / DFS", false, false, "", "Great GP",
			"Wilderness Slayer Cave or north of Graveyard of Shadows; bring Looting Bag (noted bones w/ Wildy Elite).",
			gear(DRAGONFIRE_PROTECTION, LOOTING_BAG, SLAYER_HELM_BOOST), locs(WILDY_SLAYER_CAVE, WILDY_OUTDOORS),
			w(KRYSTILIA, 4)));

		list.add(task("lava-dragons", "Lava dragons", aliases("Lava dragon"), 1, ItemID._4DOSE4ANTIDRAGON, MAGIC,
			"Magic / Ranged Safespot (Accursed Sceptre / Trident)", "Antifire + Anti-dragon Shield (high PK activity)", false, false, "", "Great GP",
			"Lava Dragon Isle (lvl 36-43 Wildy); high loot & Larran's key rate, bring Royal Seed Pod / escape.",
			gear(DRAGONFIRE_PROTECTION, LOOTING_BAG, SLAYER_HELM_BOOST), locs(LAVA_DRAGON_ISLE),
			w(KRYSTILIA, 3)));

		list.add(task("magic-axes", "Magic axes", aliases("Magic axe"), 1, ItemID.LOOTING_BAG_OPEN, MELEE,
			"Melee (bring Lockpick for Axe Hut)", "Protect from Melee", false, false, "", "Skip/Block",
			"Magic Axe Hut in Deep Wilderness (lvl 55); bring a Lockpick to enter.",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(WILDY_OUTDOORS),
			w(KRYSTILIA, 7)));

		list.add(task("mammoths", "Mammoths", aliases("Mammoth"), 1, ItemID.LOOTING_BAG_OPEN, MELEE,
			"Cannon / Melee", "Protect from Melee", false, false, "", "Fast Points",
			"West of Chaos Temple (lvl 9-12 Wildy); low risk & cannonable.",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(WILDY_OUTDOORS),
			w(KRYSTILIA, 6)));

		list.add(task("pirates", "Pirates", aliases("Zombie pirates"), 1, ItemID.LOOTING_BAG_OPEN, MELEE,
			"Cannon / Melee (Chaos Temple Zombie Pirates)", "Protect from Melee/Magic", false, false, "", "Great GP",
			"Zombie Pirates at Chaos Temple give strong GP/hr (Wildy Medium Diary), or Pirates' Hideout with Lockpick.",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(WILDY_OUTDOORS),
			w(KRYSTILIA, 3)));

		list.add(task("revenants", "Revenants", aliases("Revenant", "Revenant dragon", "Revenant knight"), 1, ItemID.LOOTING_BAG_OPEN, RANGED_CANNON,
			"Wilderness Weapon (Webweaver / Craw's / Viggora's) + Bracelet of Ethereum", "Protect from Magic + Charged Bracelet of Ethereum", false, true, "", "Great GP",
			"Top-tier Wilderness GP/hr and boosted Wilderness weapon drop rate on task; always wear charged Bracelet of Ethereum.",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(REVENANT_CAVES),
			w(KRYSTILIA, 5)));

		list.add(task("rogues", "Rogues", aliases("Rogue"), 1, ItemID.LOOTING_BAG_OPEN, MELEE,
			"Cannon / Melee", "None", false, false, "", "Fast Points",
			"Rogues' Castle (lvl 54 Wilderness) — watch for PKers.",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(WILDY_OUTDOORS),
			w(KRYSTILIA, 5)));
	}

	private static void registerBossTasks(List<SlayerTaskInfo> list)
	{
		list.add(bossTask("boss-alchemical-hydra", "Alchemical Hydra", aliases("The Alchemical Hydra"), 95, ItemID.SLAYER_HELM_I_HYDRA, RANGED_CANNON,
			"Ranged / Dragonbane", "Alternate Protect from Ranged & Magic every 3 attacks",
			"Count 3 attacks per style, lure over chemical vents, bring Antivenom+ & Boots of Stone.",
			gear(BOOTS_OF_STONE, ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(KARUULM)));

		list.add(bossTask("boss-araxxor", "Araxxor", aliases(), 92, ItemID.SLAYER_HELM_I_ARAXYTE, MELEE,
			"Crush Melee + Heavy Ballista/Bow for spiders", "Protect from Melee + Antivenom+",
			"Bring Crush weapon, Antivenom+, and manage Mirrorback/Ruptura/Acidic adds.",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(ARAXYTE_LAIR)));

		list.add(bossTask("boss-cerberus", "Cerberus", aliases(), 91, ItemID.SLAYER_HELM_I, MELEE,
			"Crush / Demonbane (Emberlight / Arclight)", "Protect from Magic + Ghost prayer sequence",
			"Bring Spectral Spirit Shield (reduces prayer drain) and plenty of Prayer/Restore potions.",
			gear(SLAYER_HELM_BOOST), locs(CERBERUS_LAIR)));

		list.add(bossTask("boss-abyssal-sire", "Abyssal Sire", aliases("The Abyssal Sire"), 85, ItemID.ABYSSAL_WHIP, DEMONBANE,
			"Shadow Spells + Demonbane (Emberlight / Scorching Bow)", "Protect from Melee + Antidote/Antivenom",
			"Cast Shadow spells (or Scorching Bow spec) to stun, kill 4 respiratory systems, dodge poison pools.",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(ABYSSAL_NEXUS)));

		list.add(bossTask("boss-grotesque-guardians", "Grotesque Guardians", aliases("Dusk", "Dawn"), 75, ItemID.SLAYER_ROCK_HAMMER, HYBRID_BOSS,
			"Melee + Ranged switch (Rock Hammer required)", "Protect from Ranged/Melee",
			"Bring Rock Hammer (auto-smash if unlocked), Ranged switch for Dawn, and Venator/Blowpipe for orbs.",
			gear(ROCK_HAMMER, SLAYER_HELM_BOOST), locs(SLAYER_TOWER)));

		list.add(bossTask("boss-thermy", "Thermonuclear smoke devil", aliases("Thermy"), 93, ItemID.SLAYER_FACEMASK, MELEE,
			"Slash Melee / Magic (Freeze & Farcast)", "Slayer Helm / Facemask mandatory",
			"Slayer Helm or Facemask required; POH pool step-under or Magic freeze method.",
			gear(SLAYER_HELM_OR_FACEMASK), locs(SMOKE_DEVIL_DUNGEON)));

		list.add(bossTask("boss-kraken", "Kraken", aliases("Cave Kraken Boss", "The Cave Kraken Boss"), 87, ItemID.SLAYER_HELM_I, MAGIC,
			"Magic (Trident / Sang / Shadow)", "High Magic defence (Karil's / Masori)",
			"Bring Fishing Explosives to wake all tentacles at once in a private instance.",
			gear(SLAYER_HELM_BOOST), locs(KRAKEN_COVE)));

		list.add(bossTask("boss-vorkath", "Vorkath", aliases(), 1, ItemID._4DOSE4ANTIDRAGON, DRAGONBANE,
			"Dragonbane (DHL / DHCB) + Salve(ei) (do NOT stack Slayer Helm)", "Protect from Magic/Ranged + Super Antifire + Antivenom+",
			"Note: Salve Amulet (ei) gives +20% and does NOT stack with Slayer Helm — use Salve(ei) + melee/ranged helm.",
			gear(DRAGONFIRE_PROTECTION, ANTIPOISON_OR_VENOM), locs(VORKATH_LAIR)));

		list.add(bossTask("boss-zulrah", "Zulrah", aliases(), 1, ItemID.ANTIVENOM_4, HYBRID_BOSS,
			"Magic + Ranged switch (or Bowfa/Shadow only)", "Protect from Magic/Ranged + Antivenom+/Serp Helm",
			"Bring Antivenom+ or Serpentine Helm and Ring of Recoil / Ring of Suffering (ri).",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(ZULRAH_SHRINE)));

		list.add(bossTask("boss-muspah", "Phantom Muspah", aliases("Muspah"), 1, ItemID.SLAYER_HELM_I, HYBRID_BOSS,
			"Ranged + Magic switch (Sapphire Bolts + Smite for prayer shield)", "Protect from Melee/Ranged/Magic",
			"Freeze melee phase or step-back; use Greater Corruption + Smite + Sapphire Bolts (e) on shield phase.",
			gear(SLAYER_HELM_BOOST), locs(MUSPAH_LAIR)));

		list.add(bossTask("boss-dks", "Dagannoth Kings", aliases("Dagannoth Rex", "Dagannoth Prime", "Dagannoth Supreme"), 1, ItemID.SLAYER_HELM_I, HYBRID_BOSS,
			"Tribrid (Melee Supreme, Ranged Prime, Magic Rex)", "Overhead matching active king + Antivenom",
			"Bring Antivenom/Sanfew for Spinolyps and Fremennik Elite for noted Dagannoth bones.",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(WATERBIRTH)));

		list.add(bossTask("boss-kq", "Kalphite Queen", aliases("The Kalphite Queen"), 1, ItemID.KERIS_PARTISAN, HYBRID_BOSS,
			"Crush/Keris Partisan (Phase 1) + Ranged (Phase 2)", "Protect from Magic/Ranged + Antipoison",
			"Bring Ropes (unless Desert Elite) and Keris Partisan of Breaching for Phase 1.",
			gear(ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(KALPHITE_LAIR)));

		list.add(bossTask("boss-kbd", "King Black Dragon", aliases("KBD"), 1, ItemID._4DOSE4ANTIDRAGON, DRAGONBANE,
			"Dragonbane (DHL / DHCB) + Antifire + Antipoison", "Protect from Melee + Antifire + Anti-dragon Shield",
			"Lair is non-PvP, but lever walk is lvl 42 Wilderness — keep 3+1 protected items.",
			gear(DRAGONFIRE_PROTECTION, ANTIPOISON_OR_VENOM, SLAYER_HELM_BOOST), locs(KBD_LAIR)));

		list.add(bossTask("boss-jad", "TzTok-Jad", aliases("Jad"), 1, ItemID.SLAYER_HELM_I_JAD, RANGED_CANNON,
			"Ranged (Blowpipe / Bowfa / Tbow)", "Protect from Magic / Ranged (watch Jad's feet)",
			"Slayer Helm works on every wave AND Jad (+25,000 bonus Slayer XP on completion).",
			gear(SLAYER_HELM_BOOST), locs(MOR_UL_REK)));

		list.add(bossTask("boss-zuk", "TzKal-Zuk", aliases("Zuk"), 1, ItemID.SLAYER_HELM_I_ZUK, RANGED_CANNON,
			"Ranged + Ancient Magicks (Blood Barrage)", "Wave prayer flicking & shield tracking",
			"Slayer Helm works on all Inferno waves and Zuk (+100,000 bonus Slayer XP).",
			gear(SLAYER_HELM_BOOST), locs(MOR_UL_REK)));

		list.add(bossTaskWithWiki("boss-gwd", "God Wars Bosses", "God Wars Dungeon", aliases("General Graardor", "Kree'arra", "K'ril Tsutsaroth", "Commander Zilyana"), 1, ItemID.SLAYER_HELM_I, HYBRID_BOSS,
			"Boss-Specific (Bowfa / Shadow / Demonbane / Chins)", "God protection items + Boss overheads",
			"Bring Ecumenical Key or kill count + matching god protection items.",
			gear(SLAYER_HELM_BOOST), locs(GOD_WARS)));

		list.add(bossTask("boss-wildy", "Wilderness Bosses", aliases("Callisto", "Venenatis", "Vet'ion", "Scorpia", "Chaos Elemental", "The Chaos Elemental", "Chaos Fanatic", "The Chaos Fanatic", "Crazy Archaeologist", "Artio", "Spindel", "Calvar'ion"), 1, ItemID.LOOTING_BAG_OPEN, HYBRID_BOSS,
			"Wilderness Weapons (Viggora's / Webweaver / Accursed)", "Boss overheads (bring Seed Pod escape)",
			"Singles+ variants (Artio, Spindel, Calvar'ion) are much safer for solo Slayer.",
			gear(LOOTING_BAG, SLAYER_HELM_BOOST), locs(WILDY_BOSS_CAVES, WILDY_OUTDOORS)));

		list.add(bossTaskWithWiki("boss-dt2", "Desert Treasure II Bosses", "Desert Treasure II - The Fallen Empire", aliases("Vardorvis", "Duke Sucellus", "The Leviathan", "The Whisperer"), 1, ItemID.SLAYER_HELM_I, HYBRID_BOSS,
			"Slash (Vardorvis) / Demonbane (Duke) / Ranged (Leviathan) / Magic (Whisperer)", "Boss-specific prayer switches",
			"Requires Desert Treasure II; Ring of Shadows teleports directly to each boss.",
			gear(SLAYER_HELM_BOOST), locs(DT2_BOSSES)));

		list.add(bossTask("boss-barrows", "Barrows Brothers", aliases("Barrows"), 1, ItemID.SPADE, MAGIC,
			"Magic (Trident / Wind spells) + Ranged for Ahrim", "Protect from Melee / Ranged / Magic",
			"Bring Spade; Morytania Hard Diary gives +50% runes from chest.",
			gear(SLAYER_HELM_BOOST), locs(BARROWS)));

		list.add(bossTask("boss-mole", "Giant Mole", aliases(), 1, ItemID.SPADE, MELEE,
			"Dharok's / Fang / Bowfa / Tbow", "Protect from Melee",
			"Bring Spade, Light Source, and Falador Shield 3+ for the burrow locator arrow.",
			gear(LIGHT_SOURCE, SLAYER_HELM_BOOST), locs(GIANT_MOLE)));

		list.add(bossTask("boss-sarachnis", "Sarachnis", aliases(), 1, ItemID.SLAYER_HELM_I, MELEE,
			"Crush Melee (Bludgeon / Scythe / Zombie Axe)", "Protect from Melee (Ranged when webbed)",
			"Forthos Dungeon; also counts for Spider tasks.",
			gear(SLAYER_HELM_BOOST), locs(SARACHNIS)));

		list.add(bossTask("boss-deranged", "Deranged Archaeologist", aliases(), 1, ItemID.SLAYER_HELM_I, MAGIC,
			"Magic (Trident / Iban Blast)", "Protect from Ranged (dodge special books)",
			"Fossil Island Swamp; drops Black d'hide body and Steel Ring.",
			gear(SLAYER_HELM_BOOST), locs(FOSSIL_TAR_SWAMP)));

		list.add(bossTask("boss-shellbane", "Shellbane Gryphon", aliases(), 51, ItemID.SLAYER_HELM_I, MELEE,
			"Melee / Ranged", "Protect from Melee",
			"Boss variant of Gryphons.",
			gear(SLAYER_HELM_BOOST), locs(GRYPHON_PEAK)));

		list.add(bossTask("boss-maggot-king", "The Maggot King", aliases("Maggot King"), 1, ItemID.MAGGOTKINGPET, HYBRID_BOSS,
			"Blisterwood/Ivandis Flail or Sunspear + Ranged", "Protect from Melee / Prayer switches",
			"Assigned as a Boss task; fight The Maggot King in Vampyrium.",
			gear(BLISTERWOOD_OR_IVANDIS, SLAYER_HELM_BOOST), locs(VAMPYRIUM)));
	}

	private static SlayerTaskInfo task(
		String id,
		String displayName,
		List<String> aliases,
		int slayerLevel,
		int iconItemId,
		CombatStyleRecommendation style,
		String weakness,
		String prayerHint,
		boolean hasSuperior,
		boolean extendable,
		String bossAlt,
		String strategyTag,
		String tips,
		List<RequiredGearRule> gear,
		List<SlayerLocation> locations,
		Map<SlayerMaster, Integer> weights)
	{
		return taskWithWiki(id, displayName, null, aliases, slayerLevel, iconItemId, style, weakness, prayerHint,
			hasSuperior, extendable, bossAlt, strategyTag, tips, gear, locations, weights);
	}

	private static SlayerTaskInfo taskWithWiki(
		String id,
		String displayName,
		@Nullable String wikiPageTitle,
		List<String> aliases,
		int slayerLevel,
		int iconItemId,
		CombatStyleRecommendation style,
		String weakness,
		String prayerHint,
		boolean hasSuperior,
		boolean extendable,
		String bossAlt,
		String strategyTag,
		String tips,
		List<RequiredGearRule> gear,
		List<SlayerLocation> locations,
		Map<SlayerMaster, Integer> weights)
	{
		return SlayerTaskInfo.builder()
			.id(id)
			.displayName(displayName)
			.wikiPageTitle(wikiPageTitle)
			.aliases(aliases)
			.slayerLevel(slayerLevel)
			.iconItemId(iconItemId)
			.combatStyle(style)
			.weakness(weakness)
			.prayerHint(prayerHint)
			.hasSuperior(hasSuperior)
			.extendable(extendable)
			.bossAlternative(bossAlt)
			.strategyTag(strategyTag)
			.tips(tips)
			.requiredGear(gear)
			.locations(locations)
			.masterWeights(weights)
			.build();
	}

	private static SlayerTaskInfo bossTask(
		String id,
		String displayName,
		List<String> aliases,
		int slayerLevel,
		int iconItemId,
		CombatStyleRecommendation style,
		String weakness,
		String prayerHint,
		String tips,
		List<RequiredGearRule> gear,
		List<SlayerLocation> locations)
	{
		return bossTaskWithWiki(id, displayName, null, aliases, slayerLevel, iconItemId, style, weakness, prayerHint, tips, gear, locations);
	}

	private static SlayerTaskInfo bossTaskWithWiki(
		String id,
		String displayName,
		@Nullable String wikiPageTitle,
		List<String> aliases,
		int slayerLevel,
		int iconItemId,
		CombatStyleRecommendation style,
		String weakness,
		String prayerHint,
		String tips,
		List<RequiredGearRule> gear,
		List<SlayerLocation> locations)
	{
		return taskWithWiki(id, displayName, wikiPageTitle, aliases, slayerLevel, iconItemId, style, weakness, prayerHint,
			false, false, displayName, "Boss Task", tips, gear, locations, Collections.emptyMap());
	}

	private static List<String> aliases(String... values)
	{
		return values.length == 0 ? Collections.emptyList() : Collections.unmodifiableList(Arrays.asList(values));
	}

	private static List<RequiredGearRule> gear(RequiredGearRule... rules)
	{
		return Collections.unmodifiableList(Arrays.asList(rules));
	}

	private static List<SlayerLocation> locs(SlayerLocation... locations)
	{
		return Collections.unmodifiableList(Arrays.asList(locations));
	}

	private static Map<SlayerMaster, Integer> w(Object... pairs)
	{
		Map<SlayerMaster, Integer> map = new EnumMap<>(SlayerMaster.class);
		for (int i = 0; i + 1 < pairs.length; i += 2)
		{
			map.put((SlayerMaster) pairs[i], (Integer) pairs[i + 1]);
		}
		return Collections.unmodifiableMap(map);
	}
}
