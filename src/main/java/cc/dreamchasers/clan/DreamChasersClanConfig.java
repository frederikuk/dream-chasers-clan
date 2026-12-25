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
	String LIVE_KEY = "joinLive";
	String SPLASH_KEY = "clanSplash";
	String SPLASH_OPTED_IN_KEY = "splashOptedIn";
	String PBS_KEY = "postPbs";
	String LOOT_KEY = "postLoot";
	String LIVE_KC_KEY = "liveCompetitionKc";
	String RAID_KEY = "shareRaidStats";
	String TILES_KEY = "tilePacks";
	/** Written by the Enable everything card (0.5.8 and earlier); only read now, by {@link FirstConnect}. */
	String ENABLE_ALL_SEEN_KEY = "enableAllSeen";
	/** Whether Connect has had its one go at turning the clan features on: see {@link FirstConnect}. */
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
		description = TIP + "Lets this plugin talk to dream-chasers.cc. You can switch each part off in the Dream Chasers sidebar panel.<br><br>"
			+ "It loads the clan's events, competition, Hall of Fame, tile packs, splash and stream status, and signs you in with Discord. "
			+ "Signing in sends your RSN, your clan's name and a scrambled (hashed) account id.<br><br>"
			+ "Once you're signed in it also sends these, unless switched off, with your RSN, hashed account id and account type:<br>"
			+ "- your personal bests, saved ones too<br>"
			+ "- your new collection log slots, big drops and clan firsts, and clanmates' slots from clan chat<br>"
			+ "- your kill counts and XP during clan competitions, and when you log out<br><br>"
			+ "Your character for the clan splash, joining DRM Live, raid stats and the officers' roster sync wait until you press or switch them on in the panel." + TIP_END,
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
		keyName = LIVE_KEY,
		name = "Join DRM Live",
		description = "",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		hidden = true
	)
	default boolean joinLive()
	{
		return false;
	}

	@ConfigItem(
		keyName = SPLASH_KEY,
		name = "Clan splash",
		description = "",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		hidden = true
	)
	default boolean clanSplash()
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
		keyName = TILES_KEY,
		name = "Clan tile packs",
		description = "",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		hidden = true
	)
	default boolean tilePacks()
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
