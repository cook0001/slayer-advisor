package com.slayeradvisor.logic;

import com.slayeradvisor.data.SlayerMaster;
import com.slayeradvisor.data.SlayerTaskCatalog;
import com.slayeradvisor.data.SlayerTaskInfo;
import com.slayeradvisor.model.LiveSlayerState;
import com.slayeradvisor.model.TaskLoadout;
import com.slayeradvisor.model.TaskLoadout.LoadoutEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.gameval.DBTableID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.game.ItemManager;

public final class LiveSlayerDetector
{
	private static final int BOSS_TASK_VARP_ID = 98;

	private static final int[] RUNE_POUCH_TYPE_VARBITS = {
		VarbitID.RUNE_POUCH_TYPE_1,
		VarbitID.RUNE_POUCH_TYPE_2,
		VarbitID.RUNE_POUCH_TYPE_3,
		VarbitID.RUNE_POUCH_TYPE_4
	};

	private static final int[] RUNE_POUCH_QTY_VARBITS = {
		VarbitID.RUNE_POUCH_QUANTITY_1,
		VarbitID.RUNE_POUCH_QUANTITY_2,
		VarbitID.RUNE_POUCH_QUANTITY_3,
		VarbitID.RUNE_POUCH_QUANTITY_4
	};

	private LiveSlayerDetector()
	{
	}

	/**
	 * Reads current Slayer task, unlocks, spellbook, equipment, inventory, rune pouch, and bank state.
	 * Must be called on the RuneLite client thread.
	 */
	public static LiveSlayerState readLiveState(
		Client client,
		ItemManager itemManager,
		SlayerMaster fallbackMaster,
		Map<Integer, Integer> cachedBankCounts)
	{
		if (client == null || client.getGameState() != GameState.LOGGED_IN)
		{
			return LiveSlayerState.loggedOut();
		}

		int remainingKills = Math.max(0, client.getVarpValue(VarPlayerID.SLAYER_COUNT));
		int initialKills = applyTaskSizeModifier(
			Math.max(0, client.getVarpValue(VarPlayerID.SLAYER_COUNT_ORIGINAL)),
			remainingKills,
			client.getVarbitValue(VarbitID.SLAYER_MODIFIER_ID),
			client.getVarbitValue(VarbitID.SLAYER_MODIFIER_VALUE),
			client.getVarbitValue(VarbitID.SLAYER_MODIFIER_NEGATIVE) == 1
		);

		String rawTaskName = null;
		String konarArea = null;
		if (remainingKills > 0)
		{
			rawTaskName = readActiveTaskName(client);
			konarArea = readActiveTaskArea(client);
		}

		SlayerTaskInfo resolvedTask = SlayerTaskCatalog.resolveByName(rawTaskName);

		int masterVarbit = client.getVarbitValue(VarbitID.SLAYER_MASTER);
		SlayerMaster activeMaster = masterVarbit > 0
			? SlayerMaster.fromVarbit(masterVarbit)
			: (fallbackMaster != null ? fallbackMaster : SlayerMaster.DURADEL);

		int slayerPoints = Math.max(0, client.getVarbitValue(VarbitID.SLAYER_POINTS));
		int taskStreak = Math.max(0, client.getVarbitValue(VarbitID.SLAYER_TASKS_COMPLETED));
		int slayerLevel = client.getRealSkillLevel(Skill.SLAYER);
		Player localPlayer = client.getLocalPlayer();
		int combatLevel = localPlayer != null ? localPlayer.getCombatLevel() : 3;

		boolean autoGargoyles = client.getVarbitValue(VarbitID.SLAYER_AUTOKILL_GARGOYLES) == 1;
		boolean autoRockslugs = client.getVarbitValue(VarbitID.SLAYER_AUTOKILL_ROCKSLUGS) == 1;
		boolean autoLizards = client.getVarbitValue(VarbitID.SLAYER_AUTOKILL_DESERTLIZARDS) == 1;
		boolean autoZygomites = client.getVarbitValue(VarbitID.SLAYER_AUTOKILL_ZYGOMITES) == 1;
		boolean kourendElite = client.getVarbitValue(VarbitID.KOUREND_DIARY_ELITE_COMPLETE) == 1;
		String spellbook = decodeSpellbook(client.getVarbitValue(VarbitID.SPELLBOOK));
		boolean ironman = client.getVarbitValue(VarbitID.IRONMAN) > 0;

		Widget bankItems = client.getWidget(InterfaceID.Bankmain.ITEMS);
		boolean bankOpen = bankItems != null && !bankItems.isHidden();

		Map<Integer, Integer> equipmentCounts = readContainerCounts(client, itemManager, InventoryID.WORN);
		Map<Integer, Integer> inventoryCounts = readContainerCounts(client, itemManager, InventoryID.INV);
		Map<Integer, Integer> runePouchCounts = hasRunePouch(inventoryCounts)
			? readRunePouchCounts(client, itemManager)
			: Collections.emptyMap();

		Map<Integer, Integer> bankSnapshot;
		ItemContainer bankContainer = client.getItemContainer(InventoryID.BANK);
		if (bankContainer != null)
		{
			Map<Integer, Integer> liveBank = readContainerCounts(client, itemManager, InventoryID.BANK);
			if (cachedBankCounts != null)
			{
				cachedBankCounts.clear();
				cachedBankCounts.putAll(liveBank);
			}
			bankSnapshot = liveBank;
		}
		else
		{
			bankSnapshot = cachedBankCounts != null ? new HashMap<>(cachedBankCounts) : Collections.emptyMap();
		}

		return LiveSlayerState.builder()
			.loggedIn(true)
			.rawTaskName(rawTaskName)
			.resolvedTask(resolvedTask)
			.konarArea(konarArea)
			.remainingKills(remainingKills)
			.initialKills(initialKills)
			.activeMaster(activeMaster)
			.slayerPoints(slayerPoints)
			.taskStreak(taskStreak)
			.slayerLevel(slayerLevel)
			.combatLevel(combatLevel)
			.autoSmashGargoyles(autoGargoyles)
			.autoSaltRockslugs(autoRockslugs)
			.autoCoolLizards(autoLizards)
			.autoSprayZygomites(autoZygomites)
			.kourendEliteComplete(kourendElite)
			.activeSpellbook(spellbook)
			.ironman(ironman)
			.bankOpen(bankOpen)
			.equipmentCounts(Collections.unmodifiableMap(equipmentCounts))
			.inventoryCounts(Collections.unmodifiableMap(inventoryCounts))
			.runePouchCounts(Collections.unmodifiableMap(runePouchCounts))
			.bankCounts(Collections.unmodifiableMap(bankSnapshot))
			.build();
	}

