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
import com.google.gson.Gson;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.TreeSet;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.ProfileChanged;
import org.junit.Before;
import org.junit.Test;

/**
 * Connect is the one setting: what it turns on, and that an update to 0.6.0
 * leaves everyone else's choices alone. Runs the plugin on RuneLite's own
 * ConfigManager and event bus, with the profile kept in memory.
 */
public class FirstConnectTest
{
	private static final String GROUP = DreamChasersClanConfig.GROUP;
	/** The switches Connect turns on, and the two it never does. */
	private static final Set<String> CLAN_FEATURES = Set.of("postPbs", "postLoot", "liveCompetitionKc");
	/** Settings 0.5.8 had that 0.6.0 no longer does. */
	private static final String[] RETIRED = {"tilePacks", "clanSplash", "joinLive"};
	private static final String[] ALL = {"postPbs", "postLoot", "liveCompetitionKc", "shareRaidStats", "officerRosterSync"};

	private final EventBus bus = new EventBus();
	private ConfigManager manager;
	private DreamChasersClanConfig config;
	private DreamChasersClanPlugin plugin;

	@Before
	public void client() throws Exception
	{
		ScheduledExecutorService idle = (ScheduledExecutorService) Proxy.newProxyInstance(getClass().getClassLoader(),
			new Class<?>[]{ScheduledExecutorService.class}, (p, m, a) -> null);     // never saves
		Constructor<?> c = ConfigManager.class.getDeclaredConstructors()[0];
		c.setAccessible(true);
		Object[] args = new Object[c.getParameterCount()];
		for (int i = 0; i < args.length; i++)
		{
			Class<?> t = c.getParameterTypes()[i];
			args[i] = t == ScheduledExecutorService.class ? idle : t == EventBus.class ? bus : t == Gson.class ? new Gson() : null;
		}
		manager = (ConfigManager) c.newInstance(args);
		useProfile(newProfile());
		config = manager.getConfig(DreamChasersClanConfig.class);
	}

	private static Object newProfile() throws Exception
	{
		Constructor<?> c = Class.forName("net.runelite.client.config.ConfigData").getDeclaredConstructor(File.class);
		c.setAccessible(true);
		return c.newInstance(new File("build/no-such-profile.properties"));
	}

	private Object useProfile(Object data) throws Exception
	{
		Field f = ConfigManager.class.getDeclaredField("configProfile");
		f.setAccessible(true);
		Object before = f.get(manager);
		f.set(manager, data);
		return before;
	}

	/** What 0.5.8 left behind: RuneLite had stored every setting's default, and the member changed {@code changes}. */
	private void usedOn058(Map<String, String> changes)
	{
		for (String key : ALL)
		{
			manager.setConfiguration(GROUP, key, "false");
		}
		for (String key : RETIRED)
		{
			manager.setConfiguration(GROUP, key, "false");
		}
		manager.setConfiguration(GROUP, "connect", "false");
		manager.setConfiguration(GROUP, "showSidebar", "true");
		changes.forEach((k, v) -> manager.setConfiguration(GROUP, k, v));
	}

	/** The client starts with 0.6.0: RuneLite stores the missing defaults, starts the plugin, then sends it events. */
	private void start() throws Exception
	{
		if (plugin != null)
		{
			bus.unregister(plugin);
		}
		manager.setDefaultConfiguration(config, false);
		plugin = new DreamChasersClanPlugin();
		for (Object[] f : new Object[][]{{"config", config}, {"configManager", manager}})
		{
			Field field = DreamChasersClanPlugin.class.getDeclaredField((String) f[0]);
			field.setAccessible(true);
			field.set(plugin, f[1]);
		}
		plugin.settleFeatures();     // as startUp does
		bus.register(plugin);
	}

	private void connect(boolean on)
	{
		manager.setConfiguration(GROUP, "connect", on);
	}

	private Set<String> on()
	{
		Set<String> out = new TreeSet<>();
		for (String key : ALL)
		{
			if ("true".equals(manager.getConfiguration(GROUP, key)))
			{
				out.add(key);
			}
		}
		return out;
	}

	@Test
	public void aNewMemberGetsTheClanFeaturesFromConnect() throws Exception
	{
		start();
		assertFalse("Connect is off until ticked", config.connect());
		assertEquals("and so is everything else", Set.of(), on());
		connect(true);
		assertEquals("all but raid stats and the roster sync", CLAN_FEATURES, on());
	}

	@Test
	public void connectedWithAMixKeepsTheMix() throws Exception
	{
		usedOn058(Map.of("connect", "true", "siteToken", "t", "postPbs", "true", "tilePacks", "true", "shareRaidStats", "true"));
		start();
		Set<String> mix = Set.of("postPbs", "shareRaidStats");
		assertEquals(mix, on());
		start();
		assertEquals("a second start changes nothing", mix, on());
		connect(false);
		connect(true);
		assertEquals("nor does Connect off and on", mix, on());
	}

