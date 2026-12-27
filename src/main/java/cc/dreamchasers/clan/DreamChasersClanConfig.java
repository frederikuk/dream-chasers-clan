/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(DreamChasersClanConfig.GROUP)
public interface DreamChasersClanConfig extends Config
{
	String GROUP = "dreamchasersclan";
	String CONNECT_KEY = "connect";
	String TOKEN_KEY = "siteToken";
	String SIGNED_IN_AS_KEY = "signedInAs";
	String SPLASH_OPTED_IN_KEY = "splashOptedIn";
	String PBS_KEY = "postPbs";
	String LOOT_KEY = "postLoot";
	String LIVE_KC_KEY = "liveCompetitionKc";
	String RAID_KEY = "shareRaidStats";
	/** Written by the Enable everything card (0.5.8 and earlier); only read now, by {@link FirstConnect}. */
	String ENABLE_ALL_SEEN_KEY = "enableAllSeen";
	/** Whether the panel still has to ask a new member about posting: see {@link FirstConnect}. */
	String SETUP_KEY = "featureSetup";
	String ROSTER_KEY = "officerRosterSync";
	/** When old PBs were last sent: "date|rsn|hash" (once a day at most). */
	String PB_BACKFILL_KEY = "pbBackfillSent";
	/** The panel sections the member folded, comma-separated. */
	String COLLAPSED_KEY = "collapsedSections";

	/**
	 * RuneLite shows a setting's description as its tooltip, as HTML on one
	 * line; this fixed width wraps it instead of running across the screen.
	 */
	String TIP = "<div style='width:230px'>";
	String TIP_END = "</div>";

	@ConfigItem(
		keyName = CONNECT_KEY,
		name = "Connect to dream-chasers.cc",
		description = TIP + "Lets this plugin talk to dream-chasers.cc.<br><br>"
			+ "It loads the clan's events, competition, Hall of Fame, tile packs, clan portrait and stream status, and signs you in with Discord. "
			+ "Signing in sends your RSN, your clan's name, the plugin's version and a scrambled (hashed) account id.<br><br>"
			+ "Ticking this turns on no posting. Once you're signed in, the Dream Chasers sidebar panel asks whether to post your personal bests, "
			+ "collection log slots (and clanmates' seen in clan chat) and live KC and XP. Each has its own switch there, under its section's cog.<br><br>"
			+ "Raid stats and the officers' roster sync have their own switches in the panel too, off until you switch them on. Joining DRM Live and sending your character for the clan portrait and statue only happen when you press their buttons." + TIP_END,
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		position = 0
	)
	default boolean connect()
	{
		return false;
	}

	@ConfigItem(
		keyName = ROSTER_KEY,
		name = "Officer roster sync",
		description = "",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		hidden = true
	)
	default boolean officerRosterSync()
	{
		return false;
	}

	@ConfigItem(
		keyName = PBS_KEY,
		name = "Post personal bests",
		description = "",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		hidden = true
	)
	default boolean postPbs()
	{
		return false;
	}

	@ConfigItem(
		keyName = LOOT_KEY,
		name = "Post collection log",
		description = "",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		hidden = true
	)
	default boolean postLoot()
	{
		return false;
	}

	@ConfigItem(
		keyName = LIVE_KC_KEY,
		name = "Live competition KC and XP",
		description = "",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		hidden = true
	)
	default boolean liveCompetitionKc()
	{
		return false;
	}

	@ConfigItem(
		keyName = RAID_KEY,
		name = "Share raid stats on DRM Live",
		description = "",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		hidden = true
	)
	default boolean shareRaidStats()
	{
		return false;
	}

	@ConfigItem(
		keyName = PB_BACKFILL_KEY,
		name = "",
		description = "",
		hidden = true
	)
	default String pbBackfillSent()
	{
		return "";
	}

	@ConfigItem(
		keyName = SPLASH_OPTED_IN_KEY,
		name = "",
		description = "",
		hidden = true
	)
	default boolean splashOptedIn()
	{
		return false;
	}

	@ConfigItem(
		keyName = TOKEN_KEY,
		name = "",
		description = "",
		hidden = true,
		secret = true
	)
	default String siteToken()
	{
		return "";
	}

	@ConfigItem(
		keyName = ENABLE_ALL_SEEN_KEY,
		name = "",
		description = "",
		hidden = true
	)
	default String enableAllSeen()
	{
		return "";
	}

	@ConfigItem(
		keyName = SETUP_KEY,
		name = "",
		description = "",
		hidden = true
	)
	default String featureSetup()
	{
		return "";
	}

	@ConfigItem(
		keyName = COLLAPSED_KEY,
		name = "",
		description = "",
		hidden = true
	)
	default String collapsedSections()
	{
		return "";
	}

	@ConfigItem(
		keyName = SIGNED_IN_AS_KEY,
		name = "",
		description = "",
		hidden = true
	)
	default String signedInAs()
	{
		return "";
	}
}