	/**
	 * Snapshots worn gear, inventory, carried rune pouch runes, and active spellbook into a TaskLoadout.
	 * Must be called on the RuneLite client thread.
	 */
	@Nullable
	public static TaskLoadout captureCurrentLoadout(Client client, ItemManager itemManager, String taskId)
	{
		if (client == null || client.getGameState() != GameState.LOGGED_IN || taskId == null || taskId.isEmpty())
		{
			return null;
		}

		List<LoadoutEntry> entries = new ArrayList<>();
		Map<Integer, Integer> wornOrdered = readOrderedContainerCounts(client, itemManager, InventoryID.WORN);
		for (Map.Entry<Integer, Integer> e : wornOrdered.entrySet())
		{
			entries.add(new LoadoutEntry(e.getKey(), resolveItemName(itemManager, e.getKey()), e.getValue(), true, false));
		}

		Map<Integer, Integer> invOrdered = readOrderedContainerCounts(client, itemManager, InventoryID.INV);
		for (Map.Entry<Integer, Integer> e : invOrdered.entrySet())
		{
			entries.add(new LoadoutEntry(e.getKey(), resolveItemName(itemManager, e.getKey()), e.getValue(), false, false));
		}

		if (hasRunePouch(invOrdered))
		{
			Map<Integer, Integer> pouchRunes = readRunePouchCounts(client, itemManager);
			for (Map.Entry<Integer, Integer> e : pouchRunes.entrySet())
			{
				entries.add(new LoadoutEntry(e.getKey(), resolveItemName(itemManager, e.getKey()), e.getValue(), false, true));
			}
		}

		if (entries.isEmpty())
		{
			return null;
		}

		String spellbook = decodeSpellbook(client.getVarbitValue(VarbitID.SPELLBOOK));
		return new TaskLoadout(taskId, spellbook, System.currentTimeMillis(), entries);
	}

	@Nullable
	private static String readActiveTaskName(Client client)
	{
		int taskId = client.getVarpValue(VarPlayerID.SLAYER_TARGET);
		if (taskId <= 0)
		{
			return null;
		}

		int taskRow = -1;
		if (taskId == BOSS_TASK_VARP_ID)
		{
			int bossId = client.getVarbitValue(VarbitID.SLAYER_TARGET_BOSSID);
			List<Integer> subRows = client.getDBRowsByValue(
				DBTableID.SlayerTaskSublist.ID,
				DBTableID.SlayerTaskSublist.COL_TASK_SUBTABLE_ID,
				0,
				bossId
			);
			if (subRows == null || subRows.isEmpty())
			{
				return null;
			}
			Object[] taskField = client.getDBTableField(subRows.get(0), DBTableID.SlayerTaskSublist.COL_TASK, 0);
			if (taskField == null || taskField.length == 0 || !(taskField[0] instanceof Integer))
			{
				return null;
			}
			taskRow = (Integer) taskField[0];
		}
		else
		{
			List<Integer> taskRows = client.getDBRowsByValue(
				DBTableID.SlayerTask.ID,
				DBTableID.SlayerTask.COL_ID,
				0,
				taskId
			);
			if (taskRows == null || taskRows.isEmpty())
			{
				return null;
			}
			taskRow = taskRows.get(0);
		}

		Object[] nameField = client.getDBTableField(taskRow, DBTableID.SlayerTask.COL_NAME_UPPERCASE, 0);
		if (nameField != null && nameField.length > 0 && nameField[0] instanceof String)
		{
			return (String) nameField[0];
		}
		return null;
	}

