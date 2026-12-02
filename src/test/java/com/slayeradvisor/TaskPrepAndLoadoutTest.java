package com.slayeradvisor;

import com.google.gson.Gson;
import com.slayeradvisor.data.RequiredGearRule;
import com.slayeradvisor.data.SlayerMaster;
import com.slayeradvisor.data.SlayerTaskCatalog;
import com.slayeradvisor.data.SlayerTaskInfo;
import com.slayeradvisor.logic.LiveSlayerDetector;
import com.slayeradvisor.logic.LoadoutStorage;
import com.slayeradvisor.logic.SlayerSessionStats;
import com.slayeradvisor.logic.TaskPrepEvaluator;
import com.slayeradvisor.logic.TaskPrepEvaluator.RuleCheckResult;
import com.slayeradvisor.logic.TaskPrepEvaluator.RuleStatus;
import com.slayeradvisor.logic.TaskPrepEvaluator.TaskPrepReport;
import com.slayeradvisor.model.LiveSlayerState;
import com.slayeradvisor.model.TaskLoadout;
import com.slayeradvisor.model.TaskLoadout.LoadoutEntry;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

import static org.junit.Assert.*;

public class TaskPrepAndLoadoutTest
{
	@Test
	public void karuulmKonarAutoRequiresBootsOfStoneUnlessKourendEliteDone()
	{
		SlayerTaskInfo fireGiants = SlayerTaskCatalog.findById("fire-giants");
		assertNotNull(fireGiants);

		LiveSlayerState karuulmMissing = LiveSlayerState.builder()
			.loggedIn(true)
			.rawTaskName("Fire giants")
			.resolvedTask(fireGiants)
			.konarArea("Karuulm Slayer Dungeon")
			.remainingKills(140)
			.activeMaster(SlayerMaster.KONAR)
			.kourendEliteComplete(false)
			.bankCounts(Collections.singletonMap(ItemID.BOOTS_OF_BRIMSTONE, 1))
			.build();

		TaskPrepReport missingReport = TaskPrepEvaluator.evaluate(fireGiants, karuulmMissing, null);
		assertEquals(1, missingReport.getMandatoryMissingCount());
		assertTrue(missingReport.getRequiredRuleHighlights().containsKey(ItemID.BOOTS_OF_STONE));
		assertTrue(missingReport.getRequiredRuleHighlights().containsKey(ItemID.BOOTS_OF_BRIMSTONE));

		LiveSlayerState karuulmElite = LiveSlayerState.builder()
			.loggedIn(true)
			.rawTaskName("Fire giants")
			.resolvedTask(fireGiants)
			.konarArea("Karuulm Slayer Dungeon")
			.remainingKills(140)
			.activeMaster(SlayerMaster.KONAR)
			.kourendEliteComplete(true)
			.build();

		TaskPrepReport exemptReport = TaskPrepEvaluator.evaluate(fireGiants, karuulmElite, null);
		assertTrue(exemptReport.isAllMandatoryReady());
		assertEquals(RuleStatus.EXEMPT, findRule(exemptReport, RequiredGearRule.BOOTS_OF_STONE).getStatus());
		assertFalse(exemptReport.getRequiredRuleHighlights().containsKey(ItemID.BOOTS_OF_STONE));
	}

	@Test
	public void detectsEquipFromInventoryAndBankHighlights()
	{
		SlayerTaskInfo basilisks = SlayerTaskCatalog.findById("basilisks");
		assertNotNull(basilisks);

		// Mirror shield sitting in inventory (must be equipped!)
		LiveSlayerState inInv = LiveSlayerState.builder()
			.loggedIn(true)
			.rawTaskName("Basilisks")
			.resolvedTask(basilisks)
			.remainingKills(120)
			.inventoryCounts(Collections.singletonMap(ItemID.SLAYER_MIRROR_SHIELD, 1))
			.build();

		TaskPrepReport invReport = TaskPrepEvaluator.evaluate(basilisks, inInv, null);
		RuleCheckResult shieldCheck = findRule(invReport, RequiredGearRule.MIRROR_SHIELD);
		assertEquals(RuleStatus.EQUIP_FROM_INVENTORY, shieldCheck.getStatus());
		assertFalse("Should not highlight bank copies when already in inventory",
			invReport.getRequiredRuleHighlights().containsKey(ItemID.SLAYER_MIRROR_SHIELD));

		// Equipped V's shield satisfies mirror shield rule
		LiveSlayerState equipped = LiveSlayerState.builder()
			.loggedIn(true)
			.rawTaskName("Basilisks")
			.resolvedTask(basilisks)
			.remainingKills(120)
			.equipmentCounts(Collections.singletonMap(ItemID.V_SHIELD, 1))
			.build();

		TaskPrepReport readyReport = TaskPrepEvaluator.evaluate(basilisks, equipped, null);
		assertTrue(readyReport.isAllMandatoryReady());
		assertEquals(RuleStatus.SATISFIED, findRule(readyReport, RequiredGearRule.MIRROR_SHIELD).getStatus());
	}

