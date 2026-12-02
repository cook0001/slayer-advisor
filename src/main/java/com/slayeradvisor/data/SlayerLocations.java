package com.slayeradvisor.data;

import net.runelite.api.coords.WorldPoint;

public final class SlayerLocations
{
	private SlayerLocations()
	{
	}

	public static SlayerLocation loc(
		String name,
		String konarTag,
		int x,
		int y,
		int plane,
		String teleport,
		boolean multi,
		boolean cannon,
		boolean catacombs,
		boolean wildy,
		boolean boss,
		String notes)
	{
		return SlayerLocation.builder()
			.name(name)
			.konarAreaTag(konarTag)
			.coordinates(new WorldPoint(x, y, plane))
			.teleportHint(teleport)
			.multiCombat(multi)
			.cannonable(cannon)
			.catacombs(catacombs)
			.wilderness(wildy)
			.bossVariant(boss)
			.notes(notes)
			.build();
	}

	// Major Slayer Dungeons
	public static final SlayerLocation CATACOMBS = loc(
		"Catacombs of Kourend", "Catacombs of Kourend", 1663, 3673, 0,
		"Xeric's Heart / Kourend Castle teleport", true, false, true, false, false,
		"Multi-combat, drops Dark Totem pieces & Ancient Shards; Bonecrusher/Ash Sanctifier restore Prayer.");

	public static final SlayerLocation STRONGHOLD_CAVE = loc(
		"Stronghold Slayer Cave", "Stronghold Slayer Dungeon", 2430, 3424, 0,
		"Slayer Ring (Stronghold) / Spirit Tree", false, true, false, false, false,
		"Task-only cave next to Nieve/Steve; cannonable for fast XP.");

	public static final SlayerLocation SLAYER_TOWER = loc(
		"Slayer Tower", "Slayer Tower", 3428, 3537, 0,
		"Slayer Ring (Slayer Tower) / Fairy Ring CKS", false, false, false, false, false,
		"Morytania Slayer Tower (+10% XP with Morytania Elite); task-only basement available.");

	public static final SlayerLocation KARUULM = loc(
		"Karuulm Slayer Dungeon", "Karuulm Slayer Dungeon", 1311, 3807, 0,
		"Rada's Blessing 3/4 / Fairy Ring CIR", false, false, false, false, false,
		"Requires Boots of Stone/Brimstone/Granite unless Kourend Elite Diary is complete.");

	public static final SlayerLocation FREMENNIK_CAVE = loc(
		"Fremennik Slayer Dungeon", "Fremennik Slayer Dungeon", 2795, 3615, 0,
		"Slayer Ring (Fremennik) / Fairy Ring AJR", false, false, false, false, false,
		"Home to Basilisks, Cockatrice, Pyrefiends, Turoths, Jellies, and Kurasks.");

	public static final SlayerLocation CHASM_OF_FIRE = loc(
		"Chasm of Fire", "Chasm of Fire", 1435, 3671, 0,
		"Fairy Ring DJR / Minecart (Shayzien)", false, true, false, false, false,
		"Cannonable demons (Lesser, Greater, Black demons).");

	public static final SlayerLocation WILDY_SLAYER_CAVE = loc(
		"Wilderness Slayer Cave", "Wilderness Slayer Cave", 3385, 3615, 0,
		"Ferox Enclave / Corporeal Beast / Burning Amulet", true, true, false, true, false,
		"Multi-combat & cannonable; drops Larran's Keys and blighted supplies (PvP area).");

	public static final SlayerLocation TAVERLEY_DUNGEON = loc(
		"Taverley Dungeon", "Taverley Dungeon", 2884, 3397, 0,
		"Falador Teleport / Taverley House Portal", false, true, false, false, false,
		"Blue/Black dragons, Hellhounds, Cerberus, Chaos Druids; 70/80 Agility shortcuts.");

	public static final SlayerLocation BRIMHAVEN_DUNGEON = loc(
		"Brimhaven Dungeon", "Brimhaven Dungeon", 2745, 3152, 0,
		"Brimhaven House Portal / Spirit Tree", false, true, false, false, false,
		"Metal/Red dragons, Greater/Black demons, Fire giants; pay 875 gp or Karamja Hard.");

