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
import net.runelite.client.config.ConfigSection;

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
	/** The old "Enable everything" tick, removed from the menu; cleared once at start-up. */
	String ENABLE_ALL_KEY = "enableEverything";
	/** The feature keys the Enable everything card has already shown, comma-separated. */
	String ENABLE_ALL_SEEN_KEY = "enableAllSeen";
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

	@ConfigSection(
		name = "Connect",
		description = "Sign in to dream-chasers.cc, Enable everything, and the officers' roster sync",
		position = 0
	)
	String CONNECT_SECTION = "sectionConnect";

	@ConfigSection(
		name = "Appearance",
		description = "The sidebar button and the clan splash",
		position = 1
	)
	String APPEARANCE_SECTION = "sectionAppearance";

	@ConfigSection(
		name = "Data",
		description = "What is posted to the clan's Hall of Fame",
		position = 2
	)
	String DATA_SECTION = "sectionData";

	@ConfigSection(
		name = "PvM",
		description = "The clan's ground-marker packs",
		position = 3
	)
	String PVM_SECTION = "sectionPvm";

	@ConfigSection(
		name = "Livestream",
		description = "DRM Live, the clan stream",
		position = 4
	)
	String LIVE_SECTION = "sectionLivestream";

	@ConfigItem(
		keyName = CONNECT_KEY,
		name = "Connect to dream-chasers.cc",
		description = TIP + "Shows clan events, the competition and the Hall of Fame, and lets you verify for Discord. Sends your RSN, the clan name and a scrambled (hashed) account id, never the id itself, to dream-chasers.cc. Verifying reads only your own clan record." + TIP_END,
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		section = CONNECT_SECTION,
		position = 0
	)
	default boolean connect()
	{
		return false;
	}

	@ConfigItem(
		keyName = ROSTER_KEY,
		name = "Officer roster sync",
		description = TIP + "Officers only: when you close the Members screen, sends the clan member names and rank titles, nothing else, to dream-chasers.cc. Needs sign-in." + TIP_END,
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		section = CONNECT_SECTION,
		position = 10
	)
	default boolean officerRosterSync()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showSidebar",
		name = "Show sidebar button",
		description = TIP + "Show the Dream Chasers button in the RuneLite sidebar" + TIP_END,
		section = APPEARANCE_SECTION,
		position = 2
	)
	default boolean showSidebar()
	{
		return true;
	}

	@ConfigItem(
		keyName = LIVE_KEY,
		name = "Join DRM Live",
		description = TIP + "Adds the DRM Live section, so you can share your game window on the clan stream from your browser. Sends your RSN." + TIP_END,
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		section = LIVE_SECTION,
		position = 3
	)
	default boolean joinLive()
	{
		return false;
	}

	@ConfigItem(
		keyName = SPLASH_KEY,
		name = "Clan splash",
		description = TIP + "Adds the Feature me button: sends your character's 3D shape (gear included) and RSN to dream-chasers.cc for the clan splash and your profile picture on the site. It may also be shown on DRM Live." + TIP_END,
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		section = APPEARANCE_SECTION,
		position = 4
	)
	default boolean clanSplash()
	{
		return false;
	}

	@ConfigItem(
		keyName = PBS_KEY,
		name = "Post personal bests",
		description = TIP + "Sends your own boss, raid and Barracuda Trial times, with kill count, team size, your RSN and a hashed account id, to the clan's Hall of Fame. PBs RuneLite already saved go once a day. Needs you connected." + TIP_END,
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		section = DATA_SECTION,
		position = 5
	)
	default boolean postPbs()
	{
		return false;
	}

	@ConfigItem(
		keyName = LOOT_KEY,
		name = "Post collection log",
		description = TIP + "Sends your new collection log slots and big drops (10M or more today), with your RSN and a hashed account id, to the clan's Hall of Fame. Also passes on clanmates' new slots shown in your clan chat (their RSN, the item and its count), and two clan firsts when they reach your inventory. Needs the game's collection log notification on." + TIP_END,
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		section = DATA_SECTION,
		position = 6
	)
	default boolean postLoot()
	{
		return false;
	}

	@ConfigItem(
		keyName = LIVE_KC_KEY,
		name = "Live competition KC and XP",
		description = TIP + "While a clan competition runs, sends your own boss kill counts and skill XP, with your RSN, a hashed account id and your account type, to dream-chasers.cc. On logout or world hop it also pings the site once so Wise Old Man updates you. Needs sign-in." + TIP_END,
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		section = DATA_SECTION,
		position = 7
	)
	default boolean liveCompetitionKc()
	{
		return false;
	}

	@ConfigItem(
		keyName = RAID_KEY,
		name = "Share raid stats on DRM Live",
		description = TIP + "In a raid, while you're on DRM Live, sends your own hitpoints, prayer and inventory to dream-chasers.cc about every 5 seconds for the stream overlay. Nothing about other players, and nothing unless you have agreed and joined the stream." + TIP_END,
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		section = LIVE_SECTION,
		position = 8
	)
	default boolean shareRaidStats()
	{
		return false;
	}

	@ConfigItem(
		keyName = TILES_KEY,
		name = "Clan tile packs",
		description = TIP + "Lists the clan's ground-marker packs with a Copy button; import one with RuneLite's Ground Markers." + TIP_END,
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		section = PVM_SECTION,
		position = 9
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
