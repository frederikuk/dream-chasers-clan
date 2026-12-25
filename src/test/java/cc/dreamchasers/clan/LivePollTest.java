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
import cc.dreamchasers.clan.api.DrmApiClient;
import cc.dreamchasers.clan.api.FakeHttp;
import cc.dreamchasers.clan.ui.DreamChasersPanel;
import com.google.gson.Gson;
import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** How often {@code GET /plugin/live} goes out: folded, unfolded, with a show open, and on the stream. */
public class LivePollTest
{
	private static final String OFF = "{\"consented\":true,\"status\":{\"show\":\"off\",\"slotsFree\":0}}";
	private static final String OPEN = "{\"consented\":true,\"status\":{\"show\":\"open\",\"slotsFree\":2}}";
	private static final String WITHDRAWN = "{\"consented\":false,\"status\":{\"show\":\"open\",\"slotsFree\":2}}";
	private static final int HOUR = 120;     // 30 s ticks

	private final FakeHttp http = new FakeHttp();
	private final FakeHttp.MutableClock clock = new FakeHttp.MutableClock(Instant.parse("2026-12-25T12:00:00Z"));
	private volatile boolean connected = true;
	private volatile boolean showing = true;
	private int ticks;
	private DreamChasersClanPlugin plugin;
	private DreamChasersPanel panel;

	@Before
	public void start() throws Exception
	{
		System.setProperty("java.awt.headless", "true");
		plugin = new DreamChasersClanPlugin()
		{
			@Override
			Instant liveNow()
			{
				return clock.instant();
			}

			@Override
			void withRsn(Consumer<String> then)
			{
				then.accept("Tester");
			}
		};
		SwingUtilities.invokeAndWait(() -> panel = new DreamChasersPanel(plugin, null, Clock.systemUTC(), ZoneOffset.UTC)
		{
			@Override
			public boolean isShowing()
			{
				return showing;
			}
		});
		set("config", new DreamChasersClanConfig()
		{
			@Override
			public boolean connect()
			{
				return connected;
			}

			@Override
			public String siteToken()
			{
				return "drm_pt_x";
			}
		});
		set("api", new DrmApiClient(http.client, new Gson(), "https://dream-chasers.cc/api/v1", "UA", () -> "drm_pt_x", () -> connected, clock));
		set("panel", panel);
		panel.setConnected(true);
		panel.setSignedInAs("Tester");
		flush();
	}

	@After
	public void stop() throws Exception
	{
		SwingUtilities.invokeAndWait(panel::dispose);
	}

	private void set(String field, Object value) throws Exception
	{
		Field f = DreamChasersClanPlugin.class.getDeclaredField(field);
		f.setAccessible(true);
		f.set(plugin, value);
	}

	private boolean onStream() throws Exception
	{
		Field f = DreamChasersClanPlugin.class.getDeclaredField("liveOnStream");
		f.setAccessible(true);
		return f.getBoolean(plugin);
	}