	@Nullable
	private static String readActiveTaskArea(Client client)
	{
		int areaId = client.getVarpValue(VarPlayerID.SLAYER_AREA);
		if (areaId <= 0)
		{
			return null;
		}
		List<Integer> areaRows = client.getDBRowsByValue(
			DBTableID.SlayerArea.ID,
			DBTableID.SlayerArea.COL_AREA_ID,
			0,
			areaId
		);
		if (areaRows == null || areaRows.isEmpty())
		{
			return null;
		}

		int row = areaRows.get(0);
		Object[] helperName = client.getDBTableField(row, DBTableID.SlayerArea.COL_AREA_NAME_IN_HELPER, 0);
		if (helperName != null && helperName.length > 0 && helperName[0] instanceof String)
		{
			String s = (String) helperName[0];
			if (!s.trim().isEmpty())
			{
				return s.trim();
			}
		}

		Object[] areaText = client.getDBTableField(row, DBTableID.SlayerArea.COL_AREA_TEXT, 0);
		if (areaText != null && areaText.length > 0 && areaText[0] instanceof String)
		{
			String s = (String) areaText[0];
			if (!s.trim().isEmpty())
			{
				return s.trim();
			}
		}
		return null;
	}

	private static Map<Integer, Integer> readContainerCounts(Client client, ItemManager itemManager, int inventoryId)
	{
		return readContainerCounts(client, itemManager, inventoryId, false);
	}

	private static Map<Integer, Integer> readOrderedContainerCounts(Client client, ItemManager itemManager, int inventoryId)
	{
		return readContainerCounts(client, itemManager, inventoryId, true);
	}

	private static Map<Integer, Integer> readContainerCounts(
		Client client,
		ItemManager itemManager,
		int inventoryId,
		boolean preserveOrder)
	{
		ItemContainer container = client.getItemContainer(inventoryId);
		if (container == null)
		{
			return Collections.emptyMap();
		}
		Map<Integer, Integer> counts = preserveOrder ? new LinkedHashMap<>() : new HashMap<>();
		for (Item item : container.getItems())
		{
			if (item == null || item.getId() <= 0 || item.getQuantity() <= 0)
			{
				continue;
			}
			if (inventoryId == InventoryID.INV && itemManager != null)
			{
				ItemComposition comp = itemManager.getItemComposition(item.getId());
				if (isNotedInventoryItem(inventoryId, comp != null ? comp.getNote() : -1))
				{
					continue;
				}
			}
			int canonical = itemManager.canonicalize(item.getId());
			counts.merge(canonical, item.getQuantity(), Integer::sum);
		}
		return counts;
	}

	public static boolean isNotedInventoryItem(int inventoryId, int noteLinkId)
	{
		return inventoryId == InventoryID.INV && noteLinkId != -1;
	}

	public static int applyTaskSizeModifier(
		int initialKills,
		int remainingKills,
		int modifierId,
		int modifierValue,
		boolean negative)
	{
		if (initialKills > 0 && modifierId == 2)
		{
			return Math.max(remainingKills, initialKills + (negative ? -modifierValue : modifierValue));
		}
		return initialKills;
	}

	private static boolean hasRunePouch(Map<Integer, Integer> inventoryCounts)
	{
		return inventoryCounts.getOrDefault(ItemID.BH_RUNE_POUCH, 0) > 0
			|| inventoryCounts.getOrDefault(ItemID.BH_RUNE_POUCH_TROUVER, 0) > 0
			|| inventoryCounts.getOrDefault(ItemID.DIVINE_RUNE_POUCH, 0) > 0
			|| inventoryCounts.getOrDefault(ItemID.DIVINE_RUNE_POUCH_TROUVER, 0) > 0;
	}

	private static Map<Integer, Integer> readRunePouchCounts(Client client, ItemManager itemManager)
	{
		EnumComposition runeEnum = client.getEnum(EnumID.RUNEPOUCH_RUNE);
		if (runeEnum == null)
		{
			return Collections.emptyMap();
		}
		Map<Integer, Integer> counts = new LinkedHashMap<>();
		for (int i = 0; i < RUNE_POUCH_TYPE_VARBITS.length; i++)
		{
			int type = client.getVarbitValue(RUNE_POUCH_TYPE_VARBITS[i]);
			int qty = client.getVarbitValue(RUNE_POUCH_QTY_VARBITS[i]);
			if (type <= 0 || qty <= 0)
			{
				continue;
			}
			int runeItemId = runeEnum.getIntValue(type);
			if (runeItemId > 0)
			{
				counts.merge(itemManager.canonicalize(runeItemId), qty, Integer::sum);
			}
		}
		return counts;
	}

	private static String resolveItemName(ItemManager itemManager, int itemId)
	{
		String name = itemManager.getItemComposition(itemId).getName();
		return (name != null && !name.isEmpty()) ? name : ("Item #" + itemId);
	}

	public static String decodeSpellbook(int varbitValue)
	{
		switch (varbitValue)
		{
			case 1:
				return "Ancient";
			case 2:
				return "Lunar";
			case 3:
				return "Arceuus";
			case 0:
			default:
				return "Standard";
		}
	}
}