	@Test
	public void rememberedLoadoutChecksGearRunesAndSpellbook()
	{
		SlayerTaskInfo dustDevils = SlayerTaskCatalog.findById("dust-devils");
		assertNotNull(dustDevils);

		TaskLoadout saved = new TaskLoadout(
			"dust-devils",
			"Ancient",
			1_700_000_000_000L,
			Arrays.asList(
				new LoadoutEntry(ItemID.SLAYER_HELM_I, "Slayer helmet (i)", 1, true, false),
				new LoadoutEntry(ItemID._4DOSEPRAYERRESTORE, "Prayer potion(4)", 6, false, false),
				new LoadoutEntry(ItemID.DEATHRUNE, "Death rune", 500, false, true)
			)
		);

		Map<Integer, Integer> worn = new HashMap<>();
		worn.put(ItemID.SLAYER_HELM_I, 1);

		Map<Integer, Integer> inv = new HashMap<>();
		inv.put(ItemID._4DOSEPRAYERRESTORE, 2);

		Map<Integer, Integer> pouch = new HashMap<>();
		pouch.put(ItemID.DEATHRUNE, 500);

		Map<Integer, Integer> bank = new HashMap<>();
		bank.put(ItemID._4DOSEPRAYERRESTORE, 50);

		LiveSlayerState state = LiveSlayerState.builder()
			.loggedIn(true)
			.rawTaskName("Dust devils")
			.resolvedTask(dustDevils)
			.remainingKills(180)
			.activeSpellbook("Standard")
			.equipmentCounts(worn)
			.inventoryCounts(inv)
			.runePouchCounts(pouch)
			.bankCounts(bank)
			.build();

		TaskPrepReport report = TaskPrepEvaluator.evaluate(dustDevils, state, saved);
		assertTrue(report.isAllMandatoryReady());
		assertFalse("Wrong spellbook should flag mismatch", report.isSpellbookMatches());
		assertEquals(3, report.getLoadoutTotal());
		assertEquals(2, report.getLoadoutSatisfied());
		assertEquals(1, report.getLoadoutMissingCount());
		assertTrue(report.getLoadoutHighlights().containsKey(ItemID._4DOSEPRAYERRESTORE));
		assertEquals(4, report.getLoadoutHighlights().get(ItemID._4DOSEPRAYERRESTORE).getMissingQuantity());
		assertFalse(report.getLoadoutHighlights().containsKey(ItemID.DEATHRUNE));
	}

	@Test
	public void loadoutStorageJsonRoundTripAndCorruptRecovery()
	{
		Gson gson = new Gson();
		Map<String, TaskLoadout> input = new LinkedHashMap<>();
		input.put("gargoyles", new TaskLoadout(
			"gargoyles",
			"Standard",
			123456789L,
			Arrays.asList(
				new LoadoutEntry(ItemID.SLAYER_ROCK_HAMMER, "Rock hammer", 1, false, false),
				new LoadoutEntry(ItemID.SLAYER_HELM_I, "Slayer helmet (i)", 1, true, false)
			)
		));

		String json = LoadoutStorage.serializeLoadouts(gson, input);
		Map<String, TaskLoadout> restored = LoadoutStorage.deserializeLoadouts(gson, json);
		assertEquals(1, restored.size());
		TaskLoadout garg = restored.get("gargoyles");
		assertNotNull(garg);
		assertEquals("Standard", garg.getSpellbookName());
		assertEquals(2, garg.getEntries().size());
		assertEquals(ItemID.SLAYER_ROCK_HAMMER, garg.getEntries().get(0).getItemId());

		assertTrue(LoadoutStorage.deserializeLoadouts(gson, "{bad json").isEmpty());
		assertTrue(LoadoutStorage.deserializeLoadouts(gson, null).isEmpty());
	}

