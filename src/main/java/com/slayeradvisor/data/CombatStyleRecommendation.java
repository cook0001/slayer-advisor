package com.slayeradvisor.data;

import lombok.Getter;

@Getter
public enum CombatStyleRecommendation
{
	BURST_BARRAGE("Burst / Barrage", "Ancient Magicks"),
	MELEE("Melee", "Any / Thralls"),
	RANGED_CANNON("Ranged / Cannon", "Any"),
	MAGIC("Magic", "Standard / Arceuus"),
	DEMONBANE("Demonbane", "Arceuus / Any"),
	DRAGONBANE("Dragonbane", "Any"),
	HYBRID_BOSS("Boss / Hybrid", "Boss-Specific");

	private final String displayName;
	private final String defaultSpellbook;

	CombatStyleRecommendation(String displayName, String defaultSpellbook)
	{
		this.displayName = displayName;
		this.defaultSpellbook = defaultSpellbook;
	}
}