	public static final SlayerLocation LUMBRIDGE_SWAMP_CAVE = loc(
		"Lumbridge Swamp Caves", "Lumbridge Swamp Caves", 3169, 3172, 0,
		"Lumbridge Teleport / Fairy Ring DIS", false, false, false, false, false,
		"Requires a Rope (first entry) and a lit Light Source.");

	public static final SlayerLocation EDGEVILLE_DUNGEON = loc(
		"Edgeville Dungeon", "Edgeville Dungeon", 3096, 3469, 0,
		"Amulet of Glory (Edgeville) / Fairy Ring DKR", false, true, false, false, false,
		"Hill Giants, Chaos Druids, Earth Warriors (Wildy), Black Demons, Vannaka.");

	public static final SlayerLocation KALPHITE_CAVE = loc(
		"Kalphite Cave", "Kalphite Cave", 3320, 3122, 0,
		"Fairy Ring BIQ / Shantay Pass", true, true, false, false, false,
		"Task-only cave; cannon Kalphite Workers for fast tasks or Soldiers for XP.");

	public static final SlayerLocation KALPHITE_LAIR = loc(
		"Kalphite Lair (KQ)", "Kalphite Lair", 3227, 3107, 0,
		"Fairy Ring BIQ", true, true, false, false, true,
		"Requires 1-2 Ropes (unless Desert Elite); home to Kalphite Queen.");

	public static final SlayerLocation SMOKE_DEVIL_DUNGEON = loc(
		"Smoke Devil Dungeon", "Smoke Devil Dungeon", 2412, 3061, 0,
		"Ring of Dueling (Castle Wars) / Fairy Ring BKP", true, true, false, false, false,
		"Task-only dungeon; barrage/cannon Smoke Devils or fight Thermonuclear Smoke Devil.");

	public static final SlayerLocation KRAKEN_COVE = loc(
		"Kraken Cove", "Kraken Cove", 2279, 3611, 0,
		"Fairy Ring AKQ / Piscatoris Teleport", false, false, false, false, true,
		"Task-only Cave Krakens and Kraken Boss (private instance available for 25k gp).");

	public static final SlayerLocation LIGHTHOUSE = loc(
		"Lighthouse Basement", "Lighthouse", 2509, 3636, 0,
		"Games Necklace (Barbarian Outpost) / Fairy Ring ALP", true, true, false, false, false,
		"Fastest cannon Dagannoth task in OSRS (requires Horror from the Deep).");

	public static final SlayerLocation WATERBIRTH = loc(
		"Waterbirth Island Dungeon", "Waterbirth Island", 2520, 3740, 0,
		"Lunar Waterbirth Teleport / Fairy Ring DKS", true, false, false, false, true,
		"Dagannoth Kings boss trio & Rock Crabs.");

	public static final SlayerLocation MYTHS_GUILD = loc(
		"Myths' Guild Dungeon", "Myths' Guild", 2457, 2850, 0,
		"Mythical Cape Teleport", false, false, false, false, false,
		"Closest Blue, Red, and Black Dragons to a bank (requires Dragon Slayer II).");

	public static final SlayerLocation LIZARDMAN_CANYON = loc(
		"Lizardman Canyon / Temple", "Lizardman Canyon", 1453, 3690, 0,
		"Xeric's Talisman (Inferno) / Fairy Ring DJR", true, true, false, false, false,
		"Cannon Lizardmen in Canyon or kill Shamans in Temple/Canyon for Dragon Warhammer.");

	public static final SlayerLocation IORWERTH_DUNGEON = loc(
		"Iorwerth Dungeon (Prifddinas)", "Iorwerth Dungeon", 3224, 6044, 0,
		"Teleport Crystal / Spirit Tree (Prifddinas)", false, true, false, false, false,
		"Cannonable Dark Beasts, Kurasks, Bloodvelds, Waterfiends, Nechryaels, and Moss Giants; drops Crystal Shards.");

	public static final SlayerLocation DARKMEYER = loc(
		"Darkmeyer (Vyrewatch Sentinels)", "Darkmeyer", 3604, 3356, 0,
		"Drakan's Medallion (Darkmeyer)", false, false, false, false, false,
		"Very AFK melee right next to altar & bank; drops Blood Shards (requires Sins of the Father).");

