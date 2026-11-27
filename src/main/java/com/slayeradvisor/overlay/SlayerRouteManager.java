package com.slayeradvisor.overlay;

import com.slayeradvisor.SlayerAdvisorConfig;
import com.slayeradvisor.data.SlayerLocation;
import com.slayeradvisor.data.SlayerMaster;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.ui.overlay.worldmap.WorldMapPoint;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;
import net.runelite.client.util.ImageUtil;

@Slf4j
@Singleton
public class SlayerRouteManager
{
	private static final String SHORTEST_PATH_NAMESPACE = "shortestpath";
	private static final int ARRIVAL_CLEAR_TILES = 6;

	private final Client client;
	private final ClientThread clientThread;
	private final EventBus eventBus;
	private final PluginManager pluginManager;
	private final WorldMapPointManager worldMapPointManager;
	private final SlayerAdvisorConfig config;
	private final BufferedImage mapPinImage;

	@Getter
	@Nullable
	private volatile String activeTargetName;

	@Getter
	@Nullable
	private volatile WorldPoint activeTargetPoint;

	private WorldMapPoint mapPoint;
	private volatile boolean shortestPathActive;
	private boolean ownsHintArrow;

	@Inject
	public SlayerRouteManager(
		Client client,
		ClientThread clientThread,
		EventBus eventBus,
		PluginManager pluginManager,
		WorldMapPointManager worldMapPointManager,
		SlayerAdvisorConfig config)
	{
		this.client = client;
		this.clientThread = clientThread;
		this.eventBus = eventBus;
		this.pluginManager = pluginManager;
		this.worldMapPointManager = worldMapPointManager;
		this.config = config;
		this.mapPinImage = ImageUtil.loadImageResource(SlayerRouteManager.class, "/com/slayeradvisor/map_pin.png");
	}

	public boolean hasActiveRoute()
	{
		return activeTargetPoint != null;
	}

	public boolean isShortestPathAvailable()
	{
		if (pluginManager == null)
		{
			return false;
		}
		for (Plugin plugin : pluginManager.getPlugins())
		{
			if ("Shortest Path".equalsIgnoreCase(plugin.getName()) && pluginManager.isPluginEnabled(plugin))
			{
				return true;
			}
		}
		return false;
	}

	public void routeToLocation(String taskName, SlayerLocation location)
	{
		if (location == null || location.getCoordinates() == null)
		{
			clearRoute();
			return;
		}
		String label = taskName != null && !taskName.isEmpty()
			? taskName + " - " + location.getName()
			: location.getName();
		routeTo(label, location.getCoordinates());
	}

	public void routeToMaster(SlayerMaster master)
	{
		if (master == null || master.getLocation() == null)
		{
			clearRoute();
			return;
		}
		routeTo(master.getDisplayName() + " (" + master.getLocationName() + ")", master.getLocation());
	}

	public void routeTo(String targetName, WorldPoint target)
	{
		if (target == null)
		{
			clearRoute();
			return;
		}
		this.activeTargetName = targetName;
		this.activeTargetPoint = target;

		refreshMapPin();

		if (config.routeWithShortestPath())
		{
			dispatchShortestPath(target);
		}
		else
		{
			clearShortestPath();
		}
		updateHintArrowOnClientThread();
	}

	public void clearRoute()
	{
		this.activeTargetName = null;
		this.activeTargetPoint = null;
		clearMapPin();
		clearShortestPath();
		clearOwnedHintArrow();
	}

	public void onConfigUpdated()
	{
		if (activeTargetPoint == null)
		{
			return;
		}
		refreshMapPin();
		if (!config.showHintArrow())
		{
			clearOwnedHintArrow();
		}
		else
		{
			updateHintArrowOnClientThread();
		}
	}

	public void onGameTick()
	{
		WorldPoint target = activeTargetPoint;
		if (target == null || !config.showHintArrow() || client.getGameState() != GameState.LOGGED_IN)
		{
			if (ownsHintArrow)
			{
				clearHintArrowNow();
			}
			return;
		}

		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return;
		}

		WorldPoint playerLoc = player.getWorldLocation();
		if (playerLoc.getPlane() != target.getPlane())
		{
			if (ownsHintArrow)
			{
				clearHintArrowNow();
			}
			return;
		}

		if (playerLoc.distanceTo2D(target) <= ARRIVAL_CLEAR_TILES)
		{
			if (ownsHintArrow)
			{
				clearHintArrowNow();
			}
			return;
		}

		WorldView worldView = client.getTopLevelWorldView();
		LocalPoint local = worldView != null ? LocalPoint.fromWorld(worldView, target) : null;
		if (local != null && worldView.contains(local))
		{
			if (!ownsHintArrow || !target.equals(client.getHintArrowPoint()))
			{
				// Never overwrite a hint arrow owned by another plugin or quest
				if (!client.hasHintArrow() || ownsHintArrow)
				{
					client.setHintArrow(target);
					ownsHintArrow = true;
				}
			}
		}
		else if (ownsHintArrow)
		{
			clearHintArrowNow();
		}
	}

	public void shutDown()
	{
		clearRoute();
	}

	private void refreshMapPin()
	{
		clearMapPin();
		WorldPoint target = activeTargetPoint;
		if (target == null || !config.showWorldMapPin())
		{
			return;
		}
		String label = activeTargetName != null ? activeTargetName : "Slayer Destination";
		mapPoint = WorldMapPoint.builder()
			.worldPoint(target)
			.image(mapPinImage)
			.tooltip("Slayer Advisor: " + label)
			.name(label)
			.jumpOnClick(true)
			.snapToEdge(true)
			.build();
		worldMapPointManager.add(mapPoint);
	}

	private void clearMapPin()
	{
		if (mapPoint != null)
		{
			worldMapPointManager.remove(mapPoint);
			mapPoint = null;
		}
	}

	private void dispatchShortestPath(WorldPoint target)
	{
		clientThread.invokeLater(() -> {
			Map<String, Object> data = new HashMap<>();
			data.put("target", target);
			Player player = client.getLocalPlayer();
			if (player != null)
			{
				data.put("start", player.getWorldLocation());
			}
			eventBus.post(new PluginMessage(SHORTEST_PATH_NAMESPACE, "clear"));
			eventBus.post(new PluginMessage(SHORTEST_PATH_NAMESPACE, "path", data));
			shortestPathActive = true;
			log.debug("Posted Shortest Path route to {}", target);
		});
	}

	private void clearShortestPath()
	{
		if (!shortestPathActive)
		{
			return;
		}
		shortestPathActive = false;
		clientThread.invokeLater(() -> eventBus.post(new PluginMessage(SHORTEST_PATH_NAMESPACE, "clear")));
	}

	private void updateHintArrowOnClientThread()
	{
		clientThread.invokeLater(this::onGameTick);
	}

	private void clearOwnedHintArrow()
	{
		if (!ownsHintArrow)
		{
			return;
		}
		clientThread.invokeLater(this::clearHintArrowNow);
	}

	private void clearHintArrowNow()
	{
		if (ownsHintArrow)
		{
			client.clearHintArrow();
			ownsHintArrow = false;
		}
	}
}
