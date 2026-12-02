package com.slayeradvisor.ui;

import com.slayeradvisor.SlayerAdvisorConfig;
import com.slayeradvisor.SlayerAdvisorPlugin;
import com.slayeradvisor.data.RequiredGearRule;
import com.slayeradvisor.data.SlayerLocation;
import com.slayeradvisor.data.SlayerMaster;
import com.slayeradvisor.data.SlayerTaskCatalog;
import com.slayeradvisor.data.SlayerTaskInfo;
import com.slayeradvisor.logic.LoadoutStorage;
import com.slayeradvisor.logic.SlayerSessionStats;
import com.slayeradvisor.logic.SlayerWeightCalculator;
import com.slayeradvisor.logic.SlayerWeightCalculator.CalculationResult;
import com.slayeradvisor.logic.SlayerWeightCalculator.TaskWeightRow;
import com.slayeradvisor.logic.TaskPrepEvaluator.LoadoutItemCheck;
import com.slayeradvisor.logic.TaskPrepEvaluator.RuleCheckResult;
import com.slayeradvisor.logic.TaskPrepEvaluator.RuleStatus;
import com.slayeradvisor.logic.TaskPrepEvaluator.TaskPrepReport;
import com.slayeradvisor.model.LiveSlayerState;
import com.slayeradvisor.model.TaskLoadout;
import com.slayeradvisor.overlay.SlayerHudOverlay;
import com.slayeradvisor.overlay.SlayerRouteManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.AsyncBufferedImage;
import net.runelite.client.util.LinkBrowser;

public class SlayerAdvisorPanel extends PluginPanel
{
	private static final Color CARD_BG = new Color(34, 34, 34);
	private static final Color CARD_ALT_BG = new Color(40, 40, 40);
	private static final Color BORDER_MUTED = new Color(58, 58, 58);
	private static final Color GOLD = new Color(240, 198, 92);
	private static final Color SKY = new Color(110, 194, 255);
	private static final Color GOOD = new Color(86, 206, 126);
	private static final Color WARN = new Color(235, 95, 85);
	private static final Color AMBER = new Color(238, 174, 72);
	private static final Color TEXT_MUTED = new Color(165, 165, 165);
	private static final Color TAB_ACTIVE = new Color(62, 74, 92);
	private static final Color TAB_IDLE = new Color(42, 42, 42);

	private final SlayerAdvisorPlugin plugin;
	private final SlayerAdvisorConfig config;
	private final ItemManager itemManager;
	private final SlayerRouteManager routeManager;
	private final LoadoutStorage storage;

	private final JLabel statusPill = new JLabel("Off Task");
	private final JLabel pointsLabel = new JLabel("Pts: --");
	private final JLabel masterLabel = new JLabel("Master: --");
	private final JPanel activeRouteStrip = new JPanel(new BorderLayout(4, 0));
	private final JLabel activeRouteLabel = new JLabel();
	private final JLabel toastLabel = new JLabel(" ");
	private final Timer toastTimer;

	private final JButton[] tabButtons = new JButton[3];
	private final JPanel contentRoot = new JPanel(new BorderLayout());

	// Persistent search inputs so typing never loses focus across refreshes
	private final JTextField taskSearchField = new PlaceholderTextField("Search " + SlayerTaskCatalog.all().size() + " tasks...");
	private final JTextField weightsSearchField = new PlaceholderTextField("Filter master tasks...");
	private final JComboBox<SlayerTaskInfo> taskPickerCombo = new JComboBox<>();
	private final JComboBox<SlayerMaster> masterCombo = new JComboBox<>(SlayerMaster.values());

	private final ViewportWidthPanel taskBodyPanel = new ViewportWidthPanel();
	private final ViewportWidthPanel spotsBodyPanel = new ViewportWidthPanel();
	private final ViewportWidthPanel weightsBodyPanel = new ViewportWidthPanel();

	private JScrollPane activeScrollPane;
	private int activeTabIndex;
	private SlayerMaster selectedCalcMaster;
	private boolean loadoutMissingOnly;
	private boolean suppressComboEvents;

	public SlayerAdvisorPanel(
		SlayerAdvisorPlugin plugin,
		SlayerAdvisorConfig config,
		ItemManager itemManager,
		SlayerRouteManager routeManager,
		LoadoutStorage storage)
	{
		super(false);
		this.plugin = plugin;
		this.config = config;
		this.itemManager = itemManager;
		this.routeManager = routeManager;
		this.storage = storage;

		this.activeTabIndex = storage.loadSelectedTab();
		SlayerMaster storedMaster = storage.loadSelectedMaster();
		this.selectedCalcMaster = storedMaster != null ? storedMaster : config.defaultMaster();

		this.toastTimer = new Timer(2400, e -> toastLabel.setText(" "));
		this.toastTimer.setRepeats(false);

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		add(buildHeader(), BorderLayout.NORTH);
		add(contentRoot, BorderLayout.CENTER);

		initSearchListeners();
		populateTaskCombo("");
		masterCombo.setSelectedItem(selectedCalcMaster);

		switchTab(activeTabIndex, false);
		refresh();
	}

	public void dispose()
	{
		toastTimer.stop();
	}

	private JPanel buildHeader()
	{
		JPanel header = new JPanel();
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);
		header.setBorder(new EmptyBorder(8, 8, 4, 8));

		JPanel titleRow = new JPanel(new BorderLayout(6, 0));
		titleRow.setOpaque(false);
		titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel title = new JLabel("Slayer Advisor");
		title.setFont(FontManager.getRunescapeBoldFont().deriveFont(15f));
		title.setForeground(Color.WHITE);

		statusPill.setFont(FontManager.getRunescapeSmallFont());
		statusPill.setOpaque(true);
		statusPill.setBackground(CARD_ALT_BG);
		statusPill.setForeground(TEXT_MUTED);
		statusPill.setBorder(new EmptyBorder(2, 6, 2, 6));

		titleRow.add(title, BorderLayout.WEST);
		titleRow.add(statusPill, BorderLayout.EAST);
		header.add(titleRow);
		header.add(Box.createVerticalStrut(4));

		JPanel subRow = new JPanel(new BorderLayout(6, 0));
		subRow.setOpaque(false);
		subRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel infoFlow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		infoFlow.setOpaque(false);
		pointsLabel.setFont(FontManager.getRunescapeSmallFont());
		pointsLabel.setForeground(GOLD);
		JLabel sep = new JLabel("  |  ");
		sep.setFont(FontManager.getRunescapeSmallFont());
		sep.setForeground(BORDER_MUTED);
		masterLabel.setFont(FontManager.getRunescapeSmallFont());
		masterLabel.setForeground(TEXT_MUTED);
		infoFlow.add(pointsLabel);
		infoFlow.add(sep);
		infoFlow.add(masterLabel);

		JButton routeMasterBtn = makePillButton("Master", CARD_ALT_BG, SKY, 2);
		routeMasterBtn.setToolTipText("Route to your active Slayer Master");
		routeMasterBtn.addActionListener(e -> {
			SlayerMaster m = plugin.getLiveState().isLoggedIn()
				? plugin.getLiveState().getActiveMaster()
				: selectedCalcMaster;
			plugin.routeToMaster(m);
			showToast("Routed to " + m.getDisplayName());
		});

		subRow.add(infoFlow, BorderLayout.CENTER);
		subRow.add(routeMasterBtn, BorderLayout.EAST);
		header.add(subRow);
		header.add(Box.createVerticalStrut(6));

