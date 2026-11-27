package com.slayeradvisor.logic;

import com.slayeradvisor.data.SlayerMaster;
import com.slayeradvisor.data.SlayerTaskCatalog;
import com.slayeradvisor.data.SlayerTaskInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import lombok.Value;

public final class SlayerWeightCalculator
{
	public static final int MAX_BLOCK_SLOTS = 7;
	public static final int SKIP_COST_POINTS = 30;

	private SlayerWeightCalculator()
	{
	}

	@Value
	public static class TaskWeightRow
	{
		SlayerTaskInfo task;
		int weight;
		double chancePercent;
		boolean blocked;
		boolean skipped;
	}

	@Value
	public static class CalculationResult
	{
		SlayerMaster master;
		List<TaskWeightRow> rows;
		int totalWeightAll;
		int totalUnblockedWeight;
		int blockedCount;
		int skippedCount;
		double skipProbability;
		double completeProbability;
		double expectedSkipsPerCompletedTask;
		double averagePointsPerTask;
		double averageSkipCostPerCompletedTask;
		double netPointsPerCompletedTask;
		boolean sustainable;
	}

	public static CalculationResult calculate(
		SlayerMaster master,
		Set<String> blockedTaskIds,
		Set<String> skippedTaskIds)
	{
		Set<String> blocked = blockedTaskIds != null ? blockedTaskIds : Collections.emptySet();
		Set<String> skipped = skippedTaskIds != null ? skippedTaskIds : Collections.emptySet();

		List<SlayerTaskInfo> masterTasks = new ArrayList<>(SlayerTaskCatalog.tasksForMaster(master));
		masterTasks.sort(Comparator
			.comparingInt((SlayerTaskInfo t) -> t.getWeightFor(master)).reversed()
			.thenComparing(SlayerTaskInfo::getDisplayName));

		int totalAll = 0;
		int totalUnblocked = 0;
		int blockedCount = 0;
		int skippedWeight = 0;
		int skippedCount = 0;

		for (SlayerTaskInfo task : masterTasks)
		{
			int w = task.getWeightFor(master);
			totalAll += w;
			if (blocked.contains(task.getId()))
			{
				blockedCount++;
			}
			else
			{
				totalUnblocked += w;
				if (skipped.contains(task.getId()))
				{
					skippedWeight += w;
					skippedCount++;
				}
			}
		}

		List<TaskWeightRow> rows = new ArrayList<>(masterTasks.size());
		for (SlayerTaskInfo task : masterTasks)
		{
			int w = task.getWeightFor(master);
			boolean isBlocked = blocked.contains(task.getId());
			boolean isSkipped = !isBlocked && skipped.contains(task.getId());
			double chancePct = (!isBlocked && totalUnblocked > 0)
				? (w * 100.0) / totalUnblocked
				: 0.0;
			rows.add(new TaskWeightRow(task, w, chancePct, isBlocked, isSkipped));
		}

		double skipProb = totalUnblocked > 0 ? ((double) skippedWeight) / totalUnblocked : 0.0;
		double completeProb = Math.max(0.0, 1.0 - skipProb);
		double expectedSkips = completeProb > 1e-6
			? skipProb / completeProb
			: (skipProb > 0.0 ? Double.POSITIVE_INFINITY : 0.0);

		double avgPts = master.getAveragePointsPerTask();
		double avgSkipCost = Double.isFinite(expectedSkips)
			? expectedSkips * SKIP_COST_POINTS
			: Double.POSITIVE_INFINITY;
		double netPts = Double.isFinite(avgSkipCost)
			? avgPts - avgSkipCost
			: Double.NEGATIVE_INFINITY;
		boolean sustainable = Double.isFinite(netPts) && netPts >= -1e-9;

		return new CalculationResult(
			master,
			Collections.unmodifiableList(rows),
			totalAll,
			totalUnblocked,
			blockedCount,
			skippedCount,
			skipProb,
			completeProb,
			expectedSkips,
			avgPts,
			avgSkipCost,
			netPts,
			sustainable
		);
	}
}
