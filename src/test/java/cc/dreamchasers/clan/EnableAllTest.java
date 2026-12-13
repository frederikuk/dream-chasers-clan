/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.junit.Test;

public class EnableAllTest
{
	private static final String OLD_SETTING = DreamChasersClanConfig.ENABLE_ALL_KEY;

	/** What the plugin does with the settings, in miniature: the stored values and the stored seen keys. */
	private static final class Member
	{
		final Map<String, Boolean> values = new HashMap<>();
		String seen = "";

		boolean on(String key)
		{
			return values.getOrDefault(key, false);
		}

		boolean offered()
		{
			if (EnableAll.allOn(this::on))
			{
				seen = EnableAll.seenAll();
			}
			return EnableAll.offered(this::on, EnableAll.parseSeen(seen));
		}

		/** The card's Enable button, as the plugin runs it. */
		void enable()
		{
			EnableAll.setAll(values::put, true);
			seen = EnableAll.seenAll();
		}

		/** The card's Not now. */
		void dismiss()
		{
			seen = EnableAll.seenAll();
		}
	}

	/** Pretends an update added a feature: every current key is seen except the new one, which is off. */
	private static Member afterUpdate(boolean newFeatureOn)
	{
		Member m = new Member();
		m.seen = String.join(",", EnableAll.keys().subList(0, EnableAll.keys().size() - 1));
		for (String k : EnableAll.keys().subList(0, EnableAll.keys().size() - 1))
		{
			m.values.put(k, false);
		}
		m.values.put(EnableAll.keys().get(EnableAll.keys().size() - 1), newFeatureOn);
		return m;
	}

	@Test
	public void flipsExactlyTheFeatureSettings()
	{
		Map<String, Boolean> config = new HashMap<>();
		EnableAll.setAll(config::put, true);
		assertEquals(new HashSet<>(Arrays.asList("connect", "postPbs", "postLoot", "liveCompetitionKc", "clanSplash", "tilePacks", "joinLive",
			"shareRaidStats")), config.keySet());
		assertTrue(EnableAll.allOn(k -> config.getOrDefault(k, false)));
		// never the token, the stream consent or the splash opt-in (set only by an upload)
		assertFalse(config.containsKey(DreamChasersClanConfig.TOKEN_KEY));
		assertFalse(config.containsKey(DreamChasersClanConfig.SPLASH_OPTED_IN_KEY));
		assertFalse(EnableAll.isFeatureKey(OLD_SETTING));
		assertFalse(EnableAll.isFeatureKey(DreamChasersClanConfig.ENABLE_ALL_SEEN_KEY));
	}

	@Test
	public void cardShowsOnANewInstall()
	{
		Member m = new Member();
		assertTrue(m.offered());
	}

	@Test
	public void cardHidesAfterEnable()
	{
		Member m = new Member();
		m.enable();
		assertTrue(EnableAll.allOn(m::on));
		assertFalse(m.offered());
	}

	@Test
	public void cardHidesAfterDismissAndStaysHiddenWhenFeaturesAreTurnedOffByHand()
	{
		Member m = new Member();
		m.dismiss();
		assertFalse(m.offered());
		assertTrue("dismissing turns nothing on", EnableAll.FEATURES.stream().noneMatch(f -> m.on(f.getKey())));
		m.values.put(DreamChasersClanConfig.PBS_KEY, true);
		m.values.put(DreamChasersClanConfig.PBS_KEY, false);
		assertFalse(m.offered());
	}

	@Test
	public void cardComesBackWhenAnUpdateAddsAFeatureThatIsOff()
	{
		Member m = afterUpdate(false);
		assertTrue(m.offered());
		m.dismiss();
		assertFalse("and is gone again once dismissed", m.offered());
	}

	@Test
	public void cardStaysHiddenWhenTheNewFeatureIsAlreadyOn()
	{
		assertFalse(afterUpdate(true).offered());
	}