	public static final SlayerLocation MOS_LE_HARMLESS_CAVE = loc(
		"Mos Le'Harmless Caves", "Mos Le'Harmless", 3748, 2973, 0,
		"Minigame Teleport (Trouble Brewing) / Ectophial -> Charter", false, true, false, false, false,
		"Requires Witchwood Icon & lit Light Source; drops Black Mask.");

	public static final SlayerLocation FOSSIL_WYVERN_CAVE = loc(
		"Fossil Island Wyvern Cave", "Wyvern Cave", 3605, 3816, 0,
		"Digsite Pendant (Fossil Island) -> Mushroom Meadow", false, false, false, false, false,
		"Requires Wyvern/Elemental/Mind/DFS shield; task-only cavern available.");

	public static final SlayerLocation ASGARNIAN_ICE_DUNGEON = loc(
		"Asgarnian Ice Dungeon", "Asgarnian Ice Dungeon", 3008, 3150, 0,
		"Fairy Ring AIQ / Rimmington Portal", false, false, false, false, false,
		"Skeletal Wyverns, Ice Warriors, Ice Giants, Muggers/Hobgoblins.");

	public static final SlayerLocation GOD_WARS = loc(
		"God Wars Dungeon", "God Wars Dungeon", 2899, 3713, 0,
		"Trollheim / Ghommal's Hilt Teleport", true, false, false, false, true,
		"Bring god protection items; Aviansies, Spiritual Creatures, Greater/Black Demons, GWD bosses.");

	public static final SlayerLocation WILDY_GWD = loc(
		"Wilderness God Wars Dungeon", "Wilderness God Wars Dungeon", 3017, 3739, 0,
		"Ghorrock / Burning Amulet (Lava Maze)", true, false, false, true, false,
		"Ecumenical keys, Aviansies, Bloodvelds, Spiritual Creatures (bring god items; PvP area).");

	public static final SlayerLocation REVENANT_CAVES = loc(
		"Revenant Caves", "Revenant Caves", 3127, 3832, 0,
		"Revenant Cave Teleport / Burning Amulet", false, false, false, true, false,
		"Bring Bracelet of Ethereum + Wilderness weapon; high GP/hr (PvP area).");

	public static final SlayerLocation ARAXYTE_LAIR = loc(
		"Araxyte Lair (Darkmeyer)", "Araxyte Lair", 3658, 3409, 0,
		"Spider Cave Teleport / Drakan's Medallion (Ver Sinhaza)", true, true, false, false, true,
		"Cannon/Venator Bow Araxytes or fight Araxxor boss (92 Slayer, Priest in Peril).");

	public static final SlayerLocation MEIYERDITCH_LAB = loc(
		"Meiyerditch Laboratories", "Meiyerditch Laboratories", 3654, 3383, 0,
		"Drakan's Medallion (Ver Sinhaza)", true, true, false, false, false,
		"Best cannon Mutated Bloodvelds in OSRS (requires Sins of the Father).");

	public static final SlayerLocation JORMUNGAND = loc(
		"Jormungand's Prison (Basilisk Knights)", "Jormungand's Prison", 2463, 10412, 0,
		"Fremennik Isles / Lunar Moonclan -> Boat", false, false, false, false, false,
		"Basilisk Knights drop Basilisk Jaw (requires Fremennik Exiles; bring Mirror/V's Shield).");

	public static final SlayerLocation MOR_UL_REK = loc(
		"Mor Ul Rek (TzHaar)", "Mor Ul Rek", 2480, 5175, 0,
		"Fairy Ring BLP / Minigame Teleport (Fight Pit)", false, false, false, false, true,
		"Choose Fight Caves (TzTok-Jad) or Inferno (TzKal-Zuk) for massive bonus Slayer XP.");

	public static final SlayerLocation LUNAR_ISLE = loc(
		"Lunar Isle (Suqahs)", "Lunar Isle", 2115, 3942, 0,
		"Lunar Isle Teleport / Seal of Passage", false, true, false, false, false,
		"North-east Suqahs are fast cannon Slayer XP.");

	public static final SlayerLocation WARPED_DUNGEON = loc(
		"Poison Waste Dungeon (Warped)", "Poison Waste Dungeon", 2324, 3101, 0,
		"Fairy Ring DLR / Spirit Tree (Poison Waste)", false, false, false, false, false,
		"Warped Terrorbirds & Tortoises drop Warped Sceptre (requires Path of Glouphrie).");