	@Test
	public void sessionStatsTracksKillsPerHourEtaAndResetsOnNewTask()
	{
		SlayerSessionStats stats = new SlayerSessionStats();
		long t0 = 1_000_000L;

		stats.onTaskUpdate("gargoyles", 100, 100, t0);
		assertEquals(0, stats.snapshot(t0).getKillsCompleted());
		assertEquals(-1L, stats.snapshot(t0).getEtaSeconds());

		// 1st kill starts timer
		stats.onTaskUpdate("gargoyles", 99, 100, t0 + 10_000L);
		stats.onSlayerXpGained(105, t0 + 10_000L);

		// 10 more kills over 60 seconds -> 11 kills in 60s = 660 kills/hr
		stats.onTaskUpdate("gargoyles", 89, 100, t0 + 70_000L);
		stats.onSlayerXpGained(1050, t0 + 70_000L);
		stats.onSuperiorSpawned(t0 + 70_000L);

		SlayerSessionStats.Snapshot snap = stats.snapshot(t0 + 70_000L);
		assertEquals(11, snap.getKillsCompleted());
		assertEquals(89, snap.getRemainingKills());
		assertEquals(1155, snap.getSlayerXpGained());
		assertEquals(1, snap.getSuperiorsSpawned());
		assertEquals(660.0, snap.getKillsPerHour(), 1.0);
		assertTrue("ETA should be roughly 485s", snap.getEtaSeconds() > 450 && snap.getEtaSeconds() < 520);

		// Assigning a different task resets session cleanly
		stats.onTaskUpdate("abyssal_demons", 150, 150, t0 + 120_000L);
		SlayerSessionStats.Snapshot resetSnap = stats.snapshot(t0 + 120_000L);
		assertEquals("abyssal_demons", resetSnap.getTaskKey());
		assertEquals(0, resetSnap.getKillsCompleted());
		assertEquals(0, resetSnap.getSuperiorsSpawned());

		// Completing the final kill when game clears task key to "" still credits remaining kill
		stats.onTaskUpdate("abyssal_demons", 1, 150, t0 + 180_000L);
		assertEquals(149, stats.snapshot(t0 + 180_000L).getKillsCompleted());
		stats.onTaskUpdate("", 0, 0, t0 + 182_000L);
		assertEquals(150, stats.snapshot(t0 + 182_000L).getKillsCompleted());
	}

	@Test
	public void liveDetectorHelpersSkipNotedInventoryAndApplySizeModifiers()
	{
		assertTrue(LiveSlayerDetector.isNotedInventoryItem(InventoryID.INV, 4151));
		assertFalse(LiveSlayerDetector.isNotedInventoryItem(InventoryID.INV, -1));
		assertFalse(LiveSlayerDetector.isNotedInventoryItem(InventoryID.BANK, 4151));

		assertEquals(175, LiveSlayerDetector.applyTaskSizeModifier(150, 150, 2, 25, false));
		assertEquals(125, LiveSlayerDetector.applyTaskSizeModifier(150, 100, 2, 25, true));
		assertEquals(140, LiveSlayerDetector.applyTaskSizeModifier(150, 140, 2, 25, true));
		assertEquals(150, LiveSlayerDetector.applyTaskSizeModifier(150, 150, 1, 25, false));
	}

	@Test
	public void multiContainerLoadoutDoesNotDoubleCountSameItem()
	{
		SlayerTaskInfo dustDevils = SlayerTaskCatalog.findById("dust-devils");
		assertNotNull(dustDevils);

		TaskLoadout saved = new TaskLoadout(
			"dust-devils",
			"Ancient",
			1_700_000_000_000L,
			Arrays.asList(
				new LoadoutEntry(ItemID.DEATHRUNE, "Death rune", 500, false, false),
				new LoadoutEntry(ItemID.DEATHRUNE, "Death rune", 1000, false, true)
			)
		);

		LiveSlayerState state = LiveSlayerState.builder()
			.loggedIn(true)
			.rawTaskName("Dust devils")
			.resolvedTask(dustDevils)
			.remainingKills(180)
			.activeSpellbook("Ancient")
			.runePouchCounts(Collections.singletonMap(ItemID.DEATHRUNE, 1000))
			.bankCounts(Collections.singletonMap(ItemID.DEATHRUNE, 2000))
			.build();

		TaskPrepReport report = TaskPrepEvaluator.evaluate(dustDevils, state, saved);
		assertEquals(1, report.getLoadoutMissingCount());
		assertTrue(report.getLoadoutHighlights().containsKey(ItemID.DEATHRUNE));
		assertEquals(500, report.getLoadoutHighlights().get(ItemID.DEATHRUNE).getMissingQuantity());
	}

	private static RuleCheckResult findRule(TaskPrepReport report, RequiredGearRule rule)
	{
		for (RuleCheckResult r : report.getRuleChecks())
		{
			if (r.getRule() == rule)
			{
				return r;
			}
		}
		fail("Expected rule " + rule + " in report");
		return null;
	}
}
