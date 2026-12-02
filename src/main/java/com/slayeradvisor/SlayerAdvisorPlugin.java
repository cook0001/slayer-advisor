package com.slayeradvisor;

import com.google.inject.Provides;
import com.slayeradvisor.data.SlayerLocation;
import com.slayeradvisor.data.SlayerMaster;
import com.slayeradvisor.data.SlayerTaskCatalog;
import com.slayeradvisor.data.SlayerTaskInfo;
import com.slayeradvisor.logic.LiveSlayerDetector;
import com.slayeradvisor.logic.LoadoutStorage;
import com.slayeradvisor.logic.SlayerSessionStats;
import com.slayeradvisor.logic.SlayerWeightCalculator;
import com.slayeradvisor.logic.TaskPrepEvaluator;
import com.slayeradvisor.logic.TaskPrepEvaluator.TaskPrepReport;
import com.slayeradvisor.model.LiveSlayerState;
import com.slayeradvisor.model.TaskLoadout;
import com.slayeradvisor.overlay.SlayerBankOverlay;
import com.slayeradvisor.overlay.SlayerHudOverlay;
import com.slayeradvisor.overlay.SlayerRouteManager;
import com.slayeradvisor.ui.SlayerAdvisorPanel;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Skill;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.OverlayMenuClicked;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "Slayer Advisor",
	description = "Live Slayer assistant covering all 10 masters: required gear & immunity checks, bank highlights, remembered per-task loadouts, Shortest Path routing, and block/skip weight calculator",
	tags = {"slayer", "task", "konar", "gear", "loadout", "bank", "weights", "block", "routing"}
)
public class SlayerAdvisorPlugin extends Plugin
{
	private static final int STATS_REFRESH_TICK_INTERVAL = 5;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ItemManager itemManager;

	@Inject
	private SlayerAdvisorConfig config;

	@Inject
	private LoadoutStorage storage;

	@Inject
	private SlayerRouteManager routeManager;

	@Inject
	private SlayerBankOverlay bankOverlay;

	@Inject
	private SlayerHudOverlay hudOverlay;

	private SlayerAdvisorPanel panel;
	private NavigationButton navButton;

	@Getter
	private volatile LiveSlayerState liveState = LiveSlayerState.loggedOut();

	@Getter
	@Nullable
	private volatile TaskPrepReport activePrepReport;

	@Getter
	@Nullable
	private volatile TaskPrepReport liveTaskPrepReport;

	@Getter
	@Nullable
	private volatile TaskPrepReport bankHighlightPrepReport;

	private final Map<String, TaskLoadout> savedLoadouts = new ConcurrentHashMap<>();
	private final Map<SlayerMaster, Set<String>> blockedByMaster = new EnumMap<>(SlayerMaster.class);
	private final Map<SlayerMaster, Set<String>> skippedByMaster = new EnumMap<>(SlayerMaster.class);
	private final Map<Integer, Integer> cachedBankCounts = new HashMap<>();
	private final SlayerSessionStats sessionStats = new SlayerSessionStats();
	private final Object stateLock = new Object();

	private volatile boolean running;
	private volatile String manualSelectedTaskId;
	private String lastLiveTaskKey = "";
	private long lastAccountHash = -1L;
	private int lastSlayerXp = -1;
	private boolean lastBankOpen;
	private boolean stateDirty = true;
	private int tickCounter;

