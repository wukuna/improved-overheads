package com.improvedoverheads;

import net.runelite.api.Client;
import net.runelite.api.HitsplatID;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.game.NPCManager;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class NpcHealthEstimateTest
{
	@Test
	public void estimatesStayInTheObservedBarAndRecoverSmallMonstersExactly()
	{
		for (int scale : new int[] { 1, 30, 60, 100, 160 })
		{
			for (int maximum = 1; maximum <= 300; maximum++)
			{
				for (int hp = 0; hp <= maximum; hp++)
				{
					int ratio = ratio(hp, scale, maximum);
					int estimated = new NpcHealthEstimate().current(1, 1, ratio, scale, maximum);
					assertEquals(ratio, ratio(estimated, scale, maximum));
					if (maximum <= scale || hp == 0)
					{
						assertEquals(hp, estimated);
					}
				}
			}
		}
	}

	private static int ratio(int hp, int scale, int maximum)
	{
		return hp == 0 ? 0 : 1 + (scale - 1) * hp / maximum;
	}

	@Test
	public void damageAndHealingFollowTheShownNumberAcrossStaleFrames()
	{
		NpcHealthEstimate estimate = new NpcHealthEstimate();
		assertEquals(67, estimate.current(7, 5, 20, 30, 100));
		estimate.record(7, 5, -11);
		assertEquals(67, estimate.current(7, 5, 20, 30, 100));
		assertEquals(56, estimate.current(7, 6, 17, 30, 100));
		assertEquals(56, estimate.current(7, 6, 17, 30, 100));
		estimate.record(7, 6, 4);
		assertEquals(56, estimate.current(7, 6, 17, 30, 100));
		assertEquals(60, estimate.current(7, 7, 18, 30, 100));
		assertEquals(60, estimate.current(7, 7, 18, 30, 100));
	}

	@Test
	public void aSingleBarStepWithoutAHealDoesNotAssumeHalfABarOfRegeneration()
	{
		NpcHealthEstimate estimate = new NpcHealthEstimate();
		estimate.exact(9, 1, 17, 30, 100, 58);
		assertEquals(59, estimate.current(9, 2, 18, 30, 100));
		estimate.record(9, 2, -10);
		assertEquals(59, estimate.current(9, 2, 18, 30, 100));
		assertEquals(59, estimate.current(9, 3, 18, 30, 100));
		assertEquals(59, estimate.current(9, 4, 18, 30, 100));
	}

	@Test
	public void hitsBetweenFramesNarrowTheRangeWithoutCountingTwice()
	{
		NpcHealthEstimate estimate = new NpcHealthEstimate();
		assertEquals(100, estimate.current(7, 1, 30, 30, 100));
		estimate.record(7, 1, -1);
		assertEquals(99, estimate.current(7, 2, 29, 30, 100));
		estimate.record(7, 2, -1);
		estimate.record(7, 2, -1);
		assertEquals(97, estimate.current(7, 3, 29, 30, 100));
		assertEquals(97, estimate.current(7, 3, 29, 30, 100));
		estimate.record(7, 3, 5);
		assertEquals(100, estimate.current(7, 4, 30, 30, 100));
	}

	@Test
	public void aFirstHitCanExplainOneHpButCannotOverrideTheHealthBar()
	{
		NpcHealthEstimate estimate = new NpcHealthEstimate();
		estimate.record(7, 1, -99);
		assertEquals(1, estimate.current(7, 2, 1, 30, 100));
		estimate.record(7, 2, -1);
		assertEquals(50, estimate.current(7, 3, 15, 30, 100));
		assertEquals(0, estimate.current(7, 4, 0, 30, 100));
		assertEquals(-1, estimate.current(7, 5, 1, 30, 5));
	}

	@Test
	public void staleOrTransformedNpcsLosePendingDamage()
	{
		NpcHealthEstimate estimate = new NpcHealthEstimate();
		estimate.record(7, 1, -99);
		assertEquals(2, estimate.current(7, 4, 1, 30, 100));
		estimate.record(7, 4, -99);
		assertEquals(2, estimate.current(8, 5, 1, 30, 100));
		assertEquals(5, estimate.current(8, 5, 1, 30, 250));
		assertEquals(3, estimate.current(8, 5, 1, 60, 250));
	}

	@Test
	public void damageAndHealsArePerNpcEvenWithoutDamageTrails()
	{
		Client client = mock(Client.class);
		NPC first = mock(NPC.class);
		NPC second = mock(NPC.class);
		NPCManager manager = mock(NPCManager.class);
		when(manager.getHealth(0)).thenReturn(100);
		OverheadsConfig config = mock(OverheadsConfig.class);
		when(config.healthBarsEnabled()).thenReturn(true);
		when(config.npcHealthDisplay()).thenReturn(OverheadsBarDisplay.NUMBERS_ONLY);
		when(config.healthNumberFormat()).thenReturn(OverheadsNumberFormat.CURRENT);
		OverheadsHealthBarRenderer renderer = new OverheadsHealthBarRenderer(client, config, manager);
		renderer.recordDamage(first, HitsplatID.DAMAGE_OTHER, 97);
		renderer.recordDamage(first, HitsplatID.POISON, 2);
		assertEquals("1", renderer.healthText(first, 1, 30));
		assertEquals("2", renderer.healthText(second, 1, 30));
		renderer.recordDamage(first, HitsplatID.HEAL, 2);
		assertEquals("3", renderer.healthText(first, 1, 30));
		renderer.remove(first);
		assertEquals("2", renderer.healthText(first, 1, 30));
		renderer.recordDamage(first, HitsplatID.POISON, 1);
		renderer.clearCache();
		assertEquals("2", renderer.healthText(first, 1, 30));
	}

	@Test
	public void onlyTheMatchingCurrentBossUsesVisibleHudValues()
	{
		Client client = mock(Client.class);
		Player player = mock(Player.class);
		NPC boss = mock(NPC.class);
		NPC other = mock(NPC.class);
		NPCComposition type = mock(NPCComposition.class);
		when(client.getLocalPlayer()).thenReturn(player);
		when(player.getInteracting()).thenReturn(boss);
		when(boss.getComposition()).thenReturn(type);
		when(other.getComposition()).thenReturn(type);
		when(type.getId()).thenReturn(41);
		when(client.getVarpValue(VarPlayerID.HPBAR_HUD_NPC)).thenReturn(41);
		Widget widget = mock(Widget.class);
		when(client.getWidget(InterfaceID.HpbarHud.HP_BAR_TEXT)).thenReturn(widget);
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_HP)).thenReturn(761);
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_BASEHP)).thenReturn(1200);
		OverheadsConfig config = mock(OverheadsConfig.class);
		when(config.healthNumberFormat()).thenReturn(OverheadsNumberFormat.CURRENT_MAXIMUM);
		NPCManager manager = mock(NPCManager.class);
		when(manager.getHealth(0)).thenReturn(1000);
		OverheadsHealthBarRenderer renderer = new OverheadsHealthBarRenderer(client, config, manager);
		assertEquals("761/1200", renderer.healthText(boss, 19, 30));
		assertEquals("638/1000", renderer.healthText(other, 19, 30));
		assertEquals("0/1000", renderer.healthText(boss, 0, 30));
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_BOSS_DISABLED)).thenReturn(1);
		assertEquals("638/1000", renderer.healthText(boss, 19, 30));
		when(client.getVarbitValue(VarbitID.HPBAR_HUD_BOSS_DISABLED)).thenReturn(0);
		when(widget.isHidden()).thenReturn(true);
		assertEquals("638/1000", renderer.healthText(boss, 19, 30));
		when(widget.isHidden()).thenReturn(false);
		when(client.getVarpValue(VarPlayerID.HPBAR_HUD_NPC)).thenReturn(42);
		assertEquals("638/1000", renderer.healthText(boss, 19, 30));
	}
}
