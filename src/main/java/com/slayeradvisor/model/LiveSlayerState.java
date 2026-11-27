package com.slayeradvisor.model;

import com.slayeradvisor.data.SlayerMaster;
import com.slayeradvisor.data.SlayerTaskInfo;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LiveSlayerState
{
	boolean loggedIn;
	@Nullable
	String rawTaskName;
	@Nullable
	SlayerTaskInfo resolvedTask;
	@Nullable
	String konarArea;
	int remainingKills;
	int initialKills;
	@Builder.Default
	SlayerMaster activeMaster = SlayerMaster.DURADEL;
	int slayerPoints;
	int taskStreak;
	int slayerLevel;
	int combatLevel;
	boolean autoSmashGargoyles;
	boolean autoSaltRockslugs;
	boolean autoCoolLizards;
	boolean autoSprayZygomites;
	boolean kourendEliteComplete;
	@Builder.Default
	String activeSpellbook = "Standard";
	boolean ironman;
	boolean bankOpen;
	@Builder.Default
	Map<Integer, Integer> equipmentCounts = Collections.emptyMap();
	@Builder.Default
	Map<Integer, Integer> inventoryCounts = Collections.emptyMap();
	@Builder.Default
	Map<Integer, Integer> runePouchCounts = Collections.emptyMap();
	@Builder.Default
	Map<Integer, Integer> bankCounts = Collections.emptyMap();

	public static LiveSlayerState loggedOut()
	{
		return LiveSlayerState.builder().loggedIn(false).build();
	}

	public boolean hasActiveTask()
	{
		return loggedIn
			&& remainingKills > 0
			&& (resolvedTask != null || (rawTaskName != null && !rawTaskName.trim().isEmpty()));
	}

	public String getActiveTaskDisplayName()
	{
		if (resolvedTask != null)
		{
			return resolvedTask.getDisplayName();
		}
		return rawTaskName != null ? rawTaskName : "";
	}

	public String getActiveTaskKey()
	{
		if (resolvedTask != null)
		{
			return resolvedTask.getId();
		}
		return rawTaskName != null ? rawTaskName.trim().toLowerCase(Locale.ROOT) : "";
	}

	public boolean isKaruulmKonarTask()
	{
		return konarArea != null && konarArea.toLowerCase(Locale.ROOT).contains("karuulm");
	}

	public int getWornCount(int itemId)
	{
		return equipmentCounts.getOrDefault(itemId, 0);
	}

	public int getInventoryCount(int itemId)
	{
		return inventoryCounts.getOrDefault(itemId, 0);
	}

	public int getRunePouchCount(int itemId)
	{
		return runePouchCounts.getOrDefault(itemId, 0);
	}

	public int getCarriedCount(int itemId)
	{
		return getWornCount(itemId) + getInventoryCount(itemId) + getRunePouchCount(itemId);
	}

	public int getBankCount(int itemId)
	{
		return bankCounts.getOrDefault(itemId, 0);
	}
}