	public static final SlayerLocation VARLAMORE_NEYPOTZLI = loc(
		"Neypotzli / Cam Torum", "Neypotzli", 1441, 9568, 1,
		"Quetzal Transport (Cam Torum) / Pendant of Ates", false, false, false, false, false,
		"Sulphur / Frost / Earthen Naguas drop Sulphur Blades & Glacial Temotli (free prayer/combat pots).");

	public static final SlayerLocation CUSTODIAN_CAVERN = loc(
		"Auburnvale / Custodian Cavern", "Custodian", 1368, 3344, 0,
		"Quetzal Transport (Auburnvale) / Pendant of Ates", false, false, false, false, false,
		"Custodian Stalkers in Varlamore (requires Shadows of Custodia).");

	public static final SlayerLocation GRYPHON_PEAK = loc(
		"Varlamore / Great Conch (Gryphons)", "Gryphon", 1560, 3055, 0,
		"Quetzal Transport / Sailing Chart", false, false, false, false, true,
		"Gryphons & Shellbane Gryphon boss alternative.");

	public static final SlayerLocation FROST_DRAGON_CAVERN = loc(
		"Fremennik / Frost Dragon Cavern", "Frost", 2680, 3990, 0,
		"Fremennik Boat / Sailing Chart", false, false, false, false, false,
		"Requires Dragonfire protection; drops Frost Dragon Bones.");

	public static final SlayerLocation AQUANITE_CAVERN = loc(
		"Fremennik / Aquanite Cavern", "Aquanite", 2795, 3615, 0,
		"Slayer Ring (Fremennik) / Fairy Ring AJR", false, false, false, false, false,
		"Use Protect from Magic and high Magic defence / Ranged.");

	public static final SlayerLocation ANCIENT_CAVERN = loc(
		"Ancient Cavern", "Ancient Cavern", 2512, 3516, 0,
		"Games Necklace (Barbarian Outpost) -> Whirlpool", false, false, false, false, false,
		"Waterfiends, Brutal Green Dragons, and Mithril Dragons.");

	public static final SlayerLocation LITHKREN_VAULT = loc(
		"Lithkren Vault", "Lithkren Vault", 3549, 10456, 0,
		"Digsite Pendant (Lithkren)", false, false, false, false, false,
		"Adamant & Rune Dragons (requires Dragon Slayer II; bring Insulated Boots for Rune Dragons).");

	public static final SlayerLocation DORGESH_KAAN_CAVE = loc(
		"Dorgesh-Kaan South Dungeon", "Dorgesh-Kaan", 2716, 5243, 0,
		"Dorgesh-Kaan Sphere", false, false, false, false, false,
		"Molanisks (bring Slayer Bell & Lit Light Source).");

	public static final SlayerLocation ZANARIS_ZYGOMITES = loc(
		"Zanaris / Fossil Island (Zygomites)", "Zanaris", 2418, 4446, 0,
		"Fairy Ring (Zanaris) or Digsite Pendant (Fossil Island)", false, false, false, false, false,
		"Fast task; bring Fungicide Spray (10) & refills.");

	public static final SlayerLocation BRAINSTORM_BREWERY = loc(
		"Braindeath Island (Fever Spiders)", "Braindeath Island", 2144, 5096, 0,
		"Rum-soaked teleport / Port Phasmatys Boat", false, false, false, false, false,
		"Must wear Slayer Gloves to avoid disease.");

	public static final SlayerLocation BRINE_RAT_CAVERN = loc(
		"Brine Rat Cavern", "Brine Rat Cavern", 2748, 3733, 0,
		"Fairy Ring DKS / Rellekka Teleport", false, true, false, false, false,
		"Requires a Spade to enter (Olaf's Quest); cannonable.");

	public static final SlayerLocation STRONGHOLD_SECURITY = loc(
		"Stronghold of Security", "Stronghold of Security", 3081, 3421, 0,
		"Skull Sceptre / Varrock Teleport", false, false, false, false, false,
		"Minotaurs (1F), Flesh Crawlers (2F), Catablepons (3F), Ankous (4F).");

	public static final SlayerLocation DEATH_PLATEAU = loc(
		"Death Plateau / Troll Stronghold", "Troll Stronghold", 2862, 3592, 0,
		"Games Necklace (Burthorpe) / Trollheim Teleport", false, true, false, false, false,
		"Ice Trolls on Jatizso (cannonable) or Mountain Trolls at Death Plateau.");

