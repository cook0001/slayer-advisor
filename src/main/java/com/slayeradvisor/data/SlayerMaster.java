package com.slayeradvisor.data;

import lombok.Getter;
import net.runelite.api.coords.WorldPoint;

@Getter
public enum SlayerMaster
{
	TURAEL("Turael / Aya", 1, 3, 1, 0, "Burthorpe", new WorldPoint(2931, 3536, 0), false),
	SPRIA("Spria", 9, 3, 1, 0, "Draynor Village", new WorldPoint(3091, 3267, 0), false),
	MAZCHNA("Mazchna", 2, 20, 1, 6, "Canifis", new WorldPoint(3510, 3507, 0), false),
	VANNAKA("Vannaka", 3, 40, 1, 8, "Edgeville Dungeon", new WorldPoint(3145, 9914, 0), false),
	CHAELDAR("Chaeldar", 4, 70, 1, 10, "Zanaris", new WorldPoint(2444, 4431, 0), false),
	KONAR("Konar quo Maten", 8, 75, 1, 18, "Mount Karuulm", new WorldPoint(1308, 3786, 0), false),
	NIEVE("Nieve / Steve", 5, 85, 1, 12, "Tree Gnome Stronghold", new WorldPoint(2432, 3423, 0), false),
	DURADEL("Duradel / Kuradel", 6, 100, 50, 15, "Shilo Village", new WorldPoint(2869, 2982, 1), false),
	KRYSTILIA("Krystilia", 7, 3, 1, 25, "Edgeville (Wilderness)", new WorldPoint(3109, 3516, 0), true),
	MORTIMER("Mortimer", 10, 100, 70, 0, "Wyrmscraig Cavern", new WorldPoint(2589, 8614, 0), false);

	private final String displayName;
	private final int varbitId;
	private final int combatRequirement;
	private final int slayerRequirement;
	private final int basePoints;
	private final String locationName;
	private final WorldPoint location;
	private final boolean wilderness;

	SlayerMaster(
		String displayName,
		int varbitId,
		int combatRequirement,
		int slayerRequirement,
		int basePoints,
		String locationName,
		WorldPoint location,
		boolean wilderness)
	{
		this.displayName = displayName;
		this.varbitId = varbitId;
		this.combatRequirement = combatRequirement;
		this.slayerRequirement = slayerRequirement;
		this.basePoints = basePoints;
		this.locationName = locationName;
		this.location = location;
		this.wilderness = wilderness;
	}

	/**
	 * Long-run average Slayer points per completed task across a 1,000-task milestone cycle
	 * (5x on 10th, 15x on 50th, 25x on 100th, 35x on 250th, 50x on 1000th).
	 */
	public double getAveragePointsPerTask()
	{
		if (basePoints <= 0)
		{
			return 0.0;
		}
		// In 1,000 tasks: 1*50x + 3*35x + 8*25x + 8*15x + 80*5x + 900*1x = 1,775x total -> 1.775x per task.
		return basePoints * 1.775;
	}

	public static SlayerMaster fromVarbit(int varbitValue)
	{
		switch (varbitValue)
		{
			case 1:
				return TURAEL;
			case 2:
				return MAZCHNA;
			case 3:
				return VANNAKA;
			case 4:
				return CHAELDAR;
			case 5:
				return NIEVE;
			case 6:
				return DURADEL;
			case 7:
				return KRYSTILIA;
			case 8:
				return KONAR;
			case 9:
				return SPRIA;
			case 10:
				return MORTIMER;
			default:
				return DURADEL;
		}
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
