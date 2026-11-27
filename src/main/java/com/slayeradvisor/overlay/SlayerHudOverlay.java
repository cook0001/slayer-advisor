package com.slayeradvisor.overlay;

import com.slayeradvisor.SlayerAdvisorConfig;
import com.slayeradvisor.SlayerAdvisorConfig.HudVisibility;
import com.slayeradvisor.SlayerAdvisorPlugin;
import com.slayeradvisor.logic.SlayerSessionStats;
import com.slayeradvisor.logic.TaskPrepEvaluator.RuleCheckResult;
import com.slayeradvisor.logic.TaskPrepEvaluator.TaskPrepReport;
import com.slayeradvisor.model.LiveSlayerState;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.Locale;
import javax.inject.Inject;
import net.runelite.api.MenuAction;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.OverlayMenuEntry;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

public class SlayerHudOverlay extends OverlayPanel
{
	private static final Color GOLD = new Color(240, 198, 92);
	private static final Color SKY = new Color(120, 200, 255);
	private static final Color GOOD = new Color(98, 214, 134);
	private static final Color WARN = new Color(238, 98, 88);
	private static final Color MUTED = new Color(185, 185, 185);
	private static final int MIN_PANEL_WIDTH = 156;
	private static final int HORIZONTAL_PADDING = 22;

	private final SlayerAdvisorPlugin plugin;
	private final SlayerAdvisorConfig config;
	private final SlayerRouteManager routeManager;

	@Inject
	public SlayerHudOverlay(
		SlayerAdvisorPlugin plugin,
		SlayerAdvisorConfig config,
		SlayerRouteManager routeManager)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		this.routeManager = routeManager;

		setPosition(OverlayPosition.TOP_LEFT);
		setPriority(Overlay.PRIORITY_HIGH);
		setLayer(OverlayLayer.ABOVE_WIDGETS);

		getMenuEntries().add(new OverlayMenuEntry(MenuAction.RUNELITE_OVERLAY_CONFIG, OverlayManager.OPTION_CONFIGURE, "Slayer Advisor"));
		getMenuEntries().add(new OverlayMenuEntry(MenuAction.RUNELITE_OVERLAY, "Reset Task Stats", "Slayer Advisor"));
		getMenuEntries().add(new OverlayMenuEntry(MenuAction.RUNELITE_OVERLAY, "Clear Route", "Slayer Advisor"));
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		HudVisibility visibility = config.hudVisibility();
		if (visibility == HudVisibility.HIDDEN)
		{
			return null;
		}

		LiveSlayerState state = plugin.getLiveState();
		if (!state.isLoggedIn())
		{
			return null;
		}
		if (visibility == HudVisibility.ON_TASK_ONLY && !state.hasActiveTask())
		{
			return null;
		}

		FontMetrics fm = graphics.getFontMetrics();
		int maxWidth = MIN_PANEL_WIDTH;

		String title = "Slayer Advisor";
		panelComponent.getChildren().add(TitleComponent.builder()
			.text(title)
			.color(GOLD)
			.build());
		maxWidth = Math.max(maxWidth, fm.stringWidth(title) + HORIZONTAL_PADDING);

