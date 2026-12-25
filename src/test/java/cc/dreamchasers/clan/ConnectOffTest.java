/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import cc.dreamchasers.clan.api.DrmApiClient;
import cc.dreamchasers.clan.api.Endpoint;
import cc.dreamchasers.clan.api.FakeHttp;
import cc.dreamchasers.clan.api.LinkStartResponse;
import cc.dreamchasers.clan.api.SubmitResponse;
import cc.dreamchasers.clan.raid.RaidStats;
import cc.dreamchasers.clan.ui.DreamChasersPanel;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import org.junit.Test;

/** Connect off: nothing is sent or fetched, whatever the switches say. */
public class ConnectOffTest
{
	private volatile boolean connected;
	private final FakeHttp http = new FakeHttp();
	private final DrmApiClient api = new DrmApiClient(http.client, new Gson(), "https://dream-chasers.cc/api/v1", "UA",
		() -> "drm_pt_x", () -> connected, new FakeHttp.MutableClock(Instant.parse("2026-12-25T12:00:00Z")));

	/** Every request the site client can make; each is answered (or fails) through {@code answered}. */
	private List<Runnable> everyRequest(AtomicInteger answered)
	{
		LinkStartResponse start = new Gson().fromJson("{\"request\":\"r\",\"pollKey\":\"k\",\"url\":\"/join\"}", LinkStartResponse.class);
		List<Runnable> all = new ArrayList<>();
		for (Endpoint<?> e : new Endpoint<?>[]{Endpoint.COMPETITION, Endpoint.HALL_OF_FAME, Endpoint.LINKS, Endpoint.EVENTS,
			Endpoint.ME, Endpoint.LIVE, Endpoint.FEATURED, Endpoint.MODEL, Endpoint.TILES})
		{
			all.add(() -> api.fetch(e, true, r -> answered.incrementAndGet()));
		}
		for (String path : new String[]{"pbs", "pbs/batch", "loots", "clanclog", "unlock", "kc", "xp", "logout", "raid", "roster",
			"live/consent", "live/join", "live/leave", "live/withdraw"})
		{
			all.add(() -> api.postAuthed("/plugin/" + path, new JsonObject(), SubmitResponse.class, r -> answered.incrementAndGet()));
		}
		all.add(() -> api.uploadModel("o x", r -> answered.incrementAndGet()));
		all.add(() -> api.deleteModel(r -> answered.incrementAndGet()));
		all.add(() -> api.fetchImage("https://dream-chasers.cc/s/v.png", i -> answered.incrementAndGet()));
		all.add(() -> api.joinPeek("ABCD-2345", r -> answered.incrementAndGet()));
		all.add(() -> api.joinAttest("ABCD-2345", "Tester", "d", "DRM Chasers", "0", r -> answered.incrementAndGet()));
		all.add(() -> api.joinStart("Tester", "d", "DRM Chasers", "0", r -> answered.incrementAndGet()));
		all.add(() -> api.joinPoll(start, r -> answered.incrementAndGet()));
		all.add(() -> api.joinCancel(start, r -> answered.incrementAndGet()));
		all.add(() ->
		{
			api.unlink();     // has no callback
			answered.incrementAndGet();
		});
		return all;
	}

	private static void settle(AtomicInteger counted, int n) throws InterruptedException
	{
		for (int i = 0; i < 250 && counted.get() < n; i++)
		{
			Thread.sleep(20);
		}
		Thread.sleep(50);
	}

	@Test
	public void theSiteClientSendsNothingWhileConnectIsOff() throws Exception
	{
		AtomicInteger answered = new AtomicInteger();
		List<Runnable> all = everyRequest(answered);
		all.forEach(Runnable::run);
		settle(answered, all.size());
		assertEquals("every caller still hears back", all.size(), answered.get());
		assertEquals("nothing went out", 0, http.requests.size());

		// the same calls all go once Connect is on, with no back-off left over from being off
		connected = true;
		for (int i = 0; i < all.size(); i++)
		{
			http.reply(404, "{}", null);     // a network failure would back off a second request to the same path
		}
		answered.set(0);
		all.forEach(Runnable::run);
		settle(answered, all.size());
		assertEquals(all.size(), answered.get());
		for (int i = 0; i < 250 && http.requests.size() < all.size(); i++)
		{
			Thread.sleep(20);     // unlink has no callback to wait for
		}
		assertEquals(all.size(), http.requests.size());
	}

