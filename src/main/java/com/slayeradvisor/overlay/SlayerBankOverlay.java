package com.slayeradvisor.overlay;

import com.slayeradvisor.SlayerAdvisorConfig;
import com.slayeradvisor.SlayerAdvisorPlugin;
import com.slayeradvisor.logic.TaskPrepEvaluator.BankHighlightHint;
import com.slayeradvisor.logic.TaskPrepEvaluator.TaskPrepReport;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

public class SlayerBankOverlay extends WidgetItemOverlay
{
	private final SlayerAdvisorPlugin plugin;
	private final SlayerAdvisorConfig config;
	private final ItemManager itemManager;

	private Color cachedReqBorder;
	private Color cachedReqFill;
	private Color cachedLoadoutBorder;
	private Color cachedLoadoutFill;

	@Inject
	public SlayerBankOverlay(
		SlayerAdvisorPlugin plugin,
		SlayerAdvisorConfig config,
		ItemManager itemManager)
	{
		this.plugin = plugin;
		this.config = config;
		this.itemManager = itemManager;
		showOnBank();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
	{
		if (widgetItem == null || widgetItem.getQuantity() <= 0)
		{
			return;
		}
		if (!config.highlightRequiredGear() && !config.highlightSavedLoadout())
		{
			return;
		}

		TaskPrepReport report = plugin.getActivePrepReport();
		if (report == null)
		{
			return;
		}

		int canonicalId = itemManager.canonicalize(itemId);
		BankHighlightHint hint = null;
		boolean isRequiredHighlight = false;

		if (config.highlightRequiredGear())
		{
			hint = report.getRequiredRuleHighlights().get(canonicalId);
			if (hint != null)
			{
				isRequiredHighlight = true;
			}
		}

		if (hint == null && config.highlightSavedLoadout())
		{
			hint = report.getLoadoutHighlights().get(canonicalId);
		}

		if (hint == null)
		{
			return;
		}

		Rectangle bounds = widgetItem.getCanvasBounds();
		if (bounds == null || bounds.width <= 0 || bounds.height <= 0)
		{
			return;
		}

		Color borderColor;
		Color fillColor;
		if (isRequiredHighlight)
		{
			borderColor = config.requiredGearColor();
			if (!borderColor.equals(cachedReqBorder))
			{
				cachedReqBorder = borderColor;
				cachedReqFill = new Color(borderColor.getRed(), borderColor.getGreen(), borderColor.getBlue(), 48);
			}
			fillColor = cachedReqFill;
		}
		else
		{
			borderColor = config.savedLoadoutColor();
			if (!borderColor.equals(cachedLoadoutBorder))
			{
				cachedLoadoutBorder = borderColor;
				cachedLoadoutFill = new Color(borderColor.getRed(), borderColor.getGreen(), borderColor.getBlue(), 42);
			}
			fillColor = cachedLoadoutFill;
		}

		graphics.setColor(fillColor);
		graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);

		graphics.setColor(borderColor);
		graphics.drawRect(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1);

		String badge = isRequiredHighlight
			? (hint.isMandatory() ? "REQ" : "OPT")
			: formatMissingBadge(hint.getMissingQuantity());

		graphics.setFont(FontManager.getRunescapeSmallFont());
		FontMetrics fm = graphics.getFontMetrics();
		int textWidth = fm.stringWidth(badge);
		int tx = bounds.x + Math.max(1, bounds.width - textWidth - 2);
		int ty = bounds.y + bounds.height - 2;

		graphics.setColor(Color.BLACK);
		graphics.drawString(badge, tx + 1, ty + 1);
		graphics.setColor(borderColor);
		graphics.drawString(badge, tx, ty);
	}

	private static String formatMissingBadge(int qty)
	{
		if (qty >= 10000)
		{
			return "-" + (qty / 1000) + "k";
		}
		return "-" + qty;
	}
}
