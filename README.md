# Dream Chasers Clan (RuneLite plugin)

The Dream Chasers clan's own RuneLite plugin. It adds a sidebar panel with:

- **Events**: the next clan event (with a countdown, or LIVE) and what's coming
  up. Events are for clan members only, so this needs a one-time sign-in (below)
  with your name verified.
- **Competition**: the clan's current Wise Old Man competition and its top 10.
- **Hall of Fame**: the most recent clan firsts.

Everything comes from the clan site, `https://dream-chasers.cc`. The Dream
Chasers wordmark at the top opens the site. The round player button in the top
right corner is always there and opens the player menu: who you're signed in as
("Verified as …" once your name is verified, "Connected as …" before that,
"Waiting for an officer to check …" while an officer still has to look at it,
"Not signed in" before signing in), **Sign in with Discord** (or **Verify NAME for
Discord** for a logged-in name that isn't verified yet) with **Enter a code from
the site…** beside it, **Join our Discord**, the site, and **Sign out**. When signing in isn't possible yet, the menu says why in a
greyed-out line.

There is no sign-in box in the sidebar. Signing in starts in the plugin's
settings (see Sign in, below), and one status line under the header says what
is happening: "Approve in your browser. Check the page shows AB12.", the
answer once it's done, or "Turn on Connect to dream-chasers.cc in the plugin
settings." while Connect is off.

Top to bottom the panel runs: the status line, **Events**, **Competition**,
**Hall of Fame**, **Tile packs**, **DRM Live**, **Officers** (officers only),
and the **Clan portrait** across the full width at the bottom. Click a section's
title to fold it. What sends something for you has an on/off
switch under its section's cog (Officers shows its own without one); hover it
to see what it sends.

![Signed in](docs/panel-signed-in.png) ![Not signed in](docs/panel-signed-out.png)

## Settings

The plugin has one setting, **Connect to dream-chasers.cc**. It is off until you tick it, and RuneLite shows its IP-address warning.

1. Tick **Connect to dream-chasers.cc** and sign in (see Sign in, below).
2. The sidebar panel asks once whether to post for the clan. Press **Turn on** or **Not now**. Each kind of posting has its own switch there, under its section's cog. Fold a section you don't want to see.

With Connect off, no new request starts. One already queued when you untick it may still go out.

**Connect turns on no posting.** The first time you're signed in, the panel shows one card that asks about it, with RuneLite's IP-address warning. **Turn on** switches on Post personal bests, Post collection log, and Live KC and XP; **Not now** leaves them off. Switching one of the three on yourself also closes the card. Whichever you do, it isn't asked again. Share raid stats and the officers' Roster sync stay off until you switch them on. Connecting never agrees to the DRM Live consent or sends your character; those stay their own buttons.

**Used the plugin before 0.6.0?** Your switches stay as you had them, on or off. If you had switched everything off and signed out, the plugin may take you for a new member and show the card once. Join DRM Live, the clan portrait and Clan tile packs are no longer settings: their sections simply show while you're connected. Loading DRM Live's state uses your plugin sign-in, as Events does; nothing more about you is sent until you press a button there. It's loaded only while that section is unfolded, or while you're on the stream. Switching Connect off and on again keeps your choices too.

### What each part does

- **Connect to dream-chasers.cc** (off by default). Nothing is fetched until you
  turn this on; the panel never turns it on by itself. As with every plugin
  that talks to a server outside RuneLite, this sends your IP address to that
  server (dream-chasers.cc), and RuneLite asks you to agree to that when you
  tick it. Ticking it while signed out also signs you in: once you're logged in
  to the game, your browser opens dream-chasers.cc to sign in with Discord
  (see Sign in, below). It reads only your own clan record.
- **Roster sync** (Officers section, off by default, officers only). When you close the
  clan **Members** screen in game, the plugin sends the clan's member list
  (names and rank titles, nothing else) to dream-chasers.cc, which updates the
  clan's Wise Old Man group. See Officer roster sync (below).
- **Post personal bests** (Hall of Fame section). When the game tells you a boss,
  raid or Sailing Barracuda Trial time ("Fight duration: … (new personal best)", raid completion times),
  the plugin sends it to the clan's Hall of Fame: boss, time, kill count, team
  size where the game gives it, your RSN and your hashed account id (see
  Verify for Discord). The PBs RuneLite already knows
  (its !pb store) are sent too, at most once a day (again if you switch accounts that day) and only when they've changed, so you don't have to re-kill every boss. Only your own kills, and only
  while you're connected.
- **Post collection log** (Hall of Fame section). Each new collection log slot goes
  to the clan's Hall of Fame, with where it came from, your RSN and your hashed
  account id. Turn on the game's own
  setting **Collection log - New addition notification** (Settings, Chat; chat,
  popup or both); the panel tells you if it's off. Your own drops worth the clan's big-drop amount (1M today, never below 1M; the same for
  everyone, set by the site) are posted too, priced with RuneLite's own item
  prices (no extra downloads). PvP kills are never posted. It also passes on the
  collection log broadcasts about your clanmates that your own clan chat shows
  (their RSN, the item and its count), so a slot shows up even if its owner isn't
  running the plugin; a guest clan chat is never read. Two clan firsts
  aren't collection log slots, so the plugin watches your own inventory for
  them instead: an Ancient blood ornament kit (Blorva) or an assembled
  Purifying sigil (Radiant oathplate) arriving is sent once, with your RSN and
  hashed account id (not when you take one out of the bank).
  The clan's bot may also post some of these in the clan's Discord, with the RSN, once
  the site has them: drops where one item is worth 1M or more, and new
  slots worth 1M or more or on a short list of rare ones whatever their price (pets,
  jars, champion scrolls, an infernal cape and a few more). That goes for your own and
  for the clanmates' slots passed on from the clan chat.
- **Live KC and XP** (Competition section). While a clan competition on a
  boss or raid is running, each kill-count line the game gives you for that
  boss ("Your Vorkath kill count is: 301.") sends the boss and the count to
  dream-chasers.cc, so the standings move as you kill. Wise Old Man stays the
  confirmed number: the game's hiscores only update when you log out. The site
  says which bosses count right now (with the competition standings the panel
  already fetches), so nothing is sent outside a competition. Only the newest
  count waits if the site is busy, and the next kill sends it; nothing is kept
  on disk. Your RSN and hashed account id go with it. When you log out or hop
  worlds while any clan competition is running (skills too), it also tells the site once, so the
  site can ask Wise Old Man to update you straight away instead of waiting for
  its next check. While a clan competition on a skill is running, your XP in
  that skill goes the same way, at most once every few minutes (the site sets
  how often, 5 minutes today; the plugin never sends more than once every 2
  minutes) and only when it has gone up since the last send. If the site's
  daily limit is reached, the XP only goes with the log-out notice until the
  next day (UTC).
- **Share raid stats** (DRM Live section, once you've agreed to the stream
  consent; off by default). While you're on the clan
  stream and inside Chambers of Xeric, Theatre of Blood or Tombs of Amascut,
  the plugin sends your own hitpoints, prayer and inventory to dream-chasers.cc
  at most every 5 seconds, for a small box on your stream tile. Nothing about
  other players. It needs the stream consent, and the site keeps nothing.
- **Tile packs** (no switch). Lists the clan's ground-marker packs
  (published by officers) with a **Copy** button. Copy a pack, then in game
  right-click the world map orb and use RuneLite's own Ground Markers
  **Import**. The plugin only uses the clipboard; it never changes Ground
  Markers' settings itself.

The clan's PB and loot feeds live on the site
([dream-chasers.cc/hall-of-fame](https://dream-chasers.cc/hall-of-fame)), and the
clan's bot may post some of the loot in the clan's Discord (see Post collection log,
above). Neither is inside RuneLite.

## Sign in (and Verify for Discord)

Get the Verified role in Discord and protect your name. Join the clan in game first.

1. Tick **Connect to dream-chasers.cc** and agree to the warning.
2. Press **Approve** on the page that opens in your browser (**Deny** if you didn't start it).
3. Wait about a minute: the panel says "Verified as" your name.

### Sign in details

Signing in and getting the clan Discord's **Verified** role are one step, and
it works for new and returning members alike. It needs **Connect to
dream-chasers.cc** on (off by default, with the IP-address warning) and works
only when your own clan record in game says the clan's in-game name, DRM
Chasers.

1. In the plugin's settings tick **Connect to dream-chasers.cc** and agree to
   the warning. Once you're logged in to the game, the plugin opens your
   browser by itself. (Signed out later, or want to try again? The player menu
   at the top right of the panel has **Sign in with Discord**.) If signing in
   isn't possible yet, the menu says why in a greyed-out line: "Log in to the
   game to sign in", "Join the clan in game first", "Your clan in game isn't
   DRM Chasers. Join DRM Chasers first", or "Join DRM Chasers in game first,
   or open your clan tab and wait a few seconds".
2. Your browser opens a dream-chasers.cc page (sign in with Discord if it
   asks). It says "Link game account **your RSN** (DRM Chasers) to your
   Discord **a name**?". Only press **Approve** if you started this in your
   own RuneLite just now; if someone sent you the link, press **Deny**. On a
   different network from the PC the page also asks for the 4-character code
   the panel's status line shows. **Cancel** in the player menu stops waiting.
3. The panel picks up the answer by itself: it is signed in, and the Verified
   role arrives in Discord within about a minute once you're in the server.
   If your name isn't on the clan roster yet, or an officer has to check, you
   are signed in all the same: your PBs, collection log and the rest post as
   normal, and the status line says "Waiting for an officer to check NAME".
   Only Events waits ("Events show once you're verified"). The plugin keeps
   asking the site, and once your name is verified it shows "Verified as
   NAME" and loads Events, with no second sign-in.

Have a code from dream-chasers.cc/join instead? **Enter a code from the
site…** in the player menu asks for it, then asks you to check the Discord name
it belongs to before anything is linked.

Already signed in on another name? The player menu offers **Verify NAME for
Discord** for the logged-in name until it's verified; run it once to get the
Verified role and protect your name.

**What the plugin reads:** only your own clan record: the clan's name and
whether you're in it. Never the member list, never anyone else.

**What it sends** (to dream-chasers.cc, and only when you sign in or enter a code):
the code; your RSN; the clan's name as the game shows it; the plugin's version;
"RuneLite" as the device name; and a **hashed account id**: a one-way SHA-256
of `"drm-clan-v1|"` and RuneLite's account hash. The account hash itself never
leaves your PC, and the site can't turn the hashed id back into it. It stops
someone else taking your name. Your clan rank and join date are not sent.
With posting turned on, your PBs, old PBs, collection log slots and big drops
(and, with your RSN as the sender, clanmates' slots from the clan chat)
carry the same hashed account id, so the site can tell they come from the
account that verified.
They and Live KC and XP also carry your own account type as the game
gives it (normal, ironman, ultimate, hardcore or a group ironman type), so the
clan's pages show the right one before Wise Old Man has caught up. Never
anyone else's.

## Officer roster sync

For officers (Summoner, Illusionist, Wizard, Warlock, Necromancer and up). With
**Roster sync** on (in the panel's Officers section) and the panel signed in, closing the clan
**Members** screen (Clan settings, Members: where you rank someone up) sends
the clan's member list to dream-chasers.cc, and the site updates the Wise Old
Man group. A rank-up to Gnome Child reaches the site within seconds, with no
extra button. This is the same list the Wise Old Man plugin's own group sync
reads.

- **What it sends:** each member's name and rank title, the clan's name as the
  game shows it, and your own RSN. Never locations, gear or stats.
- **When:** a moment after you close the Members screen, and only when the list
  has changed since the site last took it. At most once a minute: a change
  inside the minute is sent by itself once the minute is up. If the site was
  busy or couldn't be reached, the same list goes once more a minute later.
- The player menu (top right of the panel) shows "Roster sync is on". If the
  site says you're not an officer, the sync stops until you log in again or
  switch it on again, and the menu shows "Roster sync is off".

## Signing out

The plugin only ever stores a token for dream-chasers.cc. **Sign out** in the
player menu (top right of the panel) revokes it, and you can also revoke it on dream-chasers.cc/plugin.

## DRM Live: get on the clan stream

Once you're signed in, the DRM Live section shows
whether a show is live or open for guests.

1. The first time, **Join the stream** shows the stream consent: your game screen and voice go
   out live and get recorded; share the OSRS window only; never type a bank PIN
   while sharing; you can leave at any time. Press **Agree**. That also gives
   you the On stream role in Discord, so the stream can hear you.
2. Press **Join the stream** again. You get your own guest slot, and you wait in the
   queue until a producer puts you on air.
3. **Open my stream link** opens your personal VDO.Ninja link in the browser.
   Press Start and pick the RuneLite window only. Don't share system audio.
4. **Join the stream voice channel** opens Discord at the stream's voice
   channel. Talk there, not in the browser.
5. **Leave** frees your slot. **Withdraw consent** also removes the role.

The plugin only opens links. It never captures or streams the game itself.

## Clan portrait and statue

Once connected, the panel shows today's featured member: their character as the
dragonstone statue holding the Compass and Heart, with "Featured: <name>". A new
member is picked once a day from everyone who opted in.

To put yourself in, sign in, then:

1. Press **Send my portrait**. The first press sends nothing and
   shows a note; read it: your character's 3D shape, gear included, goes
   to dream-chasers.cc. It isn't only a small picture: it also becomes a
   dragonstone statue, shown to the clan with your RSN, in the panel,
   on the site and maybe on the DRM Live stream. The same model is also your
   profile picture and 3D view on your clan profile on the site. It may also
   show in /dreamlog in our Discord, which only members can see: on your own
   cards, on other members' cards and in a clan photo.
2. Stand still in game (not walking or emoting) and press the button
   again. If you're moving it says "Stand still and try again". Take
   off your weapon and shield first: your character holds the heart in both
   hands.
3. Your portrait is made within about an hour. If the site can't use the
   pose, the panel says why; stand still and press the **refresh** icon next to
   the featured name to send a new pose. You can send one every 10 minutes.

The **x** icon (Remove my portrait and statue) takes you out at any time, and the site deletes your model and
statue, and your profile stops using it. A /dreamlog card already posted in Discord keeps your picture. The plugin sends only your own character's shape, and only when you
press the button. The **eye** icon opens your profile on dream-chasers.cc.

## Development

Needs JDK 11. Gradle comes with the wrapper.

```
gradlew.bat build        # compile + tests
gradlew.bat run          # RuneLite dev client with this plugin loaded
gradlew.bat run -PdrmclanApi=https://staging.dream-chasers.cc/api/v1
```

Logging into the dev client with a Jagex account: see
[Using Jagex Accounts](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).

For a release, change the version in three places: `version=` in
`runelite-plugin.properties` (the Plugin Hub shows this one, or a commit code
if it's missing), `build.gradle` and `DreamChasersClanPlugin.VERSION`. A test
checks they match.

## Licence

BSD 2-Clause, see [LICENSE](LICENSE).
