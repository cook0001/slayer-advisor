package com.slayeradvisor.data;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SlayerTaskInfo
{
	String id;
	String displayName;
	@Builder.Default
	List<String> aliases = Collections.emptyList();
	int slayerLevel;
	int iconItemId;
	CombatStyleRecommendation combatStyle;
	String weakness;
	String prayerHint;
	boolean hasSuperior;
	boolean extendable;
	String bossAlternative;
	String strategyTag;
	String tips;
	@Builder.Default
	List<RequiredGearRule> requiredGear = Collections.emptyList();
	@Builder.Default
	List<SlayerLocation> locations = Collections.emptyList();
	@Builder.Default
	Map<SlayerMaster, Integer> masterWeights = Collections.emptyMap();

	public int getWeightFor(SlayerMaster master)
	{
		return master != null ? masterWeights.getOrDefault(master, 0) : 0;
	}

	public boolean isAssignedBy(SlayerMaster master)
	{
		return getWeightFor(master) > 0;
	}

	public String getWikiUrl()
	{
		String slug = displayName.replace(' ', '_');
		return "https://oldschool.runescape.wiki/w/" + slug;
	}
}
