package com.slayeradvisor;

import com.slayeradvisor.data.SlayerLocation;
import com.slayeradvisor.data.SlayerMaster;
import com.slayeradvisor.data.SlayerTaskCatalog;
import com.slayeradvisor.data.SlayerTaskInfo;
import com.slayeradvisor.logic.SlayerWeightCalculator;
import com.slayeradvisor.logic.SlayerWeightCalculator.CalculationResult;
import com.slayeradvisor.logic.SlayerWeightCalculator.TaskWeightRow;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.Test;

import static org.junit.Assert.*;

public class SlayerCatalogAndWeightsTest
{
	@Test
	public void catalogIntegrityAcrossAllTasksAndMasters()
	{
		List<SlayerTaskInfo> all = SlayerTaskCatalog.all();
		assertTrue("Expected full OSRS catalog including bosses (>= 130 tasks)", all.size() >= 130);

		Set<String> seenIds = new HashSet<>();
		for (SlayerTaskInfo task : all)
		{
			assertNotNull(task.getId());
			assertFalse("Empty task id", task.getId().trim().isEmpty());
			assertTrue("Duplicate task id: " + task.getId(), seenIds.add(task.getId()));

			assertNotNull("Missing displayName for " + task.getId(), task.getDisplayName());
			assertTrue("Invalid icon item id for " + task.getId(), task.getIconItemId() > 0);
			assertTrue("Invalid Slayer level for " + task.getId(), task.getSlayerLevel() >= 1 && task.getSlayerLevel() <= 99);
			assertNotNull("Missing combat style for " + task.getId(), task.getCombatStyle());
			assertFalse("No locations for " + task.getId(), task.getLocations().isEmpty());

			for (SlayerLocation loc : task.getLocations())
			{
				assertNotNull("Null location in " + task.getId(), loc);
				assertNotNull("Null coordinates in " + task.getId() + " / " + loc.getName(), loc.getCoordinates());
				assertTrue("Invalid X coordinate in " + loc.getName(), loc.getCoordinates().getX() > 0);
				assertTrue("Invalid Y coordinate in " + loc.getName(), loc.getCoordinates().getY() > 0);
			}

			String wikiUrl = task.getWikiUrl();
			assertTrue("Bad wiki URL: " + wikiUrl, wikiUrl.startsWith("https://oldschool.runescape.wiki/w/"));
		}

		for (SlayerMaster master : SlayerMaster.values())
		{
			List<SlayerTaskInfo> masterTasks = SlayerTaskCatalog.tasksForMaster(master);
			assertTrue("Expected >= 15 tasks for master " + master.getDisplayName(), masterTasks.size() >= 15);
		}
	}

	@Test
	public void resolvesLiveTaskNamesAndAliases()
	{
		assertEquals("gargoyles", SlayerTaskCatalog.resolveByName("Gargoyles").getId());
		assertEquals("gargoyles", SlayerTaskCatalog.resolveByName("gargoyle").getId());
		assertEquals("abyssal-demons", SlayerTaskCatalog.resolveByName("Abyssal demons").getId());
		assertEquals("hydras", SlayerTaskCatalog.resolveByName("Hydras").getId());
		assertEquals("araxytes", SlayerTaskCatalog.resolveByName("Araxytes").getId());
		assertEquals("tzhaar", SlayerTaskCatalog.resolveByName("TzHaar").getId());
		assertEquals("boss-cerberus", SlayerTaskCatalog.resolveByName("Cerberus").getId());
		assertEquals("boss-vorkath", SlayerTaskCatalog.resolveByName("Vorkath").getId());
		assertEquals("boss-alchemical-hydra", SlayerTaskCatalog.resolveByName("Alchemical Hydra").getId());
		assertEquals("revenants", SlayerTaskCatalog.resolveByName("Revenants").getId());
		assertEquals("cave-horrors", SlayerTaskCatalog.resolveByName("Cave horrors").getId());
		assertEquals("fossil-island-wyverns", SlayerTaskCatalog.resolveByName("Fossil Island wyverns").getId());
		assertEquals("mutated-zygomites", SlayerTaskCatalog.resolveByName("Zygomites").getId());
		assertNull(SlayerTaskCatalog.resolveByName(""));
		assertNull(SlayerTaskCatalog.resolveByName(null));
	}

