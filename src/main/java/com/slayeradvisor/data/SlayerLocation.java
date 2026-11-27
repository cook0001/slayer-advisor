package com.slayeradvisor.data;

import java.util.Locale;
import javax.annotation.Nullable;
import lombok.Builder;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

@Value
@Builder
public class SlayerLocation
{
	String name;
	String konarAreaTag;
	WorldPoint coordinates;
	String teleportHint;
	boolean multiCombat;
	boolean cannonable;
	boolean catacombs;
	boolean wilderness;
	boolean bossVariant;
	String notes;

	public boolean matchesKonarArea(@Nullable String activeKonarArea)
	{
		if (activeKonarArea == null || activeKonarArea.trim().isEmpty())
		{
			return false;
		}
		String active = activeKonarArea.trim().toLowerCase(Locale.ROOT);
		if (konarAreaTag != null && !konarAreaTag.isEmpty())
		{
			String tag = konarAreaTag.toLowerCase(Locale.ROOT);
			if (active.contains(tag) || tag.contains(active))
			{
				return true;
			}
		}
		String locName = name != null ? name.toLowerCase(Locale.ROOT) : "";
		return !locName.isEmpty() && (active.contains(locName) || locName.contains(active));
	}
}
