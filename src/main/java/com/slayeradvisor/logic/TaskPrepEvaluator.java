package com.slayeradvisor.logic;

import com.slayeradvisor.data.RequiredGearRule;
import com.slayeradvisor.data.SlayerMaster;
import com.slayeradvisor.data.SlayerTaskInfo;
import com.slayeradvisor.model.LiveSlayerState;
import com.slayeradvisor.model.TaskLoadout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import lombok.Value;

public final class TaskPrepEvaluator
{
	private TaskPrepEvaluator()
	{
	}

	public enum RuleStatus
	{
		SATISFIED,
		EXEMPT,
		EQUIP_FROM_INVENTORY,
		MISSING_IN_BANK,
		MISSING
	}

	@Value
	public static class RuleCheckResult
	{
		RequiredGearRule rule;
		RuleStatus status;
		boolean mandatory;
		String statusNote;
		int bankQuantity;

		public boolean isSatisfied()
		{
			return status == RuleStatus.SATISFIED || status == RuleStatus.EXEMPT;
		}
	}

	@Value
	public static class LoadoutItemCheck
	{
		TaskLoadout.LoadoutEntry entry;
		int carriedQuantity;
		int missingQuantity;
		int bankQuantity;
		boolean needsEquip;

		public boolean isSatisfied()
		{
			return missingQuantity <= 0 && !needsEquip;
		}
	}

	@Value
	public static class BankHighlightHint
	{
		int itemId;
		int missingQuantity;
		String label;
		boolean mandatory;
	}

	@Value
	public static class TaskPrepReport
	{
		SlayerTaskInfo task;
		List<RuleCheckResult> ruleChecks;
		@Nullable
		TaskLoadout savedLoadout;
		List<LoadoutItemCheck> loadoutChecks;
		boolean spellbookMatches;
		String expectedSpellbook;
		String actualSpellbook;
		int mandatoryTotal;
		int mandatorySatisfied;
		int mandatoryMissingCount;
		int loadoutTotal;
		int loadoutSatisfied;
		int loadoutMissingCount;
		Map<Integer, BankHighlightHint> requiredRuleHighlights;
		Map<Integer, BankHighlightHint> loadoutHighlights;

		public boolean isAllMandatoryReady()
		{
			return mandatoryMissingCount == 0;
		}

		public boolean hasSavedLoadout()
		{
			return savedLoadout != null && !savedLoadout.getEntries().isEmpty();
		}

		public boolean isAllLoadoutReady()
		{
			return !hasSavedLoadout() || (loadoutMissingCount == 0 && spellbookMatches);
		}
	}