	@Provides
	SlayerAdvisorConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SlayerAdvisorConfig.class);
	}

	@Override
	protected void startUp()
	{
		savedLoadouts.clear();
		savedLoadouts.putAll(storage.loadAllLoadouts());

		synchronized (blockedByMaster)
		{
			blockedByMaster.clear();
			skippedByMaster.clear();
			for (SlayerMaster master : SlayerMaster.values())
			{
				blockedByMaster.put(master, new LinkedHashSet<>(storage.loadBlockedTasks(master)));
				skippedByMaster.put(master, new LinkedHashSet<>(storage.loadSkippedTasks(master)));
			}
		}

		running = true;
		panel = createPanelOnEdt();
		BufferedImage icon = ImageUtil.loadImageResource(SlayerAdvisorPlugin.class, "/com/slayeradvisor/icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Slayer Advisor")
			.icon(icon)
			.priority(6)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		overlayManager.add(bankOverlay);
		overlayManager.add(hudOverlay);

		stateDirty = true;
		clientThread.invokeLater(() -> {
			if (running)
			{
				refreshLiveStateNow();
			}
		});
	}

	private SlayerAdvisorPanel createPanelOnEdt()
	{
		if (SwingUtilities.isEventDispatchThread())
		{
			return new SlayerAdvisorPanel(this, config, itemManager, routeManager, storage);
		}
		CompletableFuture<SlayerAdvisorPanel> future = new CompletableFuture<>();
		SwingUtilities.invokeLater(() -> {
			try
			{
				future.complete(new SlayerAdvisorPanel(this, config, itemManager, routeManager, storage));
			}
			catch (Throwable t)
			{
				future.completeExceptionally(t);
			}
		});
		try
		{
			return future.get();
		}
		catch (InterruptedException ex)
		{
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted creating SlayerAdvisorPanel", ex);
		}
		catch (ExecutionException ex)
		{
			throw new IllegalStateException("Failed creating SlayerAdvisorPanel", ex.getCause());
		}
	}

	@Override
	protected void shutDown()
	{
		running = false;
		overlayManager.remove(bankOverlay);
		overlayManager.remove(hudOverlay);

		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
		final SlayerAdvisorPanel panelToDispose = panel;
		panel = null;
		if (panelToDispose != null)
		{
			SwingUtilities.invokeLater(panelToDispose::dispose);
		}

		routeManager.shutDown();
		synchronized (stateLock)
		{
			cachedBankCounts.clear();
			activePrepReport = null;
			liveTaskPrepReport = null;
			bankHighlightPrepReport = null;
			liveState = LiveSlayerState.loggedOut();
			manualSelectedTaskId = null;
			lastLiveTaskKey = "";
			lastAccountHash = -1L;
			lastSlayerXp = -1;
			lastBankOpen = false;
		}
		sessionStats.clearAll();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState gs = event.getGameState();
		if (gs == GameState.LOGIN_SCREEN || gs == GameState.CONNECTION_LOST)
		{
			synchronized (stateLock)
			{
				cachedBankCounts.clear();
				lastSlayerXp = -1;
				lastBankOpen = false;
				liveState = LiveSlayerState.loggedOut();
				recomputePrepReportLocked();
			}
			schedulePanelRefresh();
		}
		else if (gs == GameState.LOGGED_IN)
		{
			lastSlayerXp = -1;
			stateDirty = true;
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		int varpId = event.getVarpId();
		if (varpId == VarPlayerID.SLAYER_COUNT
			|| varpId == VarPlayerID.SLAYER_COUNT_ORIGINAL
			|| varpId == VarPlayerID.SLAYER_TARGET
			|| varpId == VarPlayerID.SLAYER_AREA)
		{
			stateDirty = true;
			return;
		}

		int varbitId = event.getVarbitId();
		if (varbitId == VarbitID.SLAYER_TARGET_BOSSID
			|| varbitId == VarbitID.SLAYER_MASTER
			|| varbitId == VarbitID.SLAYER_POINTS
			|| varbitId == VarbitID.SLAYER_TASKS_COMPLETED
			|| varbitId == VarbitID.SLAYER_AUTOKILL_GARGOYLES
			|| varbitId == VarbitID.SLAYER_AUTOKILL_ROCKSLUGS
			|| varbitId == VarbitID.SLAYER_AUTOKILL_DESERTLIZARDS
			|| varbitId == VarbitID.SLAYER_AUTOKILL_ZYGOMITES
			|| varbitId == VarbitID.KOUREND_DIARY_ELITE_COMPLETE
			|| varbitId == VarbitID.SPELLBOOK
			|| varbitId == VarbitID.IRONMAN
			|| varbitId == VarbitID.RUNE_POUCH_TYPE_1
			|| varbitId == VarbitID.RUNE_POUCH_TYPE_2
			|| varbitId == VarbitID.RUNE_POUCH_TYPE_3
			|| varbitId == VarbitID.RUNE_POUCH_TYPE_4
			|| varbitId == VarbitID.RUNE_POUCH_QUANTITY_1
			|| varbitId == VarbitID.RUNE_POUCH_QUANTITY_2
			|| varbitId == VarbitID.RUNE_POUCH_QUANTITY_3
			|| varbitId == VarbitID.RUNE_POUCH_QUANTITY_4)
		{
			stateDirty = true;
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		int id = event.getContainerId();
		if (id == InventoryID.INV || id == InventoryID.WORN || id == InventoryID.BANK)
		{
			stateDirty = true;
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (event.getSkill() != Skill.SLAYER)
		{
			return;
		}
		int xp = event.getXp();
		if (lastSlayerXp >= 0 && xp > lastSlayerXp)
		{
			sessionStats.onSlayerXpGained(xp - lastSlayerXp, System.currentTimeMillis());
		}
		lastSlayerXp = xp;
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}
		String msg = event.getMessage();
		if (msg != null && msg.contains("A superior foe has appeared"))
		{
			sessionStats.onSuperiorSpawned(System.currentTimeMillis());
			schedulePanelRefresh();
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		routeManager.onGameTick();
		tickCounter++;

		checkAccountSwitch();

		boolean bankOpenNow = isBankWidgetOpen();
		if (bankOpenNow != lastBankOpen)
		{
			lastBankOpen = bankOpenNow;
			stateDirty = true;
		}

		if (stateDirty)
		{
			stateDirty = false;
			refreshLiveStateNow();
		}
		else if (tickCounter % STATS_REFRESH_TICK_INTERVAL == 0
			&& liveState.hasActiveTask()
			&& isViewingActiveLiveTask()
			&& sessionStats.snapshot(System.currentTimeMillis()).getKillsCompleted() > 0)
		{
			SlayerAdvisorPanel target = panel;
			if (target != null)
			{
				SwingUtilities.invokeLater(target::refreshIfTaskTab);
			}
		}
	}

	private void checkAccountSwitch()
	{
		long accountHash = client.getAccountHash();
		if (accountHash == -1L)
		{
			return;
		}
		synchronized (stateLock)
		{
			if (lastAccountHash != -1L && accountHash != lastAccountHash)
			{
				cachedBankCounts.clear();
				sessionStats.clearAll();
				lastSlayerXp = -1;
				stateDirty = true;
			}
			lastAccountHash = accountHash;
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!LoadoutStorage.CONFIG_GROUP.equals(event.getGroup()))
		{
			return;
		}
		String key = event.getKey();
		if (key != null && (key.startsWith("saved_loadouts")
			|| key.startsWith("blocked_tasks_")
			|| key.startsWith("skipped_tasks_")
			|| key.startsWith("ui_")))
		{
			return;
		}
		if ("defaultMaster".equals(key))
		{
			stateDirty = true;
			clientThread.invokeLater(() -> {
				if (running)
				{
					refreshLiveStateNow();
				}
			});
			return;
		}
		routeManager.onConfigUpdated();
		schedulePanelRefresh();
	}

	@Subscribe
	public void onOverlayMenuClicked(OverlayMenuClicked event)
	{
		if (event.getOverlay() != hudOverlay)
		{
			return;
		}
		String option = event.getEntry().getOption();
		if ("Clear Route".equals(option))
		{
			clearRoute();
		}
		else if ("Reset Task Stats".equals(option))
		{
			resetSessionStats();
		}
	}

	private boolean isBankWidgetOpen()
	{
		Widget items = client.getWidget(InterfaceID.Bankmain.ITEMS);
		return items != null && !items.isHidden();
	}

	private void refreshLiveStateNow()
	{
		if (!running)
		{
			return;
		}
		checkAccountSwitch();
		LiveSlayerState next;
		synchronized (stateLock)
		{
			next = LiveSlayerDetector.readLiveState(client, itemManager, config.defaultMaster(), cachedBankCounts);
			this.liveState = next;
			this.lastBankOpen = next.isBankOpen();

			if (next.isLoggedIn() && lastSlayerXp < 0)
			{
				lastSlayerXp = client.getSkillExperience(Skill.SLAYER);
			}

			String newTaskKey = next.hasActiveTask() ? next.getActiveTaskKey() : "";
			if (!newTaskKey.isEmpty() && !newTaskKey.equals(lastLiveTaskKey))
			{
				// Snap back to the newly assigned live task automatically
				manualSelectedTaskId = null;
			}
			lastLiveTaskKey = newTaskKey;

			sessionStats.onTaskUpdate(newTaskKey, next.getRemainingKills(), next.getInitialKills(), System.currentTimeMillis());

			recomputePrepReportLocked();
		}
		schedulePanelRefresh();
	}

	private void recomputePrepReport()
	{
		synchronized (stateLock)
		{
			recomputePrepReportLocked();
		}
	}

	private void recomputePrepReportLocked()
	{
		LiveSlayerState state = this.liveState;
		SlayerTaskInfo selected = getSelectedTask(state);
		TaskPrepReport selectedReport = selected != null
			? TaskPrepEvaluator.evaluate(selected, state, savedLoadouts.get(selected.getId()))
			: null;
		activePrepReport = selectedReport;
		bankHighlightPrepReport = (state.hasActiveTask() || manualSelectedTaskId != null)
			? selectedReport
			: null;

		SlayerTaskInfo liveTask = state.hasActiveTask() ? state.getResolvedTask() : null;
		if (liveTask == null)
		{
			liveTaskPrepReport = null;
		}
		else if (selected != null && liveTask.getId().equals(selected.getId()))
		{
			liveTaskPrepReport = selectedReport;
		}
		else
		{
			liveTaskPrepReport = TaskPrepEvaluator.evaluate(liveTask, state, savedLoadouts.get(liveTask.getId()));
		}
	}

	public SlayerTaskInfo getSelectedTask()
	{
		return getSelectedTask(liveState);
	}

	private SlayerTaskInfo getSelectedTask(LiveSlayerState state)
	{
		String manualId = manualSelectedTaskId;
		if (manualId != null)
		{
			SlayerTaskInfo manual = SlayerTaskCatalog.findById(manualId);
			if (manual != null)
			{
				return manual;
			}
		}
		if (state.hasActiveTask() && state.getResolvedTask() != null)
		{
			return state.getResolvedTask();
		}
		SlayerTaskInfo fallback = SlayerTaskCatalog.findById("gargoyles");
		return fallback != null ? fallback : SlayerTaskCatalog.all().get(0);
	}

	public boolean isViewingActiveLiveTask()
	{
		LiveSlayerState state = liveState;
		SlayerTaskInfo selected = getSelectedTask(state);
		return state.hasActiveTask()
			&& state.getResolvedTask() != null
			&& selected != null
			&& state.getResolvedTask().getId().equals(selected.getId());
	}

	public void selectTask(@Nullable String taskId)
	{
		this.manualSelectedTaskId = taskId;
		recomputePrepReport();
		schedulePanelRefresh();
	}

	public void snapToActiveTask()
	{
		this.manualSelectedTaskId = null;
		recomputePrepReport();
		schedulePanelRefresh();
	}

	@Nullable
	public TaskLoadout getSavedLoadout(String taskId)
	{
		return taskId != null ? savedLoadouts.get(taskId) : null;
	}

	public void captureLoadoutForTask(SlayerTaskInfo task, Consumer<TaskLoadout> onCompleteEdt)
	{
		if (task == null || !running)
		{
			return;
		}
		clientThread.invokeLater(() -> {
			if (!running)
			{
				return;
			}
			TaskLoadout captured = LiveSlayerDetector.captureCurrentLoadout(client, itemManager, task.getId());
			if (captured != null)
			{
				savedLoadouts.put(task.getId(), captured);
				storage.saveAllLoadouts(savedLoadouts);
				recomputePrepReport();
			}
			SwingUtilities.invokeLater(() -> {
				if (panel != null)
				{
					panel.refresh();
				}
				if (onCompleteEdt != null)
				{
					onCompleteEdt.accept(captured);
				}
			});
		});
	}

	public void clearLoadoutForTask(String taskId)
	{
		if (taskId == null)
		{
			return;
		}
		if (savedLoadouts.remove(taskId) != null)
		{
			storage.saveAllLoadouts(savedLoadouts);
			recomputePrepReport();
			schedulePanelRefresh();
		}
	}

	public Set<String> getBlockedTasks(SlayerMaster master)
	{
		synchronized (blockedByMaster)
		{
			Set<String> set = blockedByMaster.get(master);
			return set != null ? Collections.unmodifiableSet(new LinkedHashSet<>(set)) : Collections.emptySet();
		}
	}

	public Set<String> getSkippedTasks(SlayerMaster master)
	{
		synchronized (blockedByMaster)
		{
			Set<String> set = skippedByMaster.get(master);
			return set != null ? Collections.unmodifiableSet(new LinkedHashSet<>(set)) : Collections.emptySet();
		}
	}

	public boolean toggleBlockTask(SlayerMaster master, String taskId)
	{
		synchronized (blockedByMaster)
		{
			Set<String> blocked = blockedByMaster.computeIfAbsent(master, k -> new LinkedHashSet<>());
			Set<String> skipped = skippedByMaster.computeIfAbsent(master, k -> new LinkedHashSet<>());
			if (blocked.contains(taskId))
			{
				blocked.remove(taskId);
			}
			else
			{
				if (blocked.size() >= SlayerWeightCalculator.MAX_BLOCK_SLOTS)
				{
					return false;
				}
				blocked.add(taskId);
				skipped.remove(taskId);
			}
			storage.saveBlockedTasks(master, blocked);
			storage.saveSkippedTasks(master, skipped);
		}
		schedulePanelRefresh();
		return true;
	}

	public void toggleSkipTask(SlayerMaster master, String taskId)
	{
		synchronized (blockedByMaster)
		{
			Set<String> blocked = blockedByMaster.computeIfAbsent(master, k -> new LinkedHashSet<>());
			Set<String> skipped = skippedByMaster.computeIfAbsent(master, k -> new LinkedHashSet<>());
			if (skipped.contains(taskId))
			{
				skipped.remove(taskId);
			}
			else
			{
				skipped.add(taskId);
				blocked.remove(taskId);
			}
			storage.saveBlockedTasks(master, blocked);
			storage.saveSkippedTasks(master, skipped);
		}
		schedulePanelRefresh();
	}

	public void resetMasterPlan(SlayerMaster master)
	{
		synchronized (blockedByMaster)
		{
			Set<String> blocked = blockedByMaster.computeIfAbsent(master, k -> new LinkedHashSet<>());
			Set<String> skipped = skippedByMaster.computeIfAbsent(master, k -> new LinkedHashSet<>());
			blocked.clear();
			skipped.clear();
			storage.saveBlockedTasks(master, blocked);
			storage.saveSkippedTasks(master, skipped);
		}
		schedulePanelRefresh();
	}

	public void routeToLocation(SlayerTaskInfo task, SlayerLocation location)
	{
		routeManager.routeToLocation(task != null ? task.getDisplayName() : null, location);
		schedulePanelRefresh();
	}

	public void routeToMaster(SlayerMaster master)
	{
		routeManager.routeToMaster(master);
		schedulePanelRefresh();
	}

	public void clearRoute()
	{
		routeManager.clearRoute();
		schedulePanelRefresh();
	}

	public void resetSessionStats()
	{
		sessionStats.reset();
		schedulePanelRefresh();
	}

	public SlayerSessionStats.Snapshot getSessionStatsSnapshot()
	{
		return sessionStats.snapshot(System.currentTimeMillis());
	}

	private void schedulePanelRefresh()
	{
		SlayerAdvisorPanel target = panel;
		if (target == null)
		{
			return;
		}
		SwingUtilities.invokeLater(target::refresh);
	}
}
