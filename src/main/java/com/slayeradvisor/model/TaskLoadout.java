package com.slayeradvisor.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaskLoadout
{
	public static class LoadoutEntry
	{
		private int itemId;
		private String name;
		private int quantity;
		private boolean worn;
		private boolean runePouch;

		public LoadoutEntry()
		{
		}

		public LoadoutEntry(int itemId, String name, int quantity, boolean worn, boolean runePouch)
		{
			this.itemId = itemId;
			this.name = name != null ? name : "";
			this.quantity = Math.max(1, quantity);
			this.worn = worn;
			this.runePouch = runePouch;
		}

		public int getItemId()
		{
			return itemId;
		}

		public String getName()
		{
			return name != null ? name : "";
		}

		public int getQuantity()
		{
			return Math.max(1, quantity);
		}

		public boolean isWorn()
		{
			return worn;
		}

		public boolean isRunePouch()
		{
			return runePouch;
		}
	}

	private String taskId;
	private String spellbookName;
	private long savedAtEpochMs;
	private List<LoadoutEntry> entries;

	public TaskLoadout()
	{
		this.entries = new ArrayList<>();
	}

	public TaskLoadout(String taskId, String spellbookName, long savedAtEpochMs, List<LoadoutEntry> entries)
	{
		this.taskId = taskId;
		this.spellbookName = spellbookName != null ? spellbookName : "";
		this.savedAtEpochMs = savedAtEpochMs;
		this.entries = entries != null ? new ArrayList<>(entries) : new ArrayList<>();
	}

	public String getTaskId()
	{
		return taskId;
	}

	public String getSpellbookName()
	{
		return spellbookName != null ? spellbookName : "";
	}

	public long getSavedAtEpochMs()
	{
		return savedAtEpochMs;
	}

	public List<LoadoutEntry> getEntries()
	{
		return entries != null ? Collections.unmodifiableList(entries) : Collections.emptyList();
	}
}
