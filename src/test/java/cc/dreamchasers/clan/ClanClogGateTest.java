/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan;

import static org.junit.Assert.assertEquals;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import org.junit.After;
import org.junit.Test;

/** The clan chat reader only sends while the account's own clan is Dream Chasers. */
public class ClanClogGateTest
{
	private static final String LINE = "Maho z h received a new collection log item: Twisted bow (12/1488)";
	private final ScheduledThreadPoolExecutor ex = new ScheduledThreadPoolExecutor(1);

	@After
	public void stop()
	{
		ex.shutdownNow();
	}

	private DreamChasersClanPlugin plugin(OwnClan.Reading reading)
	{
		return new DreamChasersClanPlugin()
		{
			@Override
			OwnClan.Reading ownClanReading()
			{
				return reading;
			}

			@Override
			boolean clogOn()
			{
				return true;
			}

			@Override
			String accountDigest()
			{
				return "dig";
			}
		};
	}

	private int queued(OwnClan.Reading reading, String line, String by)
	{
		plugin(reading).clanClogBroadcast(line, by, ex);
		return ex.getQueue().size();
	}

	@Test
	public void inTheDreamChasersClanItIsScheduled()
	{
		OwnClan.Reading in = new OwnClan.Reading(OwnClan.State.IN_CLAN, "Dream Chasers", "Lomaru", "dig");
		assertEquals(1, queued(in, LINE, "Lomaru"));
	}

	@Test
	public void inAnotherClanNothingIsScheduled()
	{
		assertEquals(0, queued(new OwnClan.Reading(OwnClan.State.NOT_IN_CLAN, "Other Clan", null, null), LINE, "Lomaru"));
	}

	@Test
	public void whileTheClanIsUnknownNothingIsScheduled()
	{
		assertEquals(0, queued(OwnClan.Reading.UNKNOWN, LINE, "Lomaru"));
		assertEquals(0, queued(OwnClan.Reading.LOGGED_OUT, LINE, "Lomaru"));
	}

	@Test
	public void theOwnNameIsStillSkipped()
	{
		OwnClan.Reading in = new OwnClan.Reading(OwnClan.State.IN_CLAN, "Dream Chasers", "Maho z h", "dig");
		assertEquals(0, queued(in, LINE, "Maho z h"));
	}
}