	@Test
	public void weightCalculatorProbabilitiesAndPointsSustainability()
	{
		CalculationResult baseDuradel = SlayerWeightCalculator.calculate(
			SlayerMaster.DURADEL,
			Collections.emptySet(),
			Collections.emptySet()
		);
		assertTrue(baseDuradel.getTotalUnblockedWeight() > 200);
		assertEquals(0, baseDuradel.getBlockedCount());
		assertEquals(0, baseDuradel.getSkippedCount());
		assertEquals(15 * 1.755, baseDuradel.getAveragePointsPerTask(), 0.001);
		assertEquals(0.0, baseDuradel.getAverageSkipCostPerCompletedTask(), 0.001);
		assertTrue(baseDuradel.isSustainable());

		double sumPct = 0.0;
		for (TaskWeightRow row : baseDuradel.getRows())
		{
			sumPct += row.getChancePercent();
		}
		assertEquals(100.0, sumPct, 0.01);

		Set<String> blocked = new HashSet<>(Arrays.asList("hellhounds", "black-demons", "greater-demons", "drakes", "wyrms", "spiritual-creatures"));
		Set<String> skipped = new HashSet<>(Arrays.asList("metal-dragons", "fire-giants", "trolls"));

		CalculationResult planned = SlayerWeightCalculator.calculate(SlayerMaster.DURADEL, blocked, skipped);
		assertEquals(6, planned.getBlockedCount());
		assertEquals(3, planned.getSkippedCount());
		assertTrue("Unblocked weight should drop after blocking", planned.getTotalUnblockedWeight() < baseDuradel.getTotalUnblockedWeight());
		assertTrue("Skip probability should be positive", planned.getSkipProbability() > 0.0);
		assertTrue("Modest skip list on Duradel should stay sustainable", planned.isSustainable());

		double sumPlannedPct = 0.0;
		for (TaskWeightRow row : planned.getRows())
		{
			if (row.isBlocked())
			{
				assertEquals(0.0, row.getChancePercent(), 0.0001);
			}
			sumPlannedPct += row.getChancePercent();
		}
		assertEquals(100.0, sumPlannedPct, 0.01);

		// Skipping nearly everything should flag unsustainable
		Set<String> skipAll = new HashSet<>();
		for (SlayerTaskInfo t : SlayerTaskCatalog.tasksForMaster(SlayerMaster.DURADEL))
		{
			skipAll.add(t.getId());
		}
		CalculationResult unsustainable = SlayerWeightCalculator.calculate(SlayerMaster.DURADEL, Collections.emptySet(), skipAll);
		assertFalse(unsustainable.isSustainable());

		// Turael gives 0 pts/task: 0 skips = sustainable (0.0 net), any skip = unsustainable
		CalculationResult turaelZero = SlayerWeightCalculator.calculate(SlayerMaster.TURAEL, Collections.emptySet(), Collections.emptySet());
		assertEquals(0.0, turaelZero.getAveragePointsPerTask(), 0.001);
		assertTrue(turaelZero.isSustainable());

		CalculationResult turaelSkip = SlayerWeightCalculator.calculate(SlayerMaster.TURAEL, Collections.emptySet(), Collections.singleton("banshees"));
		assertFalse(turaelSkip.isSustainable());
	}

	@Test
	public void iconsAreValidRgbaImagesWithinPluginHubLimits() throws Exception
	{
		BufferedImage rootIcon = ImageIO.read(new File("icon.png"));
		assertNotNull("Missing root icon.png", rootIcon);
		assertTrue("Root icon width <= 48", rootIcon.getWidth() <= 48);
		assertTrue("Root icon height <= 72", rootIcon.getHeight() <= 72);
		assertTrue("Root icon should have alpha channel", rootIcon.getColorModel().hasAlpha());

		BufferedImage sidebarIcon = ImageIO.read(getClass().getResourceAsStream("/com/slayeradvisor/icon.png"));
		assertNotNull("Missing sidebar icon resource", sidebarIcon);
		assertEquals(16, sidebarIcon.getWidth());
		assertEquals(16, sidebarIcon.getHeight());

		BufferedImage pinIcon = ImageIO.read(getClass().getResourceAsStream("/com/slayeradvisor/map_pin.png"));
		assertNotNull("Missing map pin resource", pinIcon);
		assertEquals(20, pinIcon.getWidth());
		assertEquals(20, pinIcon.getHeight());
	}
}