	/** Connect off, every switch on, and signed in: the stored settings of a member who only unticked Connect. */
	private final DreamChasersClanConfig everythingElseOn = new DreamChasersClanConfig()
	{
		@Override
		public boolean connect()
		{
			return connected;
		}

		@Override
		public boolean postPbs()
		{
			return true;
		}

		@Override
		public boolean postLoot()
		{
			return true;
		}

		@Override
		public boolean liveCompetitionKc()
		{
			return true;
		}

		@Override
		public boolean shareRaidStats()
		{
			return true;
		}

		@Override
		public boolean officerRosterSync()
		{
			return true;
		}

		@Override
		public boolean splashOptedIn()
		{
			return true;
		}

		@Override
		public String siteToken()
		{
			return "drm_pt_x";
		}
	};

	private static void set(DreamChasersClanPlugin plugin, String field, Object value) throws Exception
	{
		Field f = DreamChasersClanPlugin.class.getDeclaredField(field);
		f.setAccessible(true);
		f.set(plugin, value);
	}

	@Test
	public void thePluginAsksForNothingWhileConnectIsOff() throws Exception
	{
		System.setProperty("java.awt.headless", "true");
		ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
		AtomicInteger asked = new AtomicInteger();
		// counts what the plugin asks of the client, before the client's own check
		DrmApiClient counting = new DrmApiClient(http.client, new Gson(), "https://dream-chasers.cc/api/v1", "UA",
			() -> "drm_pt_x", () ->
		{
			asked.incrementAndGet();
			return true;
		}, Clock.fixed(Instant.parse("2026-12-25T12:00:00Z"), ZoneOffset.UTC));
		DreamChasersClanPlugin plugin = new DreamChasersClanPlugin()
		{
			@Override
			void withRsn(Consumer<String> then)
			{
				then.accept("Tester");
			}

			@Override
			OwnClan.Reading ownClanReading()
			{
				return new OwnClan.Reading(OwnClan.State.IN_CLAN, "DRM Chasers", "Tester", "d");
			}

			@Override
			boolean loggedIn()
			{
				return true;
			}

			@Override
			boolean mainGameWorld()
			{
				return true;
			}

			@Override
			boolean isSignedIn()
			{
				return false;     // so a due sign-in would start
			}
		};
		DreamChasersPanel[] panel = new DreamChasersPanel[1];
		SwingUtilities.invokeAndWait(() -> panel[0] = new DreamChasersPanel(plugin, null, Clock.systemUTC(), ZoneOffset.UTC));
		OwnClan.Reading mine = new OwnClan.Reading(OwnClan.State.IN_CLAN, "DRM Chasers", "Tester", "d");
		set(plugin, "config", everythingElseOn);
		set(plugin, "api", counting);
		set(plugin, "panel", panel[0]);
		set(plugin, "executor", executor);
		set(plugin, "roster", new RosterSync());
		set(plugin, "raidStats", new RaidStats());
		set(plugin, "joinFlow", new JoinFlow(counting, () -> mine, "0"));
		set(plugin, "verifyFlow", new VerifyFlow(counting, executor, Clock.systemUTC(), url -> true, () -> mine, "0"));
		set(plugin, "liveConsented", true);
		set(plugin, "liveOnStream", true);
		set(plugin, "signInDue", true);

		plugin.refresh(true);                 // competition, Hall of Fame, links, me, events, live, splash, tiles
		plugin.onRealLogin();                 // the big-drop threshold, and old PBs due
		plugin.backfillTick();
		plugin.liveAccountTick();
		plugin.liveXpTick();
		plugin.liveLogout();
		plugin.signInTick();
		plugin.clanClogBroadcast("Vorki received a new collection log item: Twisted bow (1/1568)", "Tester", executor);
		plugin.verifyStart();
		plugin.verifyPeek("ABCD-2345");
		plugin.verifyConfirm();
		plugin.liveAgree("v");
		plugin.liveJoin();
		plugin.liveLeave();
		plugin.liveWithdraw();
		plugin.featureMe();
		plugin.removeMe();
		executor.shutdown();
		assertTrue(executor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS));
		assertEquals("not one request asked for", 0, asked.get());
		assertEquals(0, http.requests.size());
		assertTrue(!plugin.liveKcOn() && !plugin.clogOn() && !plugin.backfillOn());

		// the same member with Connect back on: the refresh goes out
		connected = true;
		plugin.refresh(true);
		for (int i = 0; i < 250 && http.requests.isEmpty(); i++)
		{
			Thread.sleep(20);
		}
		assertTrue(http.requests.size() > 0);
		SwingUtilities.invokeAndWait(panel[0]::dispose);
	}
}