	public static final SlayerLocation JATIZSO_TROLLS = loc(
		"Jatizso (Ice Trolls)", "Jatizso", 2406, 3853, 0,
		"Fremennik Sea Boots / Rellekka -> Boat", true, true, false, false, false,
		"Fastest cannon Troll task (wear Neitiznot Shield + Protect from Ranged).");

	public static final SlayerLocation TORMENTED_TEMPLE = loc(
		"Ancient Guthixian Temple (Tormented Demons)", "Guthixian Temple", 3169, 3172, 0,
		"Guthixian Temple Teleport / Lumbridge Swamp", false, false, false, false, true,
		"Greater Demon alternative; drops Tormented Synapse & Burning Claws (While Guthix Sleeps).");

	public static final SlayerLocation CRASH_SITE_CAVERN = loc(
		"Crash Site Cavern (Demonic Gorillas)", "Crash Site Cavern", 2026, 5610, 0,
		"Royal Seed Pod -> Gnome Glider", false, false, false, false, true,
		"Black Demon alternative; drops Zenyte Shards (requires Monkey Madness II).");

	public static final SlayerLocation SOURHOG_CAVE = loc(
		"Sourhog Cave (Draynor)", "Sourhog Cave", 3166, 3309, 0,
		"Draynor Village / Amulet of Glory", false, false, false, false, false,
		"Wear Reinforced Goggles or Slayer Helm (requires A Porcine of Interest).");

	public static final SlayerLocation ABYSSAL_NEXUS = loc(
		"Abyssal Nexus (Abyssal Sire)", "Abyssal Nexus", 3039, 4788, 0,
		"Fairy Ring DIP", false, false, false, false, true,
		"Abyssal Demon boss variant; drops Unsired / Bludgeon pieces.");

	public static final SlayerLocation CERBERUS_LAIR = loc(
		"Cerberus' Lair (Taverley)", "Taverley Dungeon", 2884, 3397, 0,
		"Key Master Teleport / Taverley Dungeon", false, false, false, false, true,
		"Hellhound boss variant (91 Slayer); drops Primordial/Pegasian/Eternal crystals.");

	public static final SlayerLocation VORKATH_LAIR = loc(
		"Ungael (Vorkath)", "Ungael", 2272, 4050, 0,
		"Fremennik Sea Boots / Lunar Isle -> Boat", false, false, false, false, true,
		"Blue Dragon & Boss task variant (Dragon Slayer II); bring Antifire + Antivenom+.");

	public static final SlayerLocation ZULRAH_SHRINE = loc(
		"Zul-Andra (Zulrah)", "Zul-Andra", 2201, 3056, 0,
		"Zul-Andra Teleport / Fairy Ring BJS", false, false, false, false, true,
		"Boss task; bring Antivenom+/Serp Helm and Ranged/Magic switches.");

	public static final SlayerLocation MUSPAH_LAIR = loc(
		"Ghorrock Dungeon (Phantom Muspah)", "Weiss", 2875, 3948, 0,
		"Icy Basalt (Weiss)", false, false, false, false, true,
		"Boss task (Secrets of the North); bring Ranged + Magic + Smite/Sapphire bolts.");

	public static final SlayerLocation KBD_LAIR = loc(
		"King Black Dragon Lair", "Wilderness", 3067, 10253, 0,
		"Burning Amulet (Lava Maze) -> Lever", true, false, false, true, true,
		"Black Dragon & Boss task; lair itself is safe but lever approach is 42 Wilderness.");

	public static final SlayerLocation WILDY_BOSS_CAVES = loc(
		"Wilderness Boss Caves (Callisto / Venenatis / Vet'ion)", "Wilderness", 3293, 3847, 0,
		"Ferox Enclave / Burning Amulet / Wildy Obelisk", true, false, false, true, true,
		"Solo variants (Artio, Spindel, Calvar'ion) in lower Wildy; high GP (PvP area).");

	public static final SlayerLocation LUMBRIDGE_COWS = loc(
		"Lumbridge Cow Field", "Lumbridge", 3257, 3272, 0,
		"Lumbridge Home Teleport", false, true, false, false, false,
		"Fastest beginner Cows task.");

