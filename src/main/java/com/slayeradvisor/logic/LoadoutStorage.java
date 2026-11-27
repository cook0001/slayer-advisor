package com.slayeradvisor.logic;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.slayeradvisor.data.SlayerMaster;
import com.slayeradvisor.model.TaskLoadout;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;

@Slf4j
@Singleton
public class LoadoutStorage
{
	public static final String CONFIG_GROUP = "slayeradvisor";
	private static final String KEY_SAVED_LOADOUTS = "saved_loadouts_v1";
	private static final String KEY_BLOCKED_PREFIX = "blocked_tasks_";
	private static final String KEY_SKIPPED_PREFIX = "skipped_tasks_";
	private static final String KEY_SELECTED_TAB = "ui_selected_tab";
	private static final String KEY_SELECTED_MASTER = "ui_selected_master";

	private final ConfigManager configManager;
	private final Gson gson;

	@Inject
	public LoadoutStorage(ConfigManager configManager, Gson gson)
	{
		this.configManager = configManager;
		this.gson = gson;
	}

	public Map<String, TaskLoadout> loadAllLoadouts()
	{
		String raw = configManager.getConfiguration(CONFIG_GROUP, KEY_SAVED_LOADOUTS);
		return deserializeLoadouts(gson, raw);
	}

	public void saveAllLoadouts(Map<String, TaskLoadout> loadouts)
	{
		if (loadouts == null || loadouts.isEmpty())
		{
			configManager.unsetConfiguration(CONFIG_GROUP, KEY_SAVED_LOADOUTS);
			return;
		}
		configManager.setConfiguration(CONFIG_GROUP, KEY_SAVED_LOADOUTS, serializeLoadouts(gson, loadouts));
	}

	public Set<String> loadBlockedTasks(SlayerMaster master)
	{
		return parseIdSet(configManager.getConfiguration(CONFIG_GROUP, KEY_BLOCKED_PREFIX + master.name()));
	}

	public void saveBlockedTasks(SlayerMaster master, Collection<String> taskIds)
	{
		saveIdSet(KEY_BLOCKED_PREFIX + master.name(), taskIds);
	}

	public Set<String> loadSkippedTasks(SlayerMaster master)
	{
		return parseIdSet(configManager.getConfiguration(CONFIG_GROUP, KEY_SKIPPED_PREFIX + master.name()));
	}

	public void saveSkippedTasks(SlayerMaster master, Collection<String> taskIds)
	{
		saveIdSet(KEY_SKIPPED_PREFIX + master.name(), taskIds);
	}

	public int loadSelectedTab()
	{
		String raw = configManager.getConfiguration(CONFIG_GROUP, KEY_SELECTED_TAB);
		if (raw == null || raw.isEmpty())
		{
			return 0;
		}
		try
		{
			int idx = Integer.parseInt(raw.trim());
			return idx >= 0 && idx <= 2 ? idx : 0;
		}
		catch (NumberFormatException ex)
		{
			return 0;
		}
	}

	public void saveSelectedTab(int tabIndex)
	{
		configManager.setConfiguration(CONFIG_GROUP, KEY_SELECTED_TAB, Integer.toString(tabIndex));
	}

	@Nullable
	public SlayerMaster loadSelectedMaster()
	{
		String raw = configManager.getConfiguration(CONFIG_GROUP, KEY_SELECTED_MASTER);
		if (raw == null || raw.trim().isEmpty())
		{
			return null;
		}
		try
		{
			return SlayerMaster.valueOf(raw.trim());
		}
		catch (IllegalArgumentException ex)
		{
			return null;
		}
	}

	public void saveSelectedMaster(SlayerMaster master)
	{
		if (master != null)
		{
			configManager.setConfiguration(CONFIG_GROUP, KEY_SELECTED_MASTER, master.name());
		}
	}

	private void saveIdSet(String key, Collection<String> ids)
	{
		if (ids == null || ids.isEmpty())
		{
			configManager.unsetConfiguration(CONFIG_GROUP, key);
			return;
		}
		configManager.setConfiguration(CONFIG_GROUP, key, formatIdSet(ids));
	}

	public static String serializeLoadouts(Gson gson, Map<String, TaskLoadout> loadouts)
	{
		if (loadouts == null || loadouts.isEmpty())
		{
			return "[]";
		}
		List<TaskLoadout> list = new ArrayList<>(loadouts.values());
		return gson.toJson(list.toArray(new TaskLoadout[0]));
	}

	public static Map<String, TaskLoadout> deserializeLoadouts(Gson gson, @Nullable String json)
	{
		Map<String, TaskLoadout> result = new LinkedHashMap<>();
		if (json == null || json.trim().isEmpty())
		{
			return result;
		}
		try
		{
			TaskLoadout[] parsed = gson.fromJson(json, TaskLoadout[].class);
			if (parsed == null)
			{
				return result;
			}
			for (TaskLoadout loadout : parsed)
			{
				if (loadout != null && loadout.getTaskId() != null && !loadout.getTaskId().trim().isEmpty())
				{
					result.put(loadout.getTaskId(), loadout);
				}
			}
		}
		catch (JsonSyntaxException ex)
		{
			log.warn("Ignoring malformed saved Slayer loadouts JSON", ex);
		}
		return result;
	}

	public static Set<String> parseIdSet(@Nullable String raw)
	{
		if (raw == null || raw.trim().isEmpty())
		{
			return new LinkedHashSet<>();
		}
		Set<String> set = new LinkedHashSet<>();
		for (String part : raw.split(","))
		{
			String trimmed = part.trim();
			if (!trimmed.isEmpty())
			{
				set.add(trimmed);
			}
		}
		return set;
	}

	public static String formatIdSet(@Nullable Collection<String> ids)
	{
		if (ids == null || ids.isEmpty())
		{
			return "";
		}
		StringBuilder sb = new StringBuilder();
		for (String id : ids)
		{
			if (id == null || id.trim().isEmpty())
			{
				continue;
			}
			if (sb.length() > 0)
			{
				sb.append(',');
			}
			sb.append(id.trim());
		}
		return sb.toString();
	}

	public static Map<String, TaskLoadout> emptyMap()
	{
		return Collections.emptyMap();
	}
}
