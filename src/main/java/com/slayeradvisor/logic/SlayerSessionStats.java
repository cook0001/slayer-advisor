package com.slayeradvisor.logic;

import javax.annotation.Nullable;
import lombok.Value;

public class SlayerSessionStats
{
	@Value
	public static class Snapshot
	{
		String taskKey;
		int killsCompleted;
		int remainingKills;
		int initialKills;
		int slayerXpGained;
		int superiorsSpawned;
		long elapsedSeconds;
		double killsPerHour;
		double xpPerHour;
		long etaSeconds;
	}

	private String activeTaskKey = "";
	private int initialKills;
	private int lastRemainingKills = -1;
	private int killsCompleted;
	private int slayerXpGained;
	private int superiorsSpawned;
	private long sessionStartMs = -1L;

	public synchronized void onTaskUpdate(@Nullable String taskKey, int remainingKills, int initialKills, long nowMs)
	{
		String normalizedKey = taskKey != null ? taskKey : "";
		if (normalizedKey.isEmpty() || remainingKills <= 0)
		{
			if (!activeTaskKey.isEmpty() && lastRemainingKills > 0 && remainingKills == 0
				&& (normalizedKey.isEmpty() || normalizedKey.equals(activeTaskKey)))
			{
				killsCompleted += lastRemainingKills;
			}
			activeTaskKey = "";
			lastRemainingKills = -1;
			this.initialKills = 0;
			return;
		}

		boolean newTask = !normalizedKey.equals(activeTaskKey)
			|| (lastRemainingKills >= 0 && remainingKills > lastRemainingKills);

		if (newTask)
		{
			activeTaskKey = normalizedKey;
			this.initialKills = initialKills > 0 ? initialKills : remainingKills;
			this.lastRemainingKills = remainingKills;
			this.killsCompleted = 0;
			this.slayerXpGained = 0;
			this.superiorsSpawned = 0;
			this.sessionStartMs = -1L;
			return;
		}

		if (initialKills > 0 && this.initialKills <= 0)
		{
			this.initialKills = initialKills;
		}

		if (remainingKills < lastRemainingKills)
		{
			int delta = lastRemainingKills - remainingKills;
			if (sessionStartMs < 0L)
			{
				sessionStartMs = nowMs;
			}
			killsCompleted += delta;
			lastRemainingKills = remainingKills;
		}
	}

	public synchronized void onSlayerXpGained(int deltaXp, long nowMs)
	{
		if (deltaXp <= 0 || activeTaskKey.isEmpty())
		{
			return;
		}
		if (sessionStartMs < 0L)
		{
			sessionStartMs = nowMs;
		}
		slayerXpGained += deltaXp;
	}

	public synchronized void onSuperiorSpawned(long nowMs)
	{
		if (activeTaskKey.isEmpty())
		{
			return;
		}
		if (sessionStartMs < 0L)
		{
			sessionStartMs = nowMs;
		}
		superiorsSpawned++;
	}

	public synchronized void reset()
	{
		killsCompleted = 0;
		slayerXpGained = 0;
		superiorsSpawned = 0;
		sessionStartMs = -1L;
	}

	public synchronized void clearAll()
	{
		activeTaskKey = "";
		initialKills = 0;
		lastRemainingKills = -1;
		reset();
	}

	public synchronized Snapshot snapshot(long nowMs)
	{
		long elapsedMs = sessionStartMs > 0L ? Math.max(0L, nowMs - sessionStartMs) : 0L;
		long elapsedSec = elapsedMs / 1000L;
		double hours = elapsedMs / 3_600_000.0;

		double killsHr = (killsCompleted > 0 && elapsedMs >= 1000L) ? killsCompleted / hours : 0.0;
		double xpHr = (slayerXpGained > 0 && elapsedMs >= 1000L) ? slayerXpGained / hours : 0.0;

		long etaSec = -1L;
		if (killsCompleted >= 2 && lastRemainingKills > 0 && killsHr > 0.0)
		{
			etaSec = Math.round((lastRemainingKills / killsHr) * 3600.0);
		}

		return new Snapshot(
			activeTaskKey,
			killsCompleted,
			Math.max(0, lastRemainingKills),
			initialKills,
			slayerXpGained,
			superiorsSpawned,
			elapsedSec,
			killsHr,
			xpHr,
			etaSec
		);
	}
}