	public static final SlayerLocation LUMBRIDGE_GOBLINS = loc(
		"Lumbridge Goblin Village", "Lumbridge", 3246, 3240, 0,
		"Lumbridge Home Teleport", false, true, false, false, false,
		"Fast Turael/Spria Goblins task.");

	public static final SlayerLocation VARROCK_SEWERS = loc(
		"Varrock Sewers", "Varrock Sewers", 3237, 3458, 0,
		"Varrock Teleport", false, false, false, false, false,
		"Rats, Spiders, Ghosts, Skeletons, Zombies, Moss Giants, Scorpions.");

	public static final SlayerLocation AL_KHARID_SCORPIONS = loc(
		"Al Kharid Mine (Scorpions)", "Al Kharid", 3298, 3299, 0,
		"Amulet of Glory / Ring of Dueling (PvP Arena)", false, true, false, false, false,
		"Quick beginner Scorpions task.");

	public static final SlayerLocation DESERT_LIZARDS = loc(
		"Kharidian Desert (Lizards)", "Kharidian Desert", 3412, 3036, 0,
		"Fairy Ring DLQ / Shantay Pass", false, false, false, false, false,
		"Bring Ice Coolers & Waterskins (or Desert Amulet 4).");

	public static final SlayerLocation WHITE_WOLF_MOUNTAIN = loc(
		"White Wolf Mountain (Wolves)", "White Wolf Mountain", 2847, 3495, 0,
		"Camelot / Catherby Teleport", false, false, false, false, false,
		"Quick beginner Wolves task.");

	public static final SlayerLocation PORT_SARIM_CHICKENS = loc(
		"Lumbridge Farm (Chickens / Birds)", "Lumbridge", 3230, 3298, 0,
		"Lumbridge Teleport", false, true, false, false, false,
		"Fastest Birds task for Turael/Spria.");

	public static final SlayerLocation DWARVEN_MINE = loc(
		"Ice Mountain / Dwarven Mine", "Dwarven Mine", 3018, 3450, 0,
		"Falador Teleport / Skills Necklace (Mining Guild)", false, true, false, false, false,
		"Dwarves & Icefiends (top of Ice Mountain).");

	public static final SlayerLocation KARAMJA_MONKEYS = loc(
		"Karamja Jungle (Monkeys)", "Karamja", 2890, 3155, 0,
		"Amulet of Glory (Karamja) / Fairy Ring CKR", false, true, false, false, false,
		"Fast Turael/Spria Monkeys task; also Harpie Bug Swarms east of Karamja.");

	public static final SlayerLocation CANIFIS_GHOULS = loc(
		"Canifis / Morytania", "Canifis", 3495, 3488, 0,
		"Kharyrll Teleport / Fairy Ring CKS", false, true, false, false, false,
		"Ghouls (west of Canifis), Werewolves (Canifis), Shades (Mort'ton).");

	public static final SlayerLocation MUDSKIPPER_MOGRES = loc(
		"Mudskipper Point (Mogres)", "Mudskipper Point", 2993, 3113, 0,
		"Fairy Ring AIQ", false, false, false, false, false,
		"Throw Fishing Explosives at ominous fishing spots.");

	public static final SlayerLocation SAND_CRABS = loc(
		"Hosidius Beach (Sand Crabs)", "Hosidius", 1749, 3468, 0,
		"Hosidius House Portal / Xeric's Glade", false, false, false, false, false,
		"Very AFK Crabs task (Sand, Rock, or Ammonite Crabs all count).");

	public static final SlayerLocation KILLERWATT_PLANE = loc(
		"Draynor Manor (Killerwatt Plane)", "Draynor Manor", 3108, 3353, 0,
		"Draynor Manor Teleport / Amulet of Glory", false, false, false, false, false,
		"Wear Insulated Boots (portal is on top floor of Draynor Manor).");

	public static final SlayerLocation ZANARIS_OTHERWORLDLY = loc(
		"Zanaris (Otherworldly Beings)", "Zanaris", 2386, 4424, 0,
		"Fairy Ring (Zanaris)", false, false, false, false, false,
		"Easy Vannaka task west of Zanaris bank.");