	private static void flush() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
		});
	}

	private int asked()
	{
		synchronized (http)
		{
			return (int) http.requests.stream().filter(r -> r.request.url().encodedPath().equals("/api/v1/plugin/live")).count();
		}
	}

	private void fold(boolean folded) throws Exception
	{
		panel.setCollapsed(folded ? "live" : "");
		flush();
		if (!folded)
		{
			plugin.liveOpened();     // what the panel's title row does: see DreamChasersPanelTest
		}
	}

	/** Lets the answer to a request that has just gone out land. */
	private void settle() throws Exception
	{
		for (int i = 0; i < 400 && http.client.dispatcher().runningCallsCount() > 0; i++)
		{
			Thread.sleep(5);     // a call counts as running until its callback is done
		}
		flush();
	}

	/** {@code n} 30 s ticks of the live timer, with nothing else asked for in between; the show answers {@code state}. */
	private int ticks(int n, String state) throws Exception
	{
		int before = asked();
		for (int i = 0; i < n; i++)
		{
			clock.advanceSeconds(30);
			http.reply(200, state, null);
			int was = asked();
			plugin.livePollTick();
			settle();
			if (asked() == was)
			{
				http.unreply();
			}
		}
		return asked() - before;
	}

	private void open(String state) throws Exception
	{
		http.reply(200, state, null);
		plugin.liveOpened();
		settle();
	}

	@Test
	public void foldedAsksForNothing() throws Exception
	{
		fold(true);
		assertEquals("an hour of ticks", 0, ticks(HOUR, OPEN));

		// opening the panel, a login and the panel's own minute tick load the other sections, not this one
		plugin.refresh(false);
		plugin.panelTick();
		plugin.onRealLogin();
		plugin.liveOpened();
		settle();
		assertEquals(0, asked());
		assertTrue("the rest of the panel still loads", http.requests.size() > 0);
	}

	@Test
	public void aClosedPanelOrConnectOffAsksForNothing() throws Exception
	{
		showing = false;
		assertEquals("closed", 0, ticks(HOUR, OPEN));
		plugin.refresh(false);     // start-up, or Connect coming on, with the panel shut
		settle();
		assertEquals("start-up with the panel shut", 0, asked());

		showing = true;
		connected = false;
		assertEquals("Connect off", 0, ticks(HOUR, OPEN));
		plugin.liveOpened();
		assertEquals(0, asked());
	}

	@Test
	public void unfoldingAsksOnceStraightAway() throws Exception
	{
		fold(true);
		http.reply(200, OFF, null);
		fold(false);
		settle();
		assertEquals("at once, not at the next tick", 1, asked());

		// folding and unfolding again inside 30 s doesn't ask again
		clock.advanceSeconds(10);
		fold(true);
		fold(false);
		settle();
		assertEquals(1, asked());

		// later it does, though the slow timer isn't up
		clock.advanceSeconds(60);
		fold(true);
		http.reply(200, OFF, null);
		fold(false);
		settle();
		assertEquals(2, asked());
	}

	@Test
	public void withNoShowItAsksEveryFiveMinutes() throws Exception
	{
		open(OFF);
		assertEquals(1, asked());
		assertEquals("not before five minutes", 0, ticks(9, OFF));
		assertEquals("at five minutes", 1, ticks(1, OFF));
		assertEquals("an hour", 12, ticks(HOUR, OFF));

		// the panel's own minute tick doesn't bring extra ones
		int n = asked();
		clock.advanceSeconds(120);
		plugin.panelTick();
		settle();
		assertEquals(n, asked());
	}

	@Test
	public void withAShowOpenItAsksEveryThirtySeconds() throws Exception
	{
		open(OPEN);
		assertEquals("ten minutes", 20, ticks(20, OPEN));
		assertEquals("the answer that ends the show", 1, ticks(1, OFF));
		assertEquals("then slowly again", 1, ticks(10, OFF));
		assertEquals("a show opened: seen at the next slow ask", 1, ticks(10, OPEN));
		assertEquals("and quick from there", 4, ticks(4, OPEN));
	}

	@Test
	public void aFailedAskIsTriedAgainWithoutWaitingFiveMinutes() throws Exception
	{
		http.fail();
		plugin.liveOpened();
		settle();
		assertEquals(1, asked());
		assertEquals("after the client's 60 s back-off", 1, ticks(2, OFF));
		assertEquals("then slowly", 1, ticks(10, OFF));
	}

	@Test
	public void onTheStreamAFoldedSectionKeepsItsTiming() throws Exception
	{
		open(OPEN);
		set("liveOnStream", true);
		fold(true);
		assertEquals("five minutes", 10, ticks(10, OPEN));
		assertTrue(onStream());

		// the consent withdrawn somewhere else: heard at the next tick, and raid stats have nothing to go on
		assertEquals(1, ticks(1, WITHDRAWN));
		assertFalse("off the stream", onStream());
		assertEquals("nothing left to watch: folded asks for nothing", 0, ticks(HOUR, OPEN));
	}

	@Test
	public void onTheStreamTheShowEndingIsHeardWhileFolded() throws Exception
	{
		open(OPEN);
		set("liveOnStream", true);
		fold(true);
		assertEquals(1, ticks(1, OFF));
		assertFalse(onStream());
		assertEquals(0, ticks(HOUR, OFF));
	}

	@Test
	public void joiningThenFoldingStillLoadsTheSlotAndWithdrawingAsksOnceMore() throws Exception
	{
		open(OPEN);
		clock.advanceSeconds(30);
		http.reply(200, "{\"slot\":1,\"pushUrl\":\"https://vdo.ninja/?push=T\"}", null);
		http.reply(200, OPEN, null);
		plugin.liveJoin();
		panel.setCollapsed("live");     // folded before the answer
		settle();
		assertTrue(onStream());
		assertEquals("the ask after joining", 2, asked());
		assertEquals("and the timer goes on", 2, ticks(2, OPEN));

		http.reply(200, "{\"ok\":true}", null);
		http.reply(200, WITHDRAWN, null);
		plugin.liveWithdraw();
		settle();
		assertFalse(onStream());
		assertEquals("the ask after withdrawing", 5, asked());
		assertEquals(0, ticks(HOUR, OPEN));
	}

	@Test
	public void theSitesOwnCacheTimeStillHolds() throws Exception
	{
		http.reply(200, OPEN, "private, max-age=60");     // what the site sends today
		plugin.liveOpened();
		settle();
		clock.advanceSeconds(30);
		plugin.livePollTick();
		settle();
		assertEquals("served from the kept answer", 1, asked());
	}
}