		if (!state.hasActiveTask())
		{
			maxWidth = addRow(fm, maxWidth, "Task", "None", Color.WHITE, MUTED);
			maxWidth = addRow(fm, maxWidth, "Points", Integer.toString(state.getSlayerPoints()), Color.WHITE, GOLD);
		}
		else
		{
			String taskLabel = state.getActiveTaskDisplayName();
			maxWidth = addRow(fm, maxWidth, "Task", taskLabel, Color.WHITE, GOLD);

			if (state.getKonarArea() != null && !state.getKonarArea().isEmpty())
			{
				maxWidth = addRow(fm, maxWidth, "Area", state.getKonarArea(), Color.WHITE, SKY);
			}

			String remainingText = state.getInitialKills() > state.getRemainingKills()
				? state.getRemainingKills() + " / " + state.getInitialKills()
				: Integer.toString(state.getRemainingKills());
			maxWidth = addRow(fm, maxWidth, "Left", remainingText, Color.WHITE, Color.WHITE);

			TaskPrepReport report = plugin.getLiveTaskPrepReport();
			if (config.hudShowMissingGear() && report != null && report.getMandatoryMissingCount() > 0)
			{
				String missingSummary = summarizeMissingMandatory(report);
				maxWidth = addRow(fm, maxWidth, "Gear!", missingSummary, WARN, WARN);
			}

			if (config.hudShowRates())
			{
				SlayerSessionStats.Snapshot stats = plugin.getSessionStatsSnapshot();
				if (stats.getKillsCompleted() > 0 && stats.getKillsPerHour() > 0.0)
				{
					String rateText = Math.round(stats.getKillsPerHour()) + "/hr";
					if (stats.getEtaSeconds() > 0L)
					{
						rateText += " (" + formatDuration(stats.getEtaSeconds()) + ")";
					}
					maxWidth = addRow(fm, maxWidth, "Pace", rateText, Color.WHITE, GOOD);
				}
				if (stats.getXpPerHour() > 0.0)
				{
					maxWidth = addRow(fm, maxWidth, "Slayer XP", formatXpPerHour(stats.getXpPerHour()), Color.WHITE, SKY);
				}
				if (stats.getSuperiorsSpawned() > 0)
				{
					maxWidth = addRow(fm, maxWidth, "Superiors", Integer.toString(stats.getSuperiorsSpawned()), Color.WHITE, GOLD);
				}
			}
		}

		String routeName = routeManager.getActiveTargetName();
		if (routeName != null && !routeName.isEmpty())
		{
			String clipped = routeName.length() > 26 ? routeName.substring(0, 23) + "..." : routeName;
			maxWidth = addRow(fm, maxWidth, "Route", clipped, MUTED, GOOD);
		}

		panelComponent.setPreferredSize(new Dimension(maxWidth, 0));
		return super.render(graphics);
	}

	private int addRow(
		FontMetrics fm,
		int currentMaxWidth,
		String left,
		String right,
		Color leftColor,
		Color rightColor)
	{
		panelComponent.getChildren().add(LineComponent.builder()
			.left(left)
			.leftColor(leftColor)
			.right(right)
			.rightColor(rightColor)
			.build());
		int rowWidth = fm.stringWidth(left) + fm.stringWidth(right) + HORIZONTAL_PADDING + 12;
		return Math.max(currentMaxWidth, rowWidth);
	}

	private static String summarizeMissingMandatory(TaskPrepReport report)
	{
		int count = report.getMandatoryMissingCount();
		if (count == 1)
		{
			for (RuleCheckResult check : report.getRuleChecks())
			{
				if (check.isMandatory() && !check.isSatisfied())
				{
					String name = check.getRule().getDisplayName();
					return name.length() > 22 ? name.substring(0, 19) + "..." : name;
				}
			}
		}
		return count + " required missing";
	}

	public static String formatDuration(long totalSeconds)
	{
		if (totalSeconds < 60L)
		{
			return totalSeconds + "s";
		}
		long minutes = totalSeconds / 60L;
		if (minutes < 60L)
		{
			return minutes + "m";
		}
		long hours = minutes / 60L;
		long remMin = minutes % 60L;
		return hours + "h " + remMin + "m";
	}

	public static String formatXpPerHour(double xpPerHour)
	{
		if (xpPerHour >= 1_000_000.0)
		{
			return String.format(Locale.US, "%.2fM/hr", xpPerHour / 1_000_000.0);
		}
		if (xpPerHour >= 1_000.0)
		{
			return String.format(Locale.US, "%.1fk/hr", xpPerHour / 1_000.0);
		}
		return Math.round(xpPerHour) + "/hr";
	}
}