	public static TaskPrepReport evaluate(
		SlayerTaskInfo task,
		LiveSlayerState state,
		@Nullable TaskLoadout savedLoadout)
	{
		LiveSlayerState effectiveState = state != null ? state : LiveSlayerState.loggedOut();
		List<RequiredGearRule> rules = buildEffectiveRules(task, effectiveState);

		List<RuleCheckResult> ruleChecks = new ArrayList<>(rules.size());
		Map<Integer, BankHighlightHint> requiredHighlights = new LinkedHashMap<>();

		int mandatoryTotal = 0;
		int mandatorySatisfied = 0;
		int mandatoryMissing = 0;

		for (RequiredGearRule rule : rules)
		{
			boolean mandatory = rule.isMandatory();
			if (mandatory)
			{
				mandatoryTotal++;
			}

			RuleCheckResult result = evaluateRule(rule, effectiveState);
			ruleChecks.add(result);

			if (mandatory)
			{
				if (result.isSatisfied())
				{
					mandatorySatisfied++;
				}
				else
				{
					mandatoryMissing++;
				}
			}

			if (result.getStatus() == RuleStatus.MISSING_IN_BANK || result.getStatus() == RuleStatus.MISSING)
			{
				for (int matchId : rule.getMatchingItemIds())
				{
					requiredHighlights.putIfAbsent(
						matchId,
						new BankHighlightHint(matchId, 1, rule.getDisplayName(), mandatory)
					);
				}
			}
		}

		List<LoadoutItemCheck> loadoutChecks = new ArrayList<>();
		Map<Integer, BankHighlightHint> loadoutHighlights = new LinkedHashMap<>();
		int loadoutTotal = 0;
		int loadoutSatisfied = 0;
		int loadoutMissing = 0;

		String expectedSpellbook = savedLoadout != null ? savedLoadout.getSpellbookName() : "";
		String actualSpellbook = effectiveState.getActiveSpellbook();
		boolean spellbookMatches = expectedSpellbook.isEmpty()
			|| !effectiveState.isLoggedIn()
			|| expectedSpellbook.equalsIgnoreCase(actualSpellbook);

		if (savedLoadout != null)
		{
			Map<Integer, Integer> availWorn = new java.util.HashMap<>(effectiveState.getEquipmentCounts());
			Map<Integer, Integer> availInv = new java.util.HashMap<>(effectiveState.getInventoryCounts());
			Map<Integer, Integer> availPouch = new java.util.HashMap<>(effectiveState.getRunePouchCounts());

			for (TaskLoadout.LoadoutEntry entry : savedLoadout.getEntries())
			{
				loadoutTotal++;
				int itemId = entry.getItemId();
				int requiredQty = entry.getQuantity();
				int bankQty = effectiveState.getBankCount(itemId);

				int carried;
				boolean needsEquip = false;

				if (entry.isWorn())
				{
					int fromWorn = takeFrom(availWorn, itemId, requiredQty);
					int fromInv = takeFrom(availInv, itemId, requiredQty - fromWorn);
					carried = fromWorn + fromInv;
					needsEquip = fromWorn < requiredQty && carried >= requiredQty;
				}
				else if (entry.isRunePouch())
				{
					int fromPouch = takeFrom(availPouch, itemId, requiredQty);
					int fromInv = takeFrom(availInv, itemId, requiredQty - fromPouch);
					carried = fromPouch + fromInv;
				}
				else
				{
					int fromInv = takeFrom(availInv, itemId, requiredQty);
					int fromPouch = takeFrom(availPouch, itemId, requiredQty - fromInv);
					int fromWorn = takeFrom(availWorn, itemId, requiredQty - fromInv - fromPouch);
					carried = fromInv + fromPouch + fromWorn;
				}

				int missingQty = Math.max(0, requiredQty - carried);
				LoadoutItemCheck check = new LoadoutItemCheck(entry, carried, missingQty, bankQty, needsEquip);
				loadoutChecks.add(check);

				if (check.isSatisfied())
				{
					loadoutSatisfied++;
				}
				else
				{
					loadoutMissing++;
					if (missingQty > 0)
					{
						BankHighlightHint existing = loadoutHighlights.get(itemId);
						int totalMissing = (existing != null ? existing.getMissingQuantity() : 0) + missingQty;
						loadoutHighlights.put(
							itemId,
							new BankHighlightHint(itemId, totalMissing, entry.getName(), false)
						);
					}
				}
			}
		}

		return new TaskPrepReport(
			task,
			Collections.unmodifiableList(ruleChecks),
			savedLoadout,
			Collections.unmodifiableList(loadoutChecks),
			spellbookMatches,
			expectedSpellbook,
			actualSpellbook,
			mandatoryTotal,
			mandatorySatisfied,
			mandatoryMissing,
			loadoutTotal,
			loadoutSatisfied,
			loadoutMissing,
			Collections.unmodifiableMap(requiredHighlights),
			Collections.unmodifiableMap(loadoutHighlights)
		);
	}