	@Test
	public void connectedWithNothingElseTouchedStaysOff() throws Exception
	{
		usedOn058(Map.of("connect", "true"));
		start();
		assertEquals(Set.of(), on());
		connect(false);
		start();
		connect(true);
		assertEquals("still theirs to switch on in the panel", Set.of(), on());
	}

	@Test
	public void neverConnectedOn058IsLikeNew() throws Exception
	{
		usedOn058(Map.of());
		start();
		assertEquals("the update itself turns nothing on", Set.of(), on());
		start();
		assertEquals(Set.of(), on());
		connect(true);
		assertEquals(CLAN_FEATURES, on());
	}

	@Test
	public void ownChoicesSurviveDisconnectingAndConnecting() throws Exception
	{
		start();
		connect(true);
		plugin.featureSwitched("postLoot", false);
		plugin.featureSwitched("shareRaidStats", true);
		Set<String> mine = on();
		assertEquals(Set.of("postPbs", "liveCompetitionKc", "shareRaidStats"), mine);
		connect(false);
		assertEquals("Connect off leaves the choices stored", mine, on());
		start();
		connect(true);
		assertEquals(mine, on());
	}

	@Test
	public void disconnectedOn058KeepsItsChoicesToo() throws Exception
	{
		for (Map<String, String> left : java.util.List.of(
			Map.of("postPbs", "true"),                       // a switch left on
			Map.of("tilePacks", "true"),                     // or one that is gone now
			Map.of("clanSplash", "true"),
			Map.of("joinLive", "true"),
			Map.of("siteToken", "t"),                        // still signed in, all off
			Map.of("enableAllSeen", "connect,postPbs"),      // pressed Not now on the card
			Map.of("pbBackfillSent", "2026-12-01|x|y")))     // posted once, since switched off
		{
			useProfile(newProfile());
			usedOn058(left);
			start();
			Set<String> before = on();
			connect(true);
			assertEquals(left.toString(), before, on());
		}
	}

	@Test
	public void switchingToAnOldProfileThatIsConnectedTurnsNothingOn() throws Exception
	{
		start();     // this profile: new, Connect off
		Object other = newProfile();
		Object mine = useProfile(other);
		bus.unregister(plugin);
		usedOn058(Map.of("connect", "true"));
		bus.register(plugin);
		// as switchProfile does: the new data is in place, then each difference, then ProfileChanged
		ConfigChanged e = new ConfigChanged();
		e.setGroup(GROUP);
		e.setKey("connect");
		e.setOldValue("false");
		e.setNewValue("true");
		bus.post(e);
		bus.post(new ProfileChanged());
		assertEquals(Set.of(), on());
		// and back: that one is still new
		useProfile(mine);
		bus.post(new ProfileChanged());
		connect(true);
		assertEquals(CLAN_FEATURES, on());
	}

	@Test
	public void tickedWhileThePluginWasOffStillCounts() throws Exception
	{
		start();
		bus.unregister(plugin);
		connect(true);
		assertEquals(Set.of(), on());
		start();
		assertEquals(CLAN_FEATURES, on());
	}

	@Test
	public void resetStartsOver() throws Exception
	{
		usedOn058(Map.of("connect", "true", "siteToken", "t", "postPbs", "true", "tilePacks", "true", "enableAllSeen", "connect"));
		start();
		manager.setDefaultConfiguration(config, true);     // the settings page's Reset
		plugin.resetConfiguration();
		assertFalse(config.connect());
		assertEquals(Set.of(), on());
		connect(true);
		assertEquals(CLAN_FEATURES, on());
	}

	@Test
	public void connectIsTheOnlySettingShown()
	{
		Set<String> shown = new TreeSet<>();
		for (Method m : DreamChasersClanConfig.class.getDeclaredMethods())
		{
			ConfigItem item = m.getAnnotation(ConfigItem.class);
			if (item != null && !item.hidden())
			{
				shown.add(item.keyName());
				assertEquals("This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
					item.warning());
			}
		}
		assertEquals(Set.of("connect"), shown);
		for (Field f : DreamChasersClanConfig.class.getDeclaredFields())
		{
			assertFalse(f.getName(), f.isAnnotationPresent(ConfigSection.class));
		}
		DreamChasersClanConfig defaults = new DreamChasersClanConfig()
		{
		};
		assertFalse(defaults.connect() || defaults.postPbs() || defaults.postLoot() || defaults.liveCompetitionKc()
			|| defaults.shareRaidStats() || defaults.officerRosterSync());
		assertTrue(defaults.featureSetup().isEmpty());
	}
}