	public static final SlayerLocation LEGENDS_SHADOW = loc(
		"Legends' Guild Basement (Shadow Warriors)", "Legends' Guild", 2728, 3377, 0,
		"Fairy Ring BLR / Quest Cape", false, false, false, false, false,
		"Requires Legends' Quest started.");

	public static final SlayerLocation HAUNTED_MINE_TERROR = loc(
		"Tarn's Lair (Terror Dogs)", "Tarn's Lair", 3440, 3232, 0,
		"Ring of Slaying (Tarn's Lair)", false, false, false, false, false,
		"Direct Slayer Ring teleport right next to Terror Dogs.");

	public static final SlayerLocation ROYAL_TROUBLE_SNAKES = loc(
		"Miscellania Dungeon (Sea Snakes)", "Miscellania", 2509, 3894, 0,
		"Ring of Wealth (Miscellania) / Fairy Ring CIP", false, false, false, false, false,
		"Bring Antipoison (requires Royal Trouble started).");

	public static final SlayerLocation FELDIP_OGRES = loc(
		"Feldip Hills / Combat Training Camp (Ogres)", "Feldip Hills", 2520, 3370, 0,
		"Ardougne Teleport / Ring of Dueling (Castle Wars)", false, true, false, false, false,
		"Cannonable Ogres north-west of Ardougne or in Corsairs' Cove.");

	public static final SlayerLocation SOPHANEM_SCABARITES = loc(
		"Sophanem Dungeon (Scabarites)", "Sophanem", 3294, 2786, 0,
		"Pharaoh's Sceptre / Fairy Ring AKH", true, true, false, false, false,
		"Bring Antipoison; fast cannon task.");

	public static final SlayerLocation WILDY_OUTDOORS = loc(
		"Wilderness (Surface / Dungeons)", "Wilderness", 3155, 3680, 0,
		"Ferox Enclave / Burning Amulet / Wildy Obelisk", true, true, false, true, false,
		"Krystilia Wilderness assignment (drops Larran's Keys; PvP area).");

	public static final SlayerLocation LAVA_DRAGON_ISLE = loc(
		"Lava Dragon Isle", "Lava Dragon Isle", 3202, 3832, 0,
		"Burning Amulet (Lava Maze) / Wildy Obelisk 44", true, false, false, true, false,
		"Deep Wilderness (36-43); bring Antifire & Magic/Ranged safespot gear.");

	public static final SlayerLocation DT2_BOSSES = loc(
		"The Stranglewood / DT2 Bosses", "Stranglewood", 1162, 3379, 0,
		"Ring of Shadows Teleports", false, false, false, false, true,
		"Vardorvis (Stranglewood), Duke Sucellus (Weiss), Leviathan (Scar), Whisperer (Lassar).");

	public static final SlayerLocation FOSSIL_TAR_SWAMP = loc(
		"Fossil Island Tar Swamp (Deranged Archaeologist)", "Fossil Island", 3683, 3706, 0,
		"Digsite Pendant -> Sticky Swamp Mushtree", false, false, false, false, true,
		"South end of Fossil Island Tar Swamp; dodge exploding special books.");

	public static final SlayerLocation VAMPYRIUM = loc(
		"Vampyrium (Venators / Maggot King)", "Vampyrium", 2603, 7808, 0,
		"Drakan's Medallion / Vampyrium", false, false, false, false, true,
		"Requires The Blood Moon Rises; bring Ivandis Flail, Blisterwood Flail, or Sunspear.");

	public static final SlayerLocation BARROWS = loc(
		"Barrows Mounds", "Barrows", 3565, 3306, 0,
		"Barrows Teleport / Morytania Legs 3+", false, false, false, false, true,
		"Bring Spade, Magic weapon, Ranged switch for Ahrim, and Prayer potions.");

	public static final SlayerLocation GIANT_MOLE = loc(
		"Falador Park (Giant Mole)", "Falador", 2997, 3376, 0,
		"Falador Teleport / Skills Necklace", false, false, false, false, true,
		"Bring Spade, Light Source, and Falador Shield 3+ for mole locator.");

	public static final SlayerLocation SARACHNIS = loc(
		"Forthos Dungeon (Sarachnis)", "Forthos Dungeon", 1669, 3567, 0,
		"Xeric's Glade / Hosidius Portal", true, false, false, false, true,
		"Crush weapon + Protect from Melee/Ranged; also counts for Spider tasks.");
}