	@Test
	public void allFeaturesOnCountsAsSeen()
	{
		Member m = new Member();
		EnableAll.setAll(m.values::put, true);
		assertFalse(m.offered());
		assertEquals(EnableAll.parseSeen(EnableAll.seenAll()), EnableAll.parseSeen(m.seen));
		// one turned off by hand later is not news
		m.values.put(DreamChasersClanConfig.LOOT_KEY, false);
		assertFalse(m.offered());
	}

	@Test
	public void enableTurnsEverythingOnEvenWhenTheOldSettingWasTicked()
	{
		Member m = afterUpdate(false);
		m.values.put(OLD_SETTING, true);     // stale: ticked before the new feature existed
		m.enable();
		assertTrue(EnableAll.FEATURES.stream().allMatch(f -> m.on(f.getKey())));
		assertFalse(m.offered());
	}

	@Test
	public void offLabelsListOnlyTheFeaturesThatAreOff()
	{
		Member m = new Member();
		assertEquals(Arrays.asList("Connect", "PBs", "Collection log", "Live KC and XP", "Splash", "Tile packs", "DRM Live", "Raid stats"),
			EnableAll.offLabels(m::on));
		m.values.put(DreamChasersClanConfig.PBS_KEY, true);
		m.values.put(DreamChasersClanConfig.LIVE_KEY, true);
		assertEquals(Arrays.asList("Connect", "Collection log", "Live KC and XP", "Splash", "Tile packs", "Raid stats"), EnableAll.offLabels(m::on));
		EnableAll.setAll(m.values::put, true);
		assertTrue(EnableAll.offLabels(m::on).isEmpty());
	}

	@Test
	public void seenKeysRoundTrip()
	{
		assertTrue(EnableAll.parseSeen("").isEmpty());
		assertTrue(EnableAll.parseSeen(null).isEmpty());
		assertEquals(new HashSet<>(EnableAll.keys()), EnableAll.parseSeen(EnableAll.seenAll()));
		assertEquals(new HashSet<>(Arrays.asList("a", "b")), EnableAll.parseSeen(" a, b ,,"));
	}

	@Test
	public void everyFeatureDefaultsToOff()
	{
		DreamChasersClanConfig defaults = new DreamChasersClanConfig()
		{
		};
		assertEquals("", defaults.enableAllSeen());
		assertFalse(defaults.connect());
		assertFalse(defaults.postPbs());
		assertFalse(defaults.postLoot());
		assertFalse(defaults.clanSplash());
		assertFalse(defaults.tilePacks());
		assertFalse(defaults.joinLive());
		assertFalse(defaults.shareRaidStats());
		assertFalse(defaults.liveCompetitionKc());
		assertEquals(8, EnableAll.FEATURES.size());
		assertTrue(EnableAll.isFeatureKey("postLoot"));
		assertFalse(EnableAll.isFeatureKey("showSidebar"));
	}

	/**
	 * Every on/off setting a member can see is switched by "Enable everything",
	 * except the sidebar button (not a server feature, on
	 * by default) and the officer roster sync (officers only, left alone on purpose). A new setting fails this until it is added to FEATURES.
	 */
	@Test
	public void everyVisibleSettingIsCovered()
	{
		java.util.Set<String> visible = new HashSet<>();
		for (java.lang.reflect.Method m : DreamChasersClanConfig.class.getDeclaredMethods())
		{
			net.runelite.client.config.ConfigItem item = m.getAnnotation(net.runelite.client.config.ConfigItem.class);
			if (item != null && !item.hidden() && m.getReturnType() == boolean.class)
			{
				visible.add(item.keyName());
			}
		}
		visible.remove("showSidebar");
		visible.remove("officerRosterSync");     // officers only; Enable everything leaves it alone on purpose
		java.util.Set<String> covered = new HashSet<>();
		EnableAll.FEATURES.forEach(f -> covered.add(f.getKey()));
		assertEquals(visible, covered);
	}
}
