package com.improvedoverheads;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.Point;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OverheadsTimerColorsTest
{
	@Test
	public void localTimersRenderTheirIndependentColorsAndKeepUnknownTimersHidden()
	{
		Client client = mock(Client.class);
		Player player = mock(Player.class);
		when(client.getLocalPlayer()).thenReturn(player);
		when(player.getCanvasImageLocation(any(), anyInt())).thenReturn(new Point(120, 180));
		OverheadsConfig config = mock(OverheadsConfig.class, CALLS_REAL_METHODS);
		when(config.regenDisplay()).thenReturn(OverheadsBarDisplay.BAR_ONLY);
		when(config.poisonTimerDisplay()).thenReturn(OverheadsBarDisplay.BAR_ONLY);
		when(config.indicatorStyle()).thenReturn(OverheadsHealthBarStyle.SOLID);
		when(config.indicatorScaleWithZoom()).thenReturn(false);
		when(config.indicatorRegenColor()).thenReturn(Color.MAGENTA);
		when(config.indicatorPoisonColor()).thenReturn(Color.CYAN);
		var regen = mock(net.runelite.client.plugins.regenmeter.RegenMeterPlugin.class);
		var plugins = mock(net.runelite.client.plugins.PluginManager.class);
		when(plugins.getPlugins()).thenReturn(java.util.Collections.singleton(regen));
		when(plugins.isPluginActive(regen)).thenReturn(true);
		when(regen.getHitpointsPercentage()).thenReturn(.5);
		when(client.getRealSkillLevel(net.runelite.api.Skill.HITPOINTS)).thenReturn(99);
		when(client.getBoostedSkillLevel(net.runelite.api.Skill.HITPOINTS)).thenReturn(50);
		when(client.getVarpValue(net.runelite.api.gameval.VarPlayerID.POISON)).thenReturn(10);
		OverheadsLocalTimers timers = new OverheadsLocalTimers(client, plugins,
				mock(net.runelite.client.game.ItemManager.class), config);
		timers.observeHit(net.runelite.api.HitsplatID.POISON);
		when(client.getTickCount()).thenReturn(15);
		timers.tick();
		var renderer = new OverheadsIndicators(client, config, null, timers);
		BufferedImage image = render(renderer, player);
		assertTrue(pixels(image, Color.MAGENTA) > 0);
		assertTrue(pixels(image, Color.CYAN) > 0);
		when(client.getBoostedSkillLevel(net.runelite.api.Skill.HITPOINTS)).thenReturn(99);
		timers.tick();
		image = render(renderer, player);
		assertEquals(0, pixels(image, Color.MAGENTA));
		assertTrue(pixels(image, Color.CYAN) > 0);
	}

	@Test
	public void timerColorsRoundTripWithTheirTransparencyInSavedSetups()
	{
		var from = new OverheadsSetupsTest.Fixture();
		from.values.put("indicatorRegenColor", new Color(20, 100, 230, 80));
		from.values.put("indicatorPoisonColor", new Color(250, 70, 10, 190));
		from.values.put("indicatorBackgroundColor", new Color(1, 2, 3, 4));
		from.values.put("indicatorTextColor", new Color(90, 80, 70, 60));
		var to = new OverheadsSetupsTest.Fixture();
		var preview = to.setups.preview(from.setups.exportCurrent("Timers", from.session), to.session);
		to.setups.apply(preview);
		for (String key : new String[] { "indicatorRegenColor", "indicatorPoisonColor", "indicatorBackgroundColor", "indicatorTextColor" })
			assertEquals(from.values.get(key), to.values.get(key));
	}

	private static BufferedImage render(OverheadsIndicators renderer, Player player)
	{
		BufferedImage image = new BufferedImage(240, 240, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		renderer.render(g, player, new Point(120, 120), null);
		g.dispose();
		return image;
	}

	private static int pixels(BufferedImage image, Color color)
	{
		int count = 0;
		for (int y = 0; y < image.getHeight(); y++)
			for (int x = 0; x < image.getWidth(); x++)
				if (image.getRGB(x, y) == color.getRGB())
					count++;
		return count;
	}
}
