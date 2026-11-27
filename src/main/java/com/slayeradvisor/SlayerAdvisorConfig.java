package com.slayeradvisor;

import com.slayeradvisor.data.SlayerMaster;
import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup("slayeradvisor")
public interface SlayerAdvisorConfig extends Config
{
	enum HudVisibility
	{
		ON_TASK_ONLY("On active task"),
		ALWAYS("Always"),
		HIDDEN("Hidden");

		private final String label;

		HudVisibility(String label)
		{
			this.label = label;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	@ConfigSection(
		name = "Bank Highlights",
		description = "Highlight missing task gear and saved loadout items in the bank",
		position = 0
	)
	String bankSection = "bankSection";

	@ConfigSection(
		name = "On-Task HUD",
		description = "Configure the in-game Slayer HUD overlay",
		position = 1
	)
	String hudSection = "hudSection";

	@ConfigSection(
		name = "Routing & Defaults",
		description = "Configure Shortest Path, world map pins, and default Slayer Master",
		position = 2
	)
	String routingSection = "routingSection";

	@ConfigItem(
		keyName = "highlightRequiredGear",
		name = "Highlight required task gear",
		description = "Highlight missing mandatory Slayer gear and immunity items in your open bank",
		section = bankSection,
		position = 0
	)
	default boolean highlightRequiredGear()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightSavedLoadout",
		name = "Highlight saved task loadout",
		description = "Highlight missing items from your saved per-task loadout in your open bank",
		section = bankSection,
		position = 1
	)
	default boolean highlightSavedLoadout()
	{
		return true;
	}

	@ConfigItem(
		keyName = "requiredGearColor",
		name = "Required gear color",
		description = "Highlight color for missing required Slayer gear in the bank",
		section = bankSection,
		position = 2
	)
	default Color requiredGearColor()
	{
		return new Color(235, 95, 85);
	}

	@ConfigItem(
		keyName = "savedLoadoutColor",
		name = "Saved loadout color",
		description = "Highlight color for missing saved loadout items in the bank",
		section = bankSection,
		position = 3
	)
	default Color savedLoadoutColor()
	{
		return new Color(77, 163, 255);
	}

	@ConfigItem(
		keyName = "hudVisibility",
		name = "HUD visibility",
		description = "When to show the compact Slayer Advisor HUD overlay",
		section = hudSection,
		position = 0
	)
	default HudVisibility hudVisibility()
	{
		return HudVisibility.ON_TASK_ONLY;
	}

	@ConfigItem(
		keyName = "hudShowRates",
		name = "Show kills/hr, ETA & XP/hr",
		description = "Display live kills/hr, estimated time remaining, and Slayer XP/hr on the HUD",
		section = hudSection,
		position = 1
	)
	default boolean hudShowRates()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hudShowMissingGear",
		name = "Warn on missing task gear",
		description = "Display a warning row on the HUD if mandatory task gear is not carried or equipped",
		section = hudSection,
		position = 2
	)
	default boolean hudShowMissingGear()
	{
		return true;
	}

	@ConfigItem(
		keyName = "routeWithShortestPath",
		name = "Route with Shortest Path",
		description = "Send the selected Slayer spot or master to the Shortest Path plugin if installed",
		section = routingSection,
		position = 0
	)
	default boolean routeWithShortestPath()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showWorldMapPin",
		name = "Show World Map pin",
		description = "Place a World Map pin at the routed Slayer location or master",
		section = routingSection,
		position = 1
	)
	default boolean showWorldMapPin()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showHintArrow",
		name = "Show in-scene hint arrow",
		description = "Display a hint arrow once the routed destination enters your loaded scene",
		section = routingSection,
		position = 2
	)
	default boolean showHintArrow()
	{
		return true;
	}

	@ConfigItem(
		keyName = "defaultMaster",
		name = "Default Slayer Master",
		description = "Default master shown in the Weight & Block Calculator when off-task",
		section = routingSection,
		position = 3
	)
	default SlayerMaster defaultMaster()
	{
		return SlayerMaster.DURADEL;
	}
}