	private static List<RequiredGearRule> buildEffectiveRules(SlayerTaskInfo task, LiveSlayerState state)
	{
		List<RequiredGearRule> rules = new ArrayList<>(task.getRequiredGear());
		boolean viewingActiveTask = state.hasActiveTask()
			&& state.getResolvedTask() != null
			&& state.getResolvedTask().getId().equals(task.getId());

		if (viewingActiveTask && state.isKaruulmKonarTask() && !rules.contains(RequiredGearRule.BOOTS_OF_STONE))
		{
			rules.add(0, RequiredGearRule.BOOTS_OF_STONE);
		}
		if (viewingActiveTask
			&& state.getActiveMaster() == SlayerMaster.KRYSTILIA
			&& !rules.contains(RequiredGearRule.LOOTING_BAG))
		{
			rules.add(RequiredGearRule.LOOTING_BAG);
		}
		return rules;
	}

	private static RuleCheckResult evaluateRule(RequiredGearRule rule, LiveSlayerState state)
	{
		if (rule == RequiredGearRule.BOOTS_OF_STONE && state.isKourendEliteComplete())
		{
			return new RuleCheckResult(rule, RuleStatus.EXEMPT, rule.isMandatory(), "Kourend Elite complete", 0);
		}

		if (!state.isLoggedIn())
		{
			return new RuleCheckResult(rule, RuleStatus.MISSING, rule.isMandatory(), rule.isMustEquip() ? "Equip required" : "Carry required", 0);
		}

		int wornCount = sumMatches(rule, state.getEquipmentCounts());
		int invCount = sumMatches(rule, state.getInventoryCounts());
		int bankCount = sumMatches(rule, state.getBankCounts());
		String autoNote = autoFinishSuffix(rule, state);

		if (rule.isMustEquip())
		{
			if (wornCount > 0)
			{
				return new RuleCheckResult(rule, RuleStatus.SATISFIED, rule.isMandatory(), "Equipped" + autoNote, bankCount);
			}
			if (invCount > 0)
			{
				return new RuleCheckResult(rule, RuleStatus.EQUIP_FROM_INVENTORY, rule.isMandatory(), "In inventory - equip it", bankCount);
			}
		}
		else
		{
			if (wornCount + invCount > 0)
			{
				return new RuleCheckResult(rule, RuleStatus.SATISFIED, rule.isMandatory(), "Carried" + autoNote, bankCount);
			}
		}

		if (bankCount > 0)
		{
			return new RuleCheckResult(rule, RuleStatus.MISSING_IN_BANK, rule.isMandatory(), "In bank (" + bankCount + ")" + autoNote, bankCount);
		}
		return new RuleCheckResult(rule, RuleStatus.MISSING, rule.isMandatory(), "Missing" + autoNote, 0);
	}

	private static int takeFrom(Map<Integer, Integer> pool, int itemId, int needed)
	{
		if (needed <= 0)
		{
			return 0;
		}
		int have = pool.getOrDefault(itemId, 0);
		if (have <= 0)
		{
			return 0;
		}
		int taken = Math.min(have, needed);
		pool.put(itemId, have - taken);
		return taken;
	}

	private static int sumMatches(RequiredGearRule rule, Map<Integer, Integer> containerCounts)
	{
		int total = 0;
		for (int id : rule.getMatchingItemIds())
		{
			total += containerCounts.getOrDefault(id, 0);
		}
		return total;
	}

	private static String autoFinishSuffix(RequiredGearRule rule, LiveSlayerState state)
	{
		switch (rule)
		{
			case ROCK_HAMMER:
				return state.isAutoSmashGargoyles() ? " (auto-smash on)" : " (manual finish)";
			case BAG_OF_SALT:
				return state.isAutoSaltRockslugs() ? " (auto-salt on)" : " (manual finish)";
			case ICE_COOLER:
				return state.isAutoCoolLizards() ? " (auto-cool on)" : " (manual finish)";
			case FUNGICIDE_SPRAY:
				return state.isAutoSprayZygomites() ? " (auto-spray on)" : " (manual finish)";
			default:
				return "";
		}
	}
}
