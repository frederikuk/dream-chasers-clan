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
import cc.dreamchasers.clan.ui.DreamChasersPanel;
import java.awt.Component;
import java.awt.Container;
import java.time.Clock;
import java.time.ZoneOffset;
import javax.swing.AbstractButton;
import javax.swing.SwingUtilities;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.ProfileChanged;
import org.junit.Before;
import org.junit.Test;

/**
 * Connect is the one setting and turns on no posting; the panel asks a new
 * member once, and an update to 0.6.0 leaves everyone else's choices alone. Runs the plugin on RuneLite's own
 * ConfigManager and event bus, with the profile kept in memory.
 */
public class FirstConnectTest
{
	private static final String GROUP = DreamChasersClanConfig.GROUP;
	/** The switches the card's "Turn on" turns on; never the other two. */
	private static final Set<String> CLAN_FEATURES = Set.of("postPbs", "postLoot", "liveCompetitionKc");
	/** Settings 0.5.8 had that 0.6.0 no longer does. */
	private static final String[] RETIRED = {"tilePacks", "clanSplash", "joinLive"};
	private static final String[] ALL = {"postPbs", "postLoot", "liveCompetitionKc", "shareRaidStats", "officerRosterSync"};

	private final EventBus bus = new EventBus();
	private ConfigManager manager;
	private DreamChasersClanConfig config;
	private DreamChasersClanPlugin plugin;
	private DreamChasersPanel panel;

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
		System.setProperty("java.awt.headless", "true");
		SwingUtilities.invokeAndWait(() -> panel = new DreamChasersPanel(plugin, null, Clock.systemUTC(), ZoneOffset.UTC));
		panel.dispose();     // only its timer
		Field field = DreamChasersClanPlugin.class.getDeclaredField("panel");
		field.setAccessible(true);
		field.set(plugin, panel);
		plugin.settleFeatures();     // as startUp does, with the two below
		panel.setConnected(config.connect());
		panel.setSignedInAs(config.siteToken().isEmpty() ? null : "Tester");
		bus.register(plugin);
	}

	private void signIn()
	{
		manager.setConfiguration(GROUP, "siteToken", "t");
		panel.setSignedInAs("Tester");
	}

	/** The card's button when the card is on show, else null. */
	private AbstractButton cardButton(String label) throws Exception
	{
		AbstractButton[] out = new AbstractButton[1];
		SwingUtilities.invokeAndWait(() -> out[0] = button(panel, label));
		return out[0];
	}

	private static AbstractButton button(Container in, String label)
	{
		for (Component c : in.getComponents())
		{
			if (c.isVisible() && c instanceof AbstractButton && label.equals(((AbstractButton) c).getText()))
			{
				return (AbstractButton) c;
			}
			AbstractButton b = c.isVisible() && c instanceof Container ? button((Container) c, label) : null;
			if (b != null)
			{
				return b;
			}
		}
		return null;
	}

	private boolean cardShows() throws Exception
	{
		assertEquals("both buttons or neither", cardButton("Turn on") == null, cardButton("Not now") == null);
		return cardButton("Turn on") != null;
	}

	private void press(String label) throws Exception
	{
		AbstractButton b = cardButton(label);
		SwingUtilities.invokeAndWait(b::doClick);
	}

	private void assertTheCardNeverReturns(Set<String> switches) throws Exception
	{
		assertFalse(cardShows());
		connect(false);
		connect(true);
		assertFalse(cardShows());
		panel.setSignedInAs(null);
		panel.setSignedInAs("Tester");
		assertFalse(cardShows());
		bus.post(new ProfileChanged());
		assertFalse(cardShows());
		start();
		assertFalse(cardShows());
		assertEquals(switches, on());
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
	public void connectTurnsOnNothingAndTurnOnExactlyThree() throws Exception
	{
		start();
		assertFalse("Connect is off until ticked", config.connect());
		assertEquals("and so is everything else", Set.of(), on());
		connect(true);
		assertEquals(Set.of(), on());
		assertFalse("not asked before signing in", cardShows());
		signIn();
		assertTrue(cardShows());
		assertEquals(Set.of(), on());
		assertFalse("nothing is sent while it waits", plugin.liveKcOn() || plugin.clogOn() || plugin.backfillOn());
		start();
		assertTrue("still asked after a restart", cardShows());
		press("Turn on");
		assertEquals("all but raid stats and the roster sync", CLAN_FEATURES, on());
		assertTrue(plugin.liveKcOn() && plugin.clogOn() && plugin.backfillOn());
		assertTheCardNeverReturns(CLAN_FEATURES);
	}

	@Test
	public void notNowTurnsOnNothing() throws Exception
	{
		start();
		connect(true);
		signIn();
		press("Not now");
		assertEquals(Set.of(), on());
		assertTheCardNeverReturns(Set.of());
		plugin.featureSwitched("postPbs", true);
		assertEquals("the switches still work", Set.of("postPbs"), on());
	}

	@Test
	public void switchingOneOnByHandClosesTheCardForGood() throws Exception
	{
		for (String key : CLAN_FEATURES)
		{
			useProfile(newProfile());
			start();
			connect(true);
			signIn();
			plugin.featureSwitched("shareRaidStats", true);
			plugin.featureSwitched("officerRosterSync", true);
			assertTrue("raid stats and the roster sync are not the question", cardShows());
			plugin.featureSwitched("shareRaidStats", false);
			plugin.featureSwitched("officerRosterSync", false);
			assertTrue(cardShows());
			Component cog = switchBox(panel, "settings:" + ("liveCompetitionKc".equals(key) ? "competition" : "halloffame"));
			SwingUtilities.invokeAndWait(((AbstractButton) cog)::doClick);
			Component box = switchBox(panel, "switch:" + key);
			SwingUtilities.invokeAndWait(((AbstractButton) box)::doClick);
			assertEquals("only that one", Set.of(key), on());
			assertTheCardNeverReturns(Set.of(key));
			plugin.featureSwitched(key, false);
			assertTheCardNeverReturns(Set.of());
		}
	}

	private static Component switchBox(Container in, String name)
	{
		for (Component c : in.getComponents())
		{
			Component found = name.equals(c.getName()) ? c : c instanceof Container ? switchBox((Container) c, name) : null;
			if (found != null)
			{
				return found;
			}
		}
		return null;
	}

	@Test
	public void oneSwitchedOnWhileThePluginWasOffClosesTheCardToo() throws Exception
	{
		for (String key : CLAN_FEATURES)
		{
			useProfile(newProfile());
			start();
			connect(true);
			signIn();
			assertTrue(cardShows());
			bus.unregister(plugin);
			manager.setConfiguration(GROUP, key, true);
			start();
			assertTheCardNeverReturns(Set.of(key));
		}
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
		assertFalse("and never asked", cardShows());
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
		signIn();
		assertEquals("still theirs to switch on in the panel", Set.of(), on());
		assertFalse(cardShows());
	}

	@Test
	public void neverConnectedOn058IsLikeNew() throws Exception
	{
		usedOn058(Map.of());
		start();
		assertEquals("the update itself turns nothing on", Set.of(), on());
		start();
		connect(true);
		signIn();
		assertEquals(Set.of(), on());
		assertTrue(cardShows());
	}

	@Test
	public void ownChoicesSurviveDisconnectingAndConnecting() throws Exception
	{
		start();
		connect(true);
		signIn();
		press("Turn on");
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
			signIn();
			assertEquals(left.toString(), before, on());
			assertFalse(left.toString(), cardShows());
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
		panel.setSignedInAs("Tester");
		assertEquals(Set.of(), on());
		assertFalse(cardShows());
		// and back: that one is still new
		useProfile(mine);
		bus.post(new ProfileChanged());
		connect(true);
		assertEquals(Set.of(), on());
		assertTrue(cardShows());
	}

	@Test
	public void tickedWhileThePluginWasOffStillCounts() throws Exception
	{
		start();
		bus.unregister(plugin);
		connect(true);
		start();
		signIn();
		assertEquals(Set.of(), on());
		assertTrue(cardShows());
	}

	@Test
	public void resetStartsOver() throws Exception
	{
		usedOn058(Map.of("connect", "true", "siteToken", "t", "postPbs", "true", "tilePacks", "true", "enableAllSeen", "connect"));
		start();
		manager.setDefaultConfiguration(config, true);     // the settings page's Reset
		plugin.resetConfiguration();
		assertFalse(config.connect());
		connect(true);
		signIn();
		assertEquals(Set.of(), on());
		assertTrue(cardShows());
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