		activeRouteStrip.setBackground(new Color(32, 54, 42));
		activeRouteStrip.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(62, 128, 86)),
			new EmptyBorder(4, 6, 4, 6)
		));
		activeRouteStrip.setAlignmentX(Component.LEFT_ALIGNMENT);
		activeRouteLabel.setFont(FontManager.getRunescapeSmallFont());
		activeRouteLabel.setForeground(GOOD);
		JButton clearRouteBtn = makePillButton("Clear", new Color(56, 36, 36), WARN, 2);
		clearRouteBtn.addActionListener(e -> {
			plugin.clearRoute();
			showToast("Cleared active route");
		});
		activeRouteStrip.add(activeRouteLabel, BorderLayout.CENTER);
		activeRouteStrip.add(clearRouteBtn, BorderLayout.EAST);
		activeRouteStrip.setVisible(false);
		header.add(activeRouteStrip);

		JPanel tabsRow = new JPanel(new GridLayout(1, 3, 4, 0));
		tabsRow.setOpaque(false);
		tabsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		tabsRow.setBorder(new EmptyBorder(4, 0, 2, 0));

		String[] tabTitles = {"Task", "Spots", "Weights"};
		for (int i = 0; i < tabTitles.length; i++)
		{
			final int idx = i;
			JButton btn = makePillButton(tabTitles[i], TAB_IDLE, Color.WHITE, 5);
			btn.addActionListener(e -> switchTab(idx, true));
			tabButtons[i] = btn;
			tabsRow.add(btn);
		}
		header.add(tabsRow);

		toastLabel.setFont(FontManager.getRunescapeSmallFont());
		toastLabel.setForeground(SKY);
		toastLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		toastLabel.setBorder(new EmptyBorder(2, 2, 0, 2));
		header.add(toastLabel);

		return header;
	}

	private void initSearchListeners()
	{
		styleTextField(taskSearchField, "Search any of " + SlayerTaskCatalog.all().size() + " Slayer tasks...");
		taskSearchField.getDocument().addDocumentListener(new SimpleDocListener(() -> {
			populateTaskCombo(taskSearchField.getText());
			if (taskPickerCombo.getItemCount() > 0)
			{
				SlayerTaskInfo first = (SlayerTaskInfo) taskPickerCombo.getItemAt(0);
				if (first != null && !taskSearchField.getText().trim().isEmpty())
				{
					plugin.selectTask(first.getId());
				}
			}
		}));

		taskPickerCombo.setBackground(CARD_BG);
		taskPickerCombo.setForeground(Color.WHITE);
		taskPickerCombo.setFont(FontManager.getRunescapeSmallFont());
		taskPickerCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
			JLabel lbl = new JLabel(value != null ? value.getDisplayName() : "");
			lbl.setOpaque(true);
			lbl.setFont(FontManager.getRunescapeSmallFont());
			lbl.setBorder(new EmptyBorder(3, 6, 3, 6));
			lbl.setBackground(isSelected ? TAB_ACTIVE : CARD_BG);
			lbl.setForeground(Color.WHITE);
			return lbl;
		});
		taskPickerCombo.addActionListener(e -> {
			if (suppressComboEvents)
			{
				return;
			}
			SlayerTaskInfo picked = (SlayerTaskInfo) taskPickerCombo.getSelectedItem();
			if (picked != null)
			{
				plugin.selectTask(picked.getId());
			}
		});

		styleTextField(weightsSearchField, "Filter master tasks...");
		weightsSearchField.getDocument().addDocumentListener(new SimpleDocListener(() -> {
			if (activeTabIndex == 2)
			{
				rebuildWeightsBody();
			}
		}));

		masterCombo.setBackground(CARD_BG);
		masterCombo.setForeground(Color.WHITE);
		masterCombo.setFont(FontManager.getRunescapeSmallFont());
		masterCombo.addActionListener(e -> {
			if (suppressComboEvents)
			{
				return;
			}
			SlayerMaster picked = (SlayerMaster) masterCombo.getSelectedItem();
			if (picked != null && picked != selectedCalcMaster)
			{
				selectedCalcMaster = picked;
				storage.saveSelectedMaster(picked);
				rebuildWeightsBody();
			}
		});
	}

	private void populateTaskCombo(String query)
	{
		String q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
		List<SlayerTaskInfo> matches = new ArrayList<>();
		for (SlayerTaskInfo task : SlayerTaskCatalog.all())
		{
			if (q.isEmpty() || matchesQuery(task, q))
			{
				matches.add(task);
			}
		}
		matches.sort(Comparator.comparing(SlayerTaskInfo::getDisplayName));

		SlayerTaskInfo current = plugin.getSelectedTask();
		suppressComboEvents = true;
		try
		{
			taskPickerCombo.removeAllItems();
			for (SlayerTaskInfo t : matches)
			{
				taskPickerCombo.addItem(t);
			}
			if (current != null && matches.contains(current))
			{
				taskPickerCombo.setSelectedItem(current);
			}
		}
		finally
		{
			suppressComboEvents = false;
		}
	}

	private static boolean matchesQuery(SlayerTaskInfo task, String q)
	{
		if (task.getDisplayName().toLowerCase(Locale.ROOT).contains(q))
		{
			return true;
		}
		if (task.getBossAlternative() != null && task.getBossAlternative().toLowerCase(Locale.ROOT).contains(q))
		{
			return true;
		}
		for (String alias : task.getAliases())
		{
			if (alias.toLowerCase(Locale.ROOT).contains(q))
			{
				return true;
			}
		}
		return false;
	}

	private void switchTab(int index, boolean persist)
	{
		this.activeTabIndex = Math.max(0, Math.min(2, index));
		if (persist)
		{
			storage.saveSelectedTab(activeTabIndex);
		}
		for (int i = 0; i < tabButtons.length; i++)
		{
			boolean active = i == activeTabIndex;
			tabButtons[i].setBackground(active ? TAB_ACTIVE : TAB_IDLE);
			tabButtons[i].setForeground(active ? GOLD : Color.LIGHT_GRAY);
		}

		contentRoot.removeAll();
		if (activeTabIndex == 0)
		{
			contentRoot.add(buildTaskTabShell(), BorderLayout.CENTER);
		}
		else if (activeTabIndex == 1)
		{
			activeScrollPane = wrapScroll(spotsBodyPanel);
			contentRoot.add(activeScrollPane, BorderLayout.CENTER);
		}
		else
		{
			contentRoot.add(buildWeightsTabShell(), BorderLayout.CENTER);
		}

		refresh();
		contentRoot.revalidate();
		contentRoot.repaint();
	}

	private JPanel buildTaskTabShell()
	{
		JPanel shell = new JPanel(new BorderLayout(0, 4));
		shell.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel pickerWrap = new JPanel();
		pickerWrap.setLayout(new BoxLayout(pickerWrap, BoxLayout.Y_AXIS));
		pickerWrap.setBackground(ColorScheme.DARK_GRAY_COLOR);
		pickerWrap.setBorder(new EmptyBorder(4, 8, 4, 8));

		taskSearchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		taskSearchField.setAlignmentX(Component.LEFT_ALIGNMENT);
		pickerWrap.add(taskSearchField);
		pickerWrap.add(Box.createVerticalStrut(4));

		JPanel comboRow = new JPanel(new BorderLayout(4, 0));
		comboRow.setOpaque(false);
		comboRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		comboRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		comboRow.add(taskPickerCombo, BorderLayout.CENTER);

		JButton snapBtn = makePillButton("Active", CARD_ALT_BG, GOLD, 3);
		snapBtn.setToolTipText("Jump back to your live assigned Slayer task");
		snapBtn.addActionListener(e -> {
			taskSearchField.setText("");
			plugin.snapToActiveTask();
		});
		comboRow.add(snapBtn, BorderLayout.EAST);
		pickerWrap.add(comboRow);

		shell.add(pickerWrap, BorderLayout.NORTH);
		activeScrollPane = wrapScroll(taskBodyPanel);
		shell.add(activeScrollPane, BorderLayout.CENTER);
		return shell;
	}

	private JPanel buildWeightsTabShell()
	{
		JPanel shell = new JPanel(new BorderLayout(0, 4));
		shell.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel top = new JPanel();
		top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
		top.setBackground(ColorScheme.DARK_GRAY_COLOR);
		top.setBorder(new EmptyBorder(4, 8, 4, 8));

		JPanel masterRow = new JPanel(new BorderLayout(4, 0));
		masterRow.setOpaque(false);
		masterRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		masterRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		masterRow.add(masterCombo, BorderLayout.CENTER);

		JButton useActiveMasterBtn = makePillButton("Live", CARD_ALT_BG, SKY, 3);
		useActiveMasterBtn.setToolTipText("Select your current active Slayer Master");
		useActiveMasterBtn.addActionListener(e -> {
			LiveSlayerState state = plugin.getLiveState();
			SlayerMaster m = state.isLoggedIn() ? state.getActiveMaster() : config.defaultMaster();
			selectedCalcMaster = m;
			storage.saveSelectedMaster(m);
			suppressComboEvents = true;
			masterCombo.setSelectedItem(m);
			suppressComboEvents = false;
			rebuildWeightsBody();
		});
		masterRow.add(useActiveMasterBtn, BorderLayout.EAST);
		top.add(masterRow);
		top.add(Box.createVerticalStrut(4));

		weightsSearchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		weightsSearchField.setAlignmentX(Component.LEFT_ALIGNMENT);
		top.add(weightsSearchField);

		shell.add(top, BorderLayout.NORTH);
		activeScrollPane = wrapScroll(weightsBodyPanel);
		shell.add(activeScrollPane, BorderLayout.CENTER);
		return shell;
	}

	public void refreshIfTaskTab()
	{
		if (activeTabIndex == 0)
		{
			refresh();
		}
	}

	public void refresh()
	{
		int savedScroll = activeScrollPane != null ? activeScrollPane.getVerticalScrollBar().getValue() : 0;
		LiveSlayerState state = plugin.getLiveState();

		if (!state.isLoggedIn())
		{
			statusPill.setText("Logged Out");
			statusPill.setForeground(TEXT_MUTED);
			statusPill.setBackground(CARD_ALT_BG);
			pointsLabel.setText("Pts: --");
			masterLabel.setText("Master: --");
		}
		else if (state.hasActiveTask())
		{
			statusPill.setText(state.getRemainingKills() + " left");
			statusPill.setForeground(GOLD);
			statusPill.setBackground(new Color(54, 48, 30));
			pointsLabel.setText("Pts: " + state.getSlayerPoints());
			masterLabel.setText(shortMasterName(state.getActiveMaster()));
		}
		else
		{
			statusPill.setText("Off Task");
			statusPill.setForeground(TEXT_MUTED);
			statusPill.setBackground(CARD_ALT_BG);
			pointsLabel.setText("Pts: " + state.getSlayerPoints());
			masterLabel.setText(shortMasterName(state.getActiveMaster()));
		}

		String routeTarget = routeManager.getActiveTargetName();
		if (routeTarget != null && !routeTarget.isEmpty())
		{
			activeRouteLabel.setText("Route: " + clip(routeTarget, 24));
			activeRouteStrip.setVisible(true);
		}
		else
		{
			activeRouteStrip.setVisible(false);
		}

		SlayerTaskInfo selected = plugin.getSelectedTask();
		if (selected != null && taskSearchField.getText().trim().isEmpty())
		{
			suppressComboEvents = true;
			taskPickerCombo.setSelectedItem(selected);
			suppressComboEvents = false;
		}

		if (activeTabIndex == 0)
		{
			rebuildTaskBody();
		}
		else if (activeTabIndex == 1)
		{
			rebuildSpotsBody();
		}
		else
		{
			rebuildWeightsBody();
		}

		if (activeScrollPane != null && savedScroll > 0)
		{
			final JScrollPane scroll = activeScrollPane;
			final int pos = savedScroll;
			javax.swing.SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(pos));
		}
	}

	private void rebuildTaskBody()
	{
		taskBodyPanel.removeAll();
		LiveSlayerState state = plugin.getLiveState();
		SlayerTaskInfo task = plugin.getSelectedTask();
		TaskPrepReport report = plugin.getActivePrepReport();

		if (task == null)
		{
			return;
		}

		boolean viewingActive = plugin.isViewingActiveLiveTask();
		taskBodyPanel.add(buildTaskSummaryCard(task, state, viewingActive));
		taskBodyPanel.add(Box.createVerticalStrut(6));

		if (viewingActive)
		{
			SlayerSessionStats.Snapshot stats = plugin.getSessionStatsSnapshot();
			if (stats.getKillsCompleted() > 0 || stats.getSlayerXpGained() > 0 || stats.getSuperiorsSpawned() > 0)
			{
				taskBodyPanel.add(buildSessionStatsCard(stats));
				taskBodyPanel.add(Box.createVerticalStrut(6));
			}
		}

		if (report != null)
		{
			taskBodyPanel.add(buildRequiredGearSection(report));
			taskBodyPanel.add(Box.createVerticalStrut(6));
			taskBodyPanel.add(buildSavedLoadoutSection(task, state, report));
		}

		taskBodyPanel.revalidate();
		taskBodyPanel.repaint();
	}

	private JPanel buildTaskSummaryCard(SlayerTaskInfo task, LiveSlayerState state, boolean viewingActive)
	{
		JPanel card = makeCardPanel(viewingActive ? new Color(78, 68, 36) : BORDER_MUTED);

		JPanel topRow = new JPanel(new BorderLayout(8, 0));
		topRow.setOpaque(false);
		topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel iconLbl = new JLabel();
		iconLbl.setPreferredSize(new Dimension(28, 28));
		setScaledItemIcon(iconLbl, task.getIconItemId(), 26);

		JPanel titleCol = new JPanel();
		titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));
		titleCol.setOpaque(false);

		JLabel nameLbl = new JLabel(task.getDisplayName());
		nameLbl.setFont(FontManager.getRunescapeBoldFont().deriveFont(13f));
		nameLbl.setForeground(viewingActive ? GOLD : Color.WHITE);
		nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		String subText = viewingActive
			? "ACTIVE TASK - " + state.getRemainingKills() + " remaining"
			: "Browsing task (Lv " + task.getSlayerLevel() + " Slayer)";
		JLabel subLbl = new JLabel(subText);
		subLbl.setFont(FontManager.getRunescapeSmallFont());
		subLbl.setForeground(viewingActive ? GOOD : TEXT_MUTED);
		subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		titleCol.add(nameLbl);
		titleCol.add(subLbl);

		topRow.add(iconLbl, BorderLayout.WEST);
		topRow.add(titleCol, BorderLayout.CENTER);
		card.add(topRow);

		if (viewingActive && state.getKonarArea() != null && !state.getKonarArea().isEmpty())
		{
			card.add(Box.createVerticalStrut(5));
			JLabel konarLbl = new JLabel("Konar Area: " + state.getKonarArea());
			konarLbl.setFont(FontManager.getRunescapeSmallFont());
			konarLbl.setOpaque(true);
			konarLbl.setBackground(new Color(28, 50, 68));
			konarLbl.setForeground(SKY);
			konarLbl.setBorder(new EmptyBorder(3, 6, 3, 6));
			konarLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.add(konarLbl);
		}

		card.add(Box.createVerticalStrut(6));
		JPanel metaGrid = new JPanel(new GridLayout(0, 2, 6, 3));
		metaGrid.setOpaque(false);
		metaGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
		addMetaCell(metaGrid, "Style", task.getCombatStyle().getDisplayName(), SKY);
		addMetaCell(metaGrid, "Slayer Lvl", Integer.toString(task.getSlayerLevel()), Color.WHITE);
		addMetaCell(metaGrid, "Superior", task.isHasSuperior() ? "Yes" : "No", task.isHasSuperior() ? GOOD : TEXT_MUTED);
		addMetaCell(metaGrid, "Strategy", task.getStrategyTag(), GOLD);
		card.add(metaGrid);

		if (task.getWeakness() != null && !task.getWeakness().isEmpty())
		{
			card.add(Box.createVerticalStrut(4));
			card.add(makeWrappingText("Weakness: " + task.getWeakness(), Color.WHITE));
		}
		if (task.getPrayerHint() != null && !task.getPrayerHint().isEmpty())
		{
			card.add(Box.createVerticalStrut(2));
			card.add(makeWrappingText("Prayer: " + task.getPrayerHint(), Color.LIGHT_GRAY));
		}

		if (task.getBossAlternative() != null && !task.getBossAlternative().isEmpty())
		{
			card.add(Box.createVerticalStrut(4));
			JLabel bossLbl = new JLabel("Boss Alt: " + task.getBossAlternative());
			bossLbl.setFont(FontManager.getRunescapeSmallFont());
			bossLbl.setForeground(GOLD);
			bossLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.add(bossLbl);
		}

		if (task.getTips() != null && !task.getTips().isEmpty())
		{
			card.add(Box.createVerticalStrut(5));
			card.add(makeWrappingText(task.getTips(), TEXT_MUTED));
		}

		card.add(Box.createVerticalStrut(6));
		JPanel actionRow = new JPanel(new GridLayout(1, 2, 6, 0));
		actionRow.setOpaque(false);
		actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JButton spotsBtn = makePillButton("Spots (" + task.getLocations().size() + ")", CARD_ALT_BG, GOOD, 4);
		spotsBtn.addActionListener(e -> switchTab(1, true));

		JButton wikiBtn = makePillButton("OSRS Wiki", CARD_ALT_BG, SKY, 4);
		wikiBtn.addActionListener(e -> LinkBrowser.browse(task.getWikiUrl()));

		actionRow.add(spotsBtn);
		actionRow.add(wikiBtn);
		card.add(actionRow);

		return card;
	}

	private JPanel buildSessionStatsCard(SlayerSessionStats.Snapshot stats)
	{
		JPanel card = makeCardPanel(BORDER_MUTED);

		JPanel hdr = new JPanel(new BorderLayout(4, 0));
		hdr.setOpaque(false);
		hdr.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel title = new JLabel("Task Pace");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);

		JButton resetBtn = makePillButton("Reset", CARD_ALT_BG, TEXT_MUTED, 2);
		resetBtn.addActionListener(e -> {
			plugin.resetSessionStats();
			showToast("Reset task pace stats");
		});
		hdr.add(title, BorderLayout.WEST);
		hdr.add(resetBtn, BorderLayout.EAST);
		card.add(hdr);
		card.add(Box.createVerticalStrut(4));

		JPanel grid = new JPanel(new GridLayout(0, 2, 6, 3));
		grid.setOpaque(false);
		grid.setAlignmentX(Component.LEFT_ALIGNMENT);
		addMetaCell(grid, "Kills / hr", stats.getKillsPerHour() > 0 ? Long.toString(Math.round(stats.getKillsPerHour())) : "--", GOOD);
		addMetaCell(grid, "ETA", stats.getEtaSeconds() > 0 ? SlayerHudOverlay.formatDuration(stats.getEtaSeconds()) : "--", GOLD);
		addMetaCell(grid, "Slayer XP/hr", stats.getXpPerHour() > 0 ? SlayerHudOverlay.formatXpPerHour(stats.getXpPerHour()) : "--", SKY);
		addMetaCell(grid, "Superiors", Integer.toString(stats.getSuperiorsSpawned()), stats.getSuperiorsSpawned() > 0 ? GOLD : TEXT_MUTED);
		card.add(grid);

		return card;
	}

	private JPanel buildRequiredGearSection(TaskPrepReport report)
	{
		JPanel card = makeCardPanel(report.isAllMandatoryReady() ? BORDER_MUTED : new Color(138, 52, 48));

		JPanel hdr = new JPanel(new BorderLayout(6, 0));
		hdr.setOpaque(false);
		hdr.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel title = new JLabel("Task Gear");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);

		JLabel badge = new JLabel(report.isAllMandatoryReady()
			? "Ready"
			: report.getMandatoryMissingCount() + " Missing");
		badge.setFont(FontManager.getRunescapeSmallFont());
		badge.setForeground(report.isAllMandatoryReady() ? GOOD : WARN);

		hdr.add(title, BorderLayout.WEST);
		hdr.add(badge, BorderLayout.EAST);
		card.add(hdr);
		card.add(Box.createVerticalStrut(5));

		if (report.getRuleChecks().isEmpty())
		{
			card.add(makeWrappingText("No special Slayer gear required for this task.", TEXT_MUTED));
			return card;
		}

		for (RuleCheckResult check : report.getRuleChecks())
		{
			card.add(buildRuleRow(check));
			card.add(Box.createVerticalStrut(4));
		}

		return card;
	}

	private JPanel buildRuleRow(RuleCheckResult check)
	{
		RequiredGearRule rule = check.getRule();
		Color accent = statusColor(check);

		JPanel row = new JPanel(new BorderLayout(6, 0));
		row.setBackground(CARD_ALT_BG);
		row.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(0, 3, 0, 0, accent),
			new EmptyBorder(4, 6, 4, 6)
		));
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		row.setToolTipText("Click to copy search term for bank");

		JLabel iconLbl = new JLabel();
		iconLbl.setPreferredSize(new Dimension(24, 24));
		setScaledItemIcon(iconLbl, rule.getIconItemId(), 22);

		JPanel textCol = new JPanel();
		textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
		textCol.setOpaque(false);

		JLabel nameLbl = new JLabel(rule.getDisplayName());
		nameLbl.setFont(FontManager.getRunescapeSmallFont());
		nameLbl.setForeground(Color.WHITE);
		nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel statusLbl = new JLabel((check.isMandatory() ? "Required - " : "Optional - ") + check.getStatusNote());
		statusLbl.setFont(FontManager.getRunescapeSmallFont());
		statusLbl.setForeground(accent);
		statusLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		textCol.add(nameLbl);
		textCol.add(statusLbl);

		row.add(iconLbl, BorderLayout.WEST);
		row.add(textCol, BorderLayout.CENTER);

		row.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				String term = copyTermForRule(rule);
				copyToClipboard(term);
				showToast("Copied \"" + term + "\" for bank search");
			}
		});

		return row;
	}

	private JPanel buildSavedLoadoutSection(SlayerTaskInfo task, LiveSlayerState state, TaskPrepReport report)
	{
		JPanel card = makeCardPanel(BORDER_MUTED);

		JPanel hdr = new JPanel(new BorderLayout(4, 0));
		hdr.setOpaque(false);
		hdr.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel title = new JLabel("Remembered Loadout");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);

		JLabel countLbl = new JLabel(report.hasSavedLoadout()
			? report.getLoadoutSatisfied() + "/" + report.getLoadoutTotal()
			: "None");
		countLbl.setFont(FontManager.getRunescapeSmallFont());
		countLbl.setForeground(report.hasSavedLoadout()
			? (report.isAllLoadoutReady() ? GOOD : SKY)
			: TEXT_MUTED);

		hdr.add(title, BorderLayout.WEST);
		hdr.add(countLbl, BorderLayout.EAST);
		card.add(hdr);
		card.add(Box.createVerticalStrut(5));

		JPanel btnRow = new JPanel(new GridLayout(1, 2, 6, 0));
		btnRow.setOpaque(false);
		btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JButton saveBtn = makePillButton("Save Current", new Color(34, 58, 78), SKY, 4);
		saveBtn.setToolTipText("Remember your worn gear, inventory, rune pouch, and spellbook for " + task.getDisplayName());
		saveBtn.addActionListener(e -> {
			if (!state.isLoggedIn())
			{
				showToast("Log in first to snapshot your gear");
				return;
			}
			plugin.captureLoadoutForTask(task, captured -> {
				if (captured != null)
				{
					showToast("Saved " + captured.getEntries().size() + " items for " + task.getDisplayName());
				}
				else
				{
					showToast("Nothing worn or carried to save");
				}
			});
		});

		JButton clearBtn = makePillButton("Clear Saved", CARD_ALT_BG, report.hasSavedLoadout() ? WARN : TEXT_MUTED, 4);
		clearBtn.setEnabled(report.hasSavedLoadout());
		clearBtn.addActionListener(e -> {
			plugin.clearLoadoutForTask(task.getId());
			showToast("Cleared saved loadout for " + task.getDisplayName());
		});

		btnRow.add(saveBtn);
		btnRow.add(clearBtn);
		card.add(btnRow);
		card.add(Box.createVerticalStrut(6));

		if (!report.hasSavedLoadout())
		{
			card.add(makeWrappingText(
				"Gear up for " + task.getDisplayName() + " once and click Save Current. Slayer Advisor will auto-load it next task and highlight missing items in your bank.",
				TEXT_MUTED));
			return card;
		}

		// Spellbook + filter row
		JPanel subRow = new JPanel(new BorderLayout(4, 0));
		subRow.setOpaque(false);
		subRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		String sbText = report.getExpectedSpellbook().isEmpty()
			? "Spellbook: Any"
			: (report.isSpellbookMatches()
				? "Book: " + report.getExpectedSpellbook() + " (OK)"
				: "Switch to " + report.getExpectedSpellbook());
		JLabel sbLbl = new JLabel(sbText);
		sbLbl.setFont(FontManager.getRunescapeSmallFont());
		sbLbl.setForeground(report.isSpellbookMatches() ? GOOD : AMBER);

		JButton filterBtn = makePillButton(
			loadoutMissingOnly ? "Missing Only" : "All Items",
			loadoutMissingOnly ? new Color(64, 48, 32) : CARD_ALT_BG,
			loadoutMissingOnly ? AMBER : TEXT_MUTED,
			2
		);
		filterBtn.addActionListener(e -> {
			loadoutMissingOnly = !loadoutMissingOnly;
			rebuildTaskBody();
		});

		subRow.add(sbLbl, BorderLayout.CENTER);
		subRow.add(filterBtn, BorderLayout.EAST);
		card.add(subRow);
		card.add(Box.createVerticalStrut(5));

		int shown = 0;
		for (LoadoutItemCheck itemCheck : report.getLoadoutChecks())
		{
			if (loadoutMissingOnly && itemCheck.isSatisfied())
			{
				continue;
			}
			card.add(buildLoadoutItemRow(itemCheck));
			card.add(Box.createVerticalStrut(3));
			shown++;
		}

		if (shown == 0)
		{
			card.add(makeWrappingText("All saved loadout items are ready!", GOOD));
		}

		return card;
	}

	private JPanel buildLoadoutItemRow(LoadoutItemCheck check)
	{
		TaskLoadout.LoadoutEntry entry = check.getEntry();
		Color accent = check.isSatisfied()
			? GOOD
			: (check.isNeedsEquip() ? AMBER : (check.getBankQuantity() > 0 ? SKY : WARN));

		JPanel row = new JPanel(new BorderLayout(6, 0));
		row.setBackground(CARD_ALT_BG);
		row.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(0, 3, 0, 0, accent),
			new EmptyBorder(3, 5, 3, 5)
		));
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		String slotDesc = entry.isWorn() ? "Worn" : (entry.isRunePouch() ? "Rune Pouch" : "Inventory");
		row.setToolTipText(entry.getName() + " (" + slotDesc + ") - click to copy for bank search");

		JLabel iconLbl = new JLabel();
		iconLbl.setPreferredSize(new Dimension(20, 20));
		setScaledItemIcon(iconLbl, entry.getItemId(), 20);

		String slotTag = entry.isWorn() ? " [W]" : (entry.isRunePouch() ? " [P]" : "");
		JLabel nameLbl = new JLabel(clip(entry.getName(), slotTag.isEmpty() ? 19 : 16) + slotTag);
		nameLbl.setFont(FontManager.getRunescapeSmallFont());
		nameLbl.setForeground(check.isSatisfied() ? TEXT_MUTED : Color.WHITE);

		String rightText;
		if (check.isSatisfied())
		{
			rightText = entry.getQuantity() + "/" + entry.getQuantity();
		}
		else if (check.isNeedsEquip())
		{
			rightText = "Equip";
		}
		else if (check.getBankQuantity() > 0)
		{
			rightText = "-" + check.getMissingQuantity() + " (Bank)";
		}
		else
		{
			rightText = "-" + check.getMissingQuantity();
		}
		JLabel qtyLbl = new JLabel(rightText);
		qtyLbl.setFont(FontManager.getRunescapeSmallFont());
		qtyLbl.setForeground(accent);

		row.add(iconLbl, BorderLayout.WEST);
		row.add(nameLbl, BorderLayout.CENTER);
		row.add(qtyLbl, BorderLayout.EAST);

		row.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				copyToClipboard(entry.getName());
				showToast("Copied \"" + entry.getName() + "\"");
			}
		});

		return row;
	}

	private void rebuildSpotsBody()
	{
		spotsBodyPanel.removeAll();
		LiveSlayerState state = plugin.getLiveState();
		SlayerTaskInfo task = plugin.getSelectedTask();
		boolean viewingActive = plugin.isViewingActiveLiveTask();
		String activeKonarArea = viewingActive ? state.getKonarArea() : null;

		if (task != null)
		{
			JLabel sectionTitle = new JLabel("Spots for " + task.getDisplayName());
			sectionTitle.setFont(FontManager.getRunescapeBoldFont());
			sectionTitle.setForeground(GOLD);
			sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
			spotsBodyPanel.add(sectionTitle);
			spotsBodyPanel.add(Box.createVerticalStrut(4));

			if (activeKonarArea != null && !activeKonarArea.isEmpty())
			{
				JLabel konarHint = new JLabel("Konar Assignment: " + activeKonarArea);
				konarHint.setFont(FontManager.getRunescapeSmallFont());
				konarHint.setForeground(SKY);
				konarHint.setAlignmentX(Component.LEFT_ALIGNMENT);
				spotsBodyPanel.add(konarHint);
				spotsBodyPanel.add(Box.createVerticalStrut(6));
			}

			List<SlayerLocation> ordered = new ArrayList<>(task.getLocations());
			if (activeKonarArea != null && !activeKonarArea.isEmpty())
			{
				ordered.sort((a, b) -> Boolean.compare(
					b.matchesKonarArea(activeKonarArea),
					a.matchesKonarArea(activeKonarArea)
				));
			}

			for (SlayerLocation loc : ordered)
			{
				boolean konarMatch = loc.matchesKonarArea(activeKonarArea);
				spotsBodyPanel.add(buildSpotCard(task, loc, konarMatch));
				spotsBodyPanel.add(Box.createVerticalStrut(6));
			}
		}

		spotsBodyPanel.add(Box.createVerticalStrut(4));
		JLabel mastersTitle = new JLabel("Slayer Masters (Quick Route)");
		mastersTitle.setFont(FontManager.getRunescapeBoldFont());
		mastersTitle.setForeground(Color.WHITE);
		mastersTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
		spotsBodyPanel.add(mastersTitle);
		spotsBodyPanel.add(Box.createVerticalStrut(4));

		for (SlayerMaster master : SlayerMaster.values())
		{
			spotsBodyPanel.add(buildMasterRouteRow(master, state.isLoggedIn() && state.getActiveMaster() == master));
			spotsBodyPanel.add(Box.createVerticalStrut(4));
		}

		spotsBodyPanel.revalidate();
		spotsBodyPanel.repaint();
	}

	private JPanel buildSpotCard(SlayerTaskInfo task, SlayerLocation loc, boolean konarMatch)
	{
		boolean isRouted = loc.getCoordinates() != null && loc.getCoordinates().equals(routeManager.getActiveTargetPoint());
		Color borderColor = konarMatch ? SKY : (isRouted ? GOOD : BORDER_MUTED);
		JPanel card = makeCardPanel(borderColor);

		JLabel nameLbl = new JLabel(loc.getName());
		nameLbl.setFont(FontManager.getRunescapeBoldFont());
		nameLbl.setForeground(konarMatch ? SKY : Color.WHITE);
		nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(nameLbl);

		JPanel tagsFlow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
		tagsFlow.setOpaque(false);
		tagsFlow.setAlignmentX(Component.LEFT_ALIGNMENT);
		if (konarMatch)
		{
			tagsFlow.add(makeTagChip("KONAR", new Color(26, 62, 86), SKY));
		}
		if (loc.isMultiCombat())
		{
			tagsFlow.add(makeTagChip("Multi", new Color(40, 62, 46), GOOD));
		}
		if (loc.isCannonable())
		{
			tagsFlow.add(makeTagChip("Cannon", new Color(64, 54, 30), GOLD));
		}
		if (loc.isCatacombs())
		{
			tagsFlow.add(makeTagChip("Catacombs", new Color(56, 42, 74), new Color(190, 152, 255)));
		}
		if (loc.isWilderness())
		{
			tagsFlow.add(makeTagChip("Wilderness", new Color(74, 34, 34), WARN));
		}
		if (loc.isBossVariant())
		{
			tagsFlow.add(makeTagChip("Boss", new Color(70, 52, 28), AMBER));
		}
		if (tagsFlow.getComponentCount() > 0)
		{
			card.add(tagsFlow);
		}

		if (loc.getTeleportHint() != null && !loc.getTeleportHint().isEmpty())
		{
			card.add(Box.createVerticalStrut(3));
			card.add(makeWrappingText("Teleport: " + loc.getTeleportHint(), Color.LIGHT_GRAY));
		}
		if (loc.getNotes() != null && !loc.getNotes().isEmpty())
		{
			card.add(Box.createVerticalStrut(2));
			card.add(makeWrappingText(loc.getNotes(), TEXT_MUTED));
		}

		card.add(Box.createVerticalStrut(6));
		JPanel btnRow = new JPanel(new GridLayout(1, isRouted ? 2 : 1, 6, 0));
		btnRow.setOpaque(false);
		btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JButton routeBtn = makePillButton(
			isRouted ? "Routed" : "Route Here",
			isRouted ? new Color(34, 68, 46) : new Color(36, 56, 76),
			isRouted ? GOOD : SKY,
			4
		);
		routeBtn.addActionListener(e -> {
			plugin.routeToLocation(task, loc);
			showToast(config.routeWithShortestPath() && routeManager.isShortestPathAvailable()
				? "Shortest Path -> " + loc.getName()
				: "Pinned " + loc.getName() + " on map");
		});
		btnRow.add(routeBtn);

		if (isRouted)
		{
			JButton clearBtn = makePillButton("Clear", new Color(62, 34, 34), WARN, 4);
			clearBtn.addActionListener(e -> {
				plugin.clearRoute();
				showToast("Cleared route");
			});
			btnRow.add(clearBtn);
		}

		card.add(btnRow);
		return card;
	}

	private JPanel buildMasterRouteRow(SlayerMaster master, boolean isActiveMaster)
	{
		boolean isRouted = master.getLocation().equals(routeManager.getActiveTargetPoint());
		JPanel row = new JPanel(new BorderLayout(6, 0));
		row.setBackground(CARD_BG);
		row.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(isActiveMaster ? GOLD : BORDER_MUTED),
			new EmptyBorder(5, 7, 5, 7)
		));
		row.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setOpaque(false);

		JLabel name = new JLabel(master.getDisplayName());
		name.setFont(FontManager.getRunescapeSmallFont());
		name.setForeground(isActiveMaster ? GOLD : Color.WHITE);

		JLabel meta = new JLabel(master.getLocationName() + "  (" + master.getBasePoints() + " pts)");
		meta.setFont(FontManager.getRunescapeSmallFont());
		meta.setForeground(TEXT_MUTED);

		info.add(name);
		info.add(meta);

		JButton routeBtn = makePillButton(
			isRouted ? "Clear" : "Route",
			isRouted ? new Color(62, 34, 34) : CARD_ALT_BG,
			isRouted ? WARN : SKY,
			3
		);
		routeBtn.addActionListener(e -> {
			if (isRouted)
			{
				plugin.clearRoute();
				showToast("Cleared route");
			}
			else
			{
				plugin.routeToMaster(master);
				showToast("Routed to " + master.getDisplayName());
			}
		});

		row.add(info, BorderLayout.CENTER);
		row.add(routeBtn, BorderLayout.EAST);
		return row;
	}

	private void rebuildWeightsBody()
	{
		weightsBodyPanel.removeAll();
		SlayerMaster master = selectedCalcMaster != null ? selectedCalcMaster : SlayerMaster.DURADEL;
		CalculationResult calc = SlayerWeightCalculator.calculate(
			master,
			plugin.getBlockedTasks(master),
			plugin.getSkippedTasks(master)
		);

		weightsBodyPanel.add(buildWeightsSummaryCard(calc));
		weightsBodyPanel.add(Box.createVerticalStrut(6));

		String filter = weightsSearchField.getText() != null
			? weightsSearchField.getText().trim().toLowerCase(Locale.ROOT)
			: "";

		int shown = 0;
		for (TaskWeightRow row : calc.getRows())
		{
			if (!filter.isEmpty() && !matchesQuery(row.getTask(), filter))
			{
				continue;
			}
			weightsBodyPanel.add(buildWeightTaskRow(master, row));
			weightsBodyPanel.add(Box.createVerticalStrut(4));
			shown++;
		}

		if (shown == 0)
		{
			weightsBodyPanel.add(makeWrappingText("No tasks match that filter for " + master.getDisplayName() + ".", TEXT_MUTED));
		}

		weightsBodyPanel.revalidate();
		weightsBodyPanel.repaint();
	}

	private JPanel buildWeightsSummaryCard(CalculationResult calc)
	{
		SlayerMaster master = calc.getMaster();
		JPanel card = makeCardPanel(calc.isSustainable() ? new Color(50, 96, 66) : new Color(138, 52, 48));

		JPanel hdr = new JPanel(new BorderLayout(4, 0));
		hdr.setOpaque(false);
		hdr.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel title = new JLabel(master.getDisplayName());
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(GOLD);

		JButton resetBtn = makePillButton("Reset Plan", CARD_ALT_BG, TEXT_MUTED, 2);
		resetBtn.addActionListener(e -> {
			plugin.resetMasterPlan(master);
			showToast("Cleared blocks & skips for " + master.getDisplayName());
		});
		hdr.add(title, BorderLayout.WEST);
		hdr.add(resetBtn, BorderLayout.EAST);
		card.add(hdr);
		card.add(Box.createVerticalStrut(5));

		JPanel grid = new JPanel(new GridLayout(0, 2, 6, 3));
		grid.setOpaque(false);
		grid.setAlignmentX(Component.LEFT_ALIGNMENT);

		addMetaCell(grid, "Blocked Slots", calc.getBlockedCount() + " / " + SlayerWeightCalculator.MAX_BLOCK_SLOTS,
			calc.getBlockedCount() >= SlayerWeightCalculator.MAX_BLOCK_SLOTS ? AMBER : Color.WHITE);
		addMetaCell(grid, "Unblocked Wt", Integer.toString(calc.getTotalUnblockedWeight()), Color.WHITE);
		addMetaCell(grid, "Avg Pts / Task", String.format(Locale.US, "%.1f", calc.getAveragePointsPerTask()), GOLD);
		addMetaCell(grid, "Avg Skip Cost",
			Double.isFinite(calc.getAverageSkipCostPerCompletedTask())
				? String.format(Locale.US, "%.1f", calc.getAverageSkipCostPerCompletedTask())
				: "Inf",
			calc.getSkippedCount() > 0 ? AMBER : TEXT_MUTED);
		card.add(grid);
		card.add(Box.createVerticalStrut(5));

		JPanel netRow = new JPanel(new BorderLayout(6, 0));
		netRow.setOpaque(false);
		netRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		Color netColor = calc.isSustainable() ? GOOD : WARN;
		String leftNet;
		String rightNet;
		if (!Double.isFinite(calc.getNetPointsPerCompletedTask()))
		{
			leftNet = "Net: -Inf/task";
			rightNet = "100% Skip";
		}
		else
		{
			String sign = calc.getNetPointsPerCompletedTask() >= 0.0 ? "+" : "";
			leftNet = String.format(Locale.US, "Net: %s%.1f / task", sign, calc.getNetPointsPerCompletedTask());
			rightNet = calc.isSustainable() ? "Sustainable" : "Losing Pts";
		}

		JLabel netValLbl = new JLabel(leftNet);
		netValLbl.setFont(FontManager.getRunescapeBoldFont());
		netValLbl.setForeground(netColor);

		JLabel netStatusLbl = new JLabel(rightNet);
		netStatusLbl.setFont(FontManager.getRunescapeSmallFont());
		netStatusLbl.setForeground(netColor);

		netRow.add(netValLbl, BorderLayout.WEST);
		netRow.add(netStatusLbl, BorderLayout.EAST);
		card.add(netRow);

		return card;
	}

	private JPanel buildWeightTaskRow(SlayerMaster master, TaskWeightRow row)
	{
		SlayerTaskInfo task = row.getTask();
		Color leftAccent = row.isBlocked() ? WARN : (row.isSkipped() ? AMBER : BORDER_MUTED);

		JPanel card = new JPanel(new BorderLayout(4, 2));
		card.setBackground(CARD_BG);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(0, 3, 0, 0, leftAccent),
			new EmptyBorder(4, 6, 4, 6)
		));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setOpaque(false);
		info.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		info.setToolTipText("Click to inspect gear & spots for " + task.getDisplayName());
		info.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				plugin.selectTask(task.getId());
				switchTab(0, true);
			}
		});

		JLabel nameLbl = new JLabel(clip(task.getDisplayName(), 20));
		nameLbl.setFont(FontManager.getRunescapeSmallFont());
		nameLbl.setForeground(row.isBlocked() ? TEXT_MUTED : Color.WHITE);
		nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		String detail = row.isBlocked()
			? "Wt " + row.getWeight() + " - BLOCKED"
			: String.format(Locale.US, "Wt %d (%.1f%%) - %s", row.getWeight(), row.getChancePercent(), shortStrategy(task.getStrategyTag()));
		JLabel detailLbl = new JLabel(detail);
		detailLbl.setFont(FontManager.getRunescapeSmallFont());
		detailLbl.setForeground(row.isBlocked() ? WARN : (row.isSkipped() ? AMBER : TEXT_MUTED));
		detailLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		info.add(nameLbl);
		info.add(detailLbl);

		JPanel controls = new JPanel(new GridLayout(1, 2, 3, 0));
		controls.setOpaque(false);

		JButton blockBtn = makePillButton(
			"Blk",
			row.isBlocked() ? new Color(92, 36, 36) : CARD_ALT_BG,
			row.isBlocked() ? WARN : TEXT_MUTED,
			2
		);
		blockBtn.setToolTipText("Toggle Block (" + SlayerWeightCalculator.MAX_BLOCK_SLOTS + " slots max)");
		blockBtn.addActionListener(e -> {
			boolean ok = plugin.toggleBlockTask(master, task.getId());
			if (!ok)
			{
				showToast("Block list full (" + SlayerWeightCalculator.MAX_BLOCK_SLOTS + "/" + SlayerWeightCalculator.MAX_BLOCK_SLOTS + ")");
			}
		});

		JButton skipBtn = makePillButton(
			"Skp",
			row.isSkipped() ? new Color(84, 62, 26) : CARD_ALT_BG,
			row.isSkipped() ? AMBER : TEXT_MUTED,
			2
		);
		skipBtn.setToolTipText("Toggle Skip (30 pts)");
		skipBtn.addActionListener(e -> plugin.toggleSkipTask(master, task.getId()));

		controls.add(blockBtn);
		controls.add(skipBtn);

		card.add(info, BorderLayout.CENTER);
		card.add(controls, BorderLayout.EAST);
		return card;
	}

	private void showToast(String message)
	{
		toastLabel.setText(message);
		toastTimer.restart();
	}

	private void setScaledItemIcon(JLabel label, int itemId, int size)
	{
		AsyncBufferedImage img = itemManager.getImage(itemId);
		if (img == null)
		{
			return;
		}
		img.onLoaded(() -> {
			Image scaled = img.getScaledInstance(size, size, Image.SCALE_SMOOTH);
			SwingUtilities.invokeLater(() -> label.setIcon(new ImageIcon(scaled)));
		});
	}

	private static Color statusColor(RuleCheckResult check)
	{
		RuleStatus status = check.getStatus();
		if (status == RuleStatus.SATISFIED || status == RuleStatus.EXEMPT)
		{
			return GOOD;
		}
		if (status == RuleStatus.EQUIP_FROM_INVENTORY)
		{
			return AMBER;
		}
		if (status == RuleStatus.MISSING_IN_BANK)
		{
			return check.isMandatory() ? WARN : SKY;
		}
		return check.isMandatory() ? WARN : TEXT_MUTED;
	}

	private static String copyTermForRule(RequiredGearRule rule)
	{
		switch (rule)
		{
			case SLAYER_HELM_OR_FACEMASK:
				return "facemask";
			case SLAYER_HELM_OR_NOSEPEG:
				return "nose peg";
			case SLAYER_HELM_OR_EARMUFFS:
				return "earmuffs";
			case SLAYER_HELM_OR_SPINY:
				return "spiny helmet";
			case SLAYER_HELM_OR_GOGGLES:
				return "reinforced goggles";
			case SLAYER_HELM_BOOST:
				return "slayer helmet";
			case ROCK_HAMMER:
				return "rock hammer";
			case MIRROR_SHIELD:
				return "mirror shield";
			case LEAF_BLADED_OR_BROAD:
				return "leaf-bladed";
			case BOOTS_OF_STONE:
				return "boots of stone";
			case DRAGONFIRE_PROTECTION:
				return "antifire";
			case WYVERN_SHIELD:
				return "mind shield";
			case ANTIPOISON_OR_VENOM:
				return "anti-venom";
			case BLISTERWOOD_OR_IVANDIS:
				return "blisterwood flail";
			case WITCHWOOD_ICON:
				return "witchwood icon";
			case LIGHT_SOURCE:
				return "bullseye lantern";
			case LIT_BUG_LANTERN:
				return "bug lantern";
			case FUNGICIDE_SPRAY:
				return "fungicide spray";
			case BAG_OF_SALT:
				return "bag of salt";
			case ICE_COOLER:
				return "ice cooler";
			case INSULATED_BOOTS:
				return "insulated boots";
			case SLAYER_GLOVES:
				return "slayer gloves";
			case FISHING_EXPLOSIVE:
				return "fishing explosive";
			case SLAYER_BELL:
				return "slayer bell";
			case WATERSKIN:
				return "waterskin";
			case LOOTING_BAG:
				return "looting bag";
			default:
				return rule.getDisplayName();
		}
	}

	private static String shortMasterName(SlayerMaster master)
	{
		if (master == null)
		{
			return "--";
		}
		String dn = master.getDisplayName();
		int slash = dn.indexOf(" /");
		if (slash > 0)
		{
			return dn.substring(0, slash);
		}
		if (master == SlayerMaster.KONAR)
		{
			return "Konar";
		}
		return dn;
	}

	private static void copyToClipboard(String text)
	{
		if (text == null || text.isEmpty())
		{
			return;
		}
		try
		{
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
		}
		catch (IllegalStateException ignored)
		{
			// System clipboard can be temporarily unavailable on some platforms
		}
	}

	private static JScrollPane wrapScroll(JPanel body)
	{
		JPanel container = new ViewportWidthPanel();
		container.setLayout(new BorderLayout());
		container.setBackground(ColorScheme.DARK_GRAY_COLOR);
		body.setBorder(new EmptyBorder(2, 8, 10, 8));
		container.add(body, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(container);
		scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(null);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.getViewport().setBackground(ColorScheme.DARK_GRAY_COLOR);
		return scroll;
	}

	private static JPanel makeCardPanel(Color borderColor)
	{
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(CARD_BG);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(borderColor),
			new EmptyBorder(7, 8, 7, 8)
		));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);
		return card;
	}

	private static void addMetaCell(JPanel grid, String label, String value, Color valueColor)
	{
		JPanel cell = new JPanel();
		cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
		cell.setOpaque(false);

		JLabel k = new JLabel(label);
		k.setFont(FontManager.getRunescapeSmallFont());
		k.setForeground(TEXT_MUTED);

		JLabel v = new JLabel(clip(value, 18));
		v.setFont(FontManager.getRunescapeSmallFont());
		v.setForeground(valueColor);
		v.setToolTipText(value);

		cell.add(k);
		cell.add(v);
		grid.add(cell);
	}

	private static JTextArea makeWrappingText(String text, Color color)
	{
		JTextArea area = new JTextArea(text);
		area.setEditable(false);
		area.setFocusable(false);
		area.setOpaque(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setFont(FontManager.getRunescapeSmallFont());
		area.setForeground(color);
		area.setBorder(null);
		area.setAlignmentX(Component.LEFT_ALIGNMENT);
		return area;
	}

	private static JLabel makeTagChip(String text, Color bg, Color fg)
	{
		JLabel lbl = new JLabel(text);
		lbl.setFont(FontManager.getRunescapeSmallFont().deriveFont(Font.PLAIN, 11f));
		lbl.setOpaque(true);
		lbl.setBackground(bg);
		lbl.setForeground(fg);
		lbl.setBorder(new EmptyBorder(1, 5, 1, 5));
		return lbl;
	}

	private static JButton makePillButton(String text, Color bg, Color fg, int vPad)
	{
		JButton btn = new JButton(text);
		btn.setFont(FontManager.getRunescapeSmallFont());
		btn.setForeground(fg);
		btn.setBackground(bg);
		btn.setOpaque(true);
		btn.setFocusPainted(false);
		btn.setContentAreaFilled(true);
		btn.setHorizontalAlignment(SwingConstants.CENTER);
		btn.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER_MUTED),
			new EmptyBorder(vPad, 6, vPad, 6)
		));
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return btn;
	}

	private static void styleTextField(JTextField field, String tooltip)
	{
		field.setBackground(CARD_BG);
		field.setForeground(Color.WHITE);
		field.setCaretColor(Color.WHITE);
		field.setFont(FontManager.getRunescapeSmallFont());
		field.setToolTipText(tooltip);
		field.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER_MUTED),
			new EmptyBorder(3, 6, 3, 6)
		));
	}

	private static String shortStrategy(String tag)
	{
		if (tag == null || tag.isEmpty())
		{
			return "";
		}
		switch (tag)
		{
			case "Burst/Fast XP":
				return "Burst";
			case "Fast Points":
				return "Fast Pts";
			case "Boss Task":
				return "Boss";
			case "Skip/Block":
				return "Skip/Blk";
			default:
				return tag;
		}
	}

	private static String clip(String s, int maxLen)
	{
		if (s == null)
		{
			return "";
		}
		return s.length() > maxLen ? s.substring(0, maxLen - 2) + ".." : s;
	}

	private static final class PlaceholderTextField extends JTextField
	{
		private final String placeholder;

		PlaceholderTextField(String placeholder)
		{
			this.placeholder = placeholder;
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			super.paintComponent(g);
			if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty())
			{
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
				g2.setColor(TEXT_MUTED);
				g2.setFont(getFont());
				Insets ins = getInsets();
				FontMetrics fm = g2.getFontMetrics();
				int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
				g2.drawString(placeholder, ins.left + 1, y);
				g2.dispose();
			}
		}
	}

	private static final class SimpleDocListener implements DocumentListener
	{
		private final Runnable onChange;

		SimpleDocListener(Runnable onChange)
		{
			this.onChange = onChange;
		}

		@Override
		public void insertUpdate(DocumentEvent e)
		{
			onChange.run();
		}

		@Override
		public void removeUpdate(DocumentEvent e)
		{
			onChange.run();
		}

		@Override
		public void changedUpdate(DocumentEvent e)
		{
			onChange.run();
		}
	}

	private static final class ViewportWidthPanel extends JPanel implements Scrollable
	{
		ViewportWidthPanel()
		{
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setBackground(ColorScheme.DARK_GRAY_COLOR);
		}

		@Override
		public Dimension getPreferredScrollableViewportSize()
		{
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return 48;
		}

		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight()
		{
			return false;
		}
	}
}
