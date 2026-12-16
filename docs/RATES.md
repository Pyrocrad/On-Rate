# Where the drop rates come from

Every rate On Rate uses is in [`bosses.json`](../src/main/resources/com/onrate/bosses.json). This page says where each one comes from and when it was last checked, so a question like "why does it say 1/381?" has an answer.

Unless a line says otherwise, rates come from the boss's page on the [Old School RuneScape Wiki](https://oldschool.runescape.wiki), at full contribution (solo) and without diary, Combat Achievement or Slayer task boosts.

**Last full check: 18 October 2026.**

**Items other monsters drop too.** The collection log counts these from every source, so a boss's number can include copies it didn't drop. On Rate still counts them for the boss, and their hover says where else they come from, with a right-click to leave them out: the Alchemical Hydra's ring pieces and tail (hydras), the Kraken tentacle (cave krakens), the Glacial temotli (Frost Nagua), Tempoross's dragon harpoon (wyrms), the Araxyte head (araxytes), the Smouldering stone (hellhounds) and the Occult necklace (regular smoke devils). Shared items work the same way, without the right-click: the dragon chainbody (dust devils and smoke devils), draconic visage (other dragons and skeletal wyverns) and uncut onyx (Zalcano and the Fortis Colosseum). Sources from the wiki's drop tables and its list of items on more than one collection log page.

## Checked and matching the wiki

| Boss | Wiki page | Notes |
|---|---|---|
| Abyssal Sire | [Abyssal Sire](https://oldschool.runescape.wiki/w/Abyssal_Sire) | Unsired 1/100. The jar and pet come out of the Unsired, so their per-kill rates are worked out from it, and the Unsired itself is not counted as a unique. |
| Alchemical Hydra | [Alchemical Hydra](https://oldschool.runescape.wiki/w/Alchemical_Hydra) | One roll at 1/181 gives the next Brimstone ring piece, always in the same order (eye, fang, heart), so the three pieces are one row: 1/181 a kill, not 1/181 each. Its log needs all three, so the Time page, the green log and the forecast wait for three drops. Dragon thrownaxes and knives (1/2,000 each) are left out: wyrms, drakes and hydras drop them too, and the collection log has one total for all of them, so the ones the Hydra did drop aren't counted either. |
| Amoxliatl | [Amoxliatl](https://oldschool.runescape.wiki/w/Amoxliatl) | |
| Araxxor | [Araxxor](https://oldschool.runescape.wiki/w/Araxxor) | 1/200 for any halberd piece, 1/600 for each one. You get no duplicate pieces until you have a full set, which this doesn't model. |
| Barrows | [Barrows](https://oldschool.runescape.wiki/w/Barrows) | 7 rolls of 1/2,448 per item: all six brothers killed. |
| Brutus | [Brutus](https://oldschool.runescape.wiki/w/Brutus) | |
| Callisto and Artio | [Callisto](https://oldschool.runescape.wiki/w/Callisto), [Artio](https://oldschool.runescape.wiki/w/Artio) | |
| Cerberus | [Cerberus](https://oldschool.runescape.wiki/w/Cerberus) | |
| Chaos Elemental | [Chaos Elemental](https://oldschool.runescape.wiki/w/Chaos_Elemental) | Dragon pickaxe and pet only (shared items). |
| Chaos Fanatic | [Chaos Fanatic](https://oldschool.runescape.wiki/w/Chaos_Fanatic) | |
| Commander Zilyana, General Graardor, K'ril Tsutsaroth, Kree'arra | [Zilyana](https://oldschool.runescape.wiki/w/Commander_Zilyana), [Graardor](https://oldschool.runescape.wiki/w/General_Graardor), [K'ril](https://oldschool.runescape.wiki/w/K%27ril_Tsutsaroth), [Kree'arra](https://oldschool.runescape.wiki/w/Kree%27arra) | Bodyguard rates from [Sergeant Strongstack](https://oldschool.runescape.wiki/w/Sergeant_Strongstack), [Flight Kilisa](https://oldschool.runescape.wiki/w/Flight_Kilisa) and [Tstanon Karlak](https://oldschool.runescape.wiki/w/Tstanon_Karlak): 1/16,256 per Bandos piece, 1/16,129 per Armadyl piece, 3/16,129 for the spear and Saradomin sword, 1/1,524 per godsword shard. |
| Corporeal Beast | [Corporeal Beast](https://oldschool.runescape.wiki/w/Corporeal_Beast) | Spirit shield 8/512 = 1/64. Sigil rates already include the 1/585 sigil table. |
| Crazy Archaeologist | [Crazy archaeologist](https://oldschool.runescape.wiki/w/Crazy_archaeologist) | |
| Deranged Archaeologist | [Deranged archaeologist](https://oldschool.runescape.wiki/w/Deranged_archaeologist) | The Steel ring (3/131) only drops since the 25 Jun 2025 update; older kills don't count for it. |
| Duke Sucellus, The Leviathan, The Whisperer, Vardorvis | [Leviathan](https://oldschool.runescape.wiki/w/The_Leviathan), [Whisperer](https://oldschool.runescape.wiki/w/The_Whisperer), [Vardorvis](https://oldschool.runescape.wiki/w/Vardorvis) | Normal mode. Duke follows the same pattern (1/720); its wiki table didn't load during the check. |
| Fortis Colosseum | [Rewards Chest (Fortis Colosseum)](https://oldschool.runescape.wiki/w/Fortis_chest) | Chances per wave from wave 4 (echo crystal 1/310 to 1/32, sunfire fanatic armour 1.5 times that for any of the three pieces, tonalztics from wave 7 at 1/1,312 to 1/192), at most one unique per wave. A run counts every wave up to the one you claimed at; a whole run is about 1/12 for an echo crystal, 1/8 for armour and 1/83 for tonalztics. Smol heredit is 1/200 for beating wave 12. Dizana's quiver is guaranteed for beating wave 12 and isn't counted. Completions from before On Rate count as wave 12 claims. |
| Giant Mole | [Giant Mole](https://oldschool.runescape.wiki/w/Giant_Mole) | Mole claws and skins drop every kill, so they aren't tracked. The Immaculate mole skin (1/50) only drops since the 13 May 2026 update; older kills don't count for it. |
| Hueycoatl | [The Hueycoatl](https://oldschool.runescape.wiki/w/The_Hueycoatl), [Huberte](https://oldschool.runescape.wiki/w/Huberte) | Uniques and the pet scale with your share of the damage. The hide drops 3 at a time, so 3 hides in the log are one drop. |
| Kalphite Queen | [Kalphite Queen](https://oldschool.runescape.wiki/w/Kalphite_Queen), [Dragon 2h sword](https://oldschool.runescape.wiki/w/Dragon_2h_sword) | Dragon 2h sword 1/256. It also drops from other bosses, so it is judged with them under Shared with other bosses: Callisto and Vet'ion and Venenatis 1/256, Artio and Calvar'ion and Spindel 1/358, Scorpia 1/128, Chaos Elemental 2/128. |
| King Black Dragon | [King Black Dragon](https://oldschool.runescape.wiki/w/King_Black_Dragon) | |
| Kraken | [Kraken](https://oldschool.runescape.wiki/w/Kraken) | |
| Maggot King | [Maggot King](https://oldschool.runescape.wiki/w/Maggot_King) | Open-stomach pet rate. Taking eggs instead gives about 1/1,502, which On Rate can't see. |
| Moons of Peril | [Lunar Chest](https://oldschool.runescape.wiki/w/Lunar_Chest) | All three moons defeated. |
| Nex | [Nex](https://oldschool.runescape.wiki/w/Nex) | |
| Phantom Muspah | [Phantom Muspah](https://oldschool.runescape.wiki/w/Phantom_Muspah) | |
| Phosani's Nightmare | [Phosani's Nightmare](https://oldschool.runescape.wiki/w/Phosani%27s_Nightmare) | |
| Royal Titans | [Royal Titans](https://oldschool.runescape.wiki/w/Royal_Titans) | You loot one titan per kill and each titan has its own scroll at 1/75 (Deadeye from Eldric, Mystic vigour from Branda). On Rate assumes you loot both equally: 1/150 per scroll per kill. Duo kills halve that. |
| Sarachnis | [Sarachnis](https://oldschool.runescape.wiki/w/Sarachnis) | |
| Scorpia | [Scorpia](https://oldschool.runescape.wiki/w/Scorpia) | |
| Scurrius | [Scurrius](https://oldschool.runescape.wiki/w/Scurrius) | |
| Shellbane Gryphon | [Shellbane Gryphon](https://oldschool.runescape.wiki/w/Shellbane_Gryphon) | Belle's folly 1/75 since the 22 Jul 2026 update (1/256 from 4 Feb 2026, 1/400 before; `oldRates` in bosses.json). Each kill counts at the rate of its day; kills from before On Rate give a range until the player estimates their kc on those days. |
| Skotizo | [Skotizo](https://oldschool.runescape.wiki/w/Skotizo) | |
| Tempoross | [Reward pool (Tempoross)](https://oldschool.runescape.wiki/w/Reward_pool_(Tempoross)) | Rates are per reward roll (one per permit). Rolls from now on are counted exactly from your reward permits; rolls from before are estimated as 4 per subdue minus the permits you hadn't spent yet. Fish barrel and tackle box drop once (duplicates become soaked pages). Spirit angler pieces have no listed rate and aren't counted. |
| The Mad Angel | [The Mad Angel](https://oldschool.runescape.wiki/w/The_Mad_Angel) | |
| Thermonuclear Smoke Devil | [Thermonuclear smoke devil](https://oldschool.runescape.wiki/w/Thermonuclear_smoke_devil) | |
| TzTok-Jad, TzKal-Zuk | [TzTok-Jad](https://oldschool.runescape.wiki/w/TzTok-Jad), [TzKal-Zuk](https://oldschool.runescape.wiki/w/TzKal-Zuk) | Off-task rates. |
| Venenatis and Spindel | [Venenatis](https://oldschool.runescape.wiki/w/Venenatis), [Spindel](https://oldschool.runescape.wiki/w/Spindel) | |
| Vet'ion and Calvar'ion | [Vet'ion](https://oldschool.runescape.wiki/w/Vet%27ion), [Calvar'ion](https://oldschool.runescape.wiki/w/Calvar%27ion) | |
| Wintertodt | [Reward cart](https://oldschool.runescape.wiki/w/Reward_cart) | Rates are per reward roll. Rolls from now on are counted exactly as you search the reward cart; rolls from before are estimated as 3 per subdue (a 1,000-point game) minus the rewards still in the cart. One roll at 1/150 gives the Pyromancer piece you have fewest of, so the outfit is one row. Warm gloves and bruma torches stop at 3 each. The dragon axe (1/10,000) is judged together with the Dagannoth Kings, who drop it too. |
| Yama | [Yama](https://oldschool.runescape.wiki/w/Yama) | |
| Zalcano | [Zalcano](https://oldschool.runescape.wiki/w/Zalcano) | The crystal tool seed (39/8,000) is rolled once per kill for the whole team and given to one player, so On Rate gives you your share of it by the team it counts around you. Zalcano shard 1/750 is the best case; it drops to 1/1,500 with low contribution. Shards and the pet are rolled for each player. |
| Zulrah | [Zulrah](https://oldschool.runescape.wiki/w/Zulrah) | Two rolls per kill: 2 × 1/1,024 = 1/512 per kill for each unique. |

## Fixed in this check

| Boss | Was | Now | Why |
|---|---|---|---|
| Kalphite Queen and other Wilderness bosses | Dragon 2h sword left out | Counted and judged on all the bosses that drop it (1/256, 1/358, 1/128, 2/128 by boss) | [Dragon 2h sword](https://oldschool.runescape.wiki/w/Dragon_2h_sword): every source is a boss On Rate tracks, so one log total can be judged against all their kills, like the dragon pickaxe. Rates are unchanged. |
| Grotesque Guardians | Gloves 1/500, ring 1/500, hammer 1/750, core 1/1,000 | 1/250, 1/250, 1/375, 1/500 | The Guardians roll their table twice per kill. The old numbers were per roll. |
| Araxxor | Noxious point, blade and pommel 1/200 each | 1/600 each | 1/200 is the chance of any halberd piece; each piece is a third of that. |
| Tombs of Amascut | Osmumten's fang and Lightbearer weight 7 at every raid level | Weight moves every 5 raid levels from 305 to 500 (fang 6/4/4/3, Lightbearer 6/5/4/3.5 at 350/400/450/500, in even steps between) | The [chest's](https://oldschool.runescape.wiki/w/Chest_(Tombs_of_Amascut)) item mix changes at high raid levels, every 5 levels since 20 Aug 2025. |
| The Mad Angel | Ardeaglais teleport 2/25 | 1/25, 2 at a time | Same expected number of teleports, but luck is now judged per drop rather than per teleport. |
| Theatre of Blood | Avernic defender hilt 8 of 19 in Hard Mode | 7 of 18 | [Rewards](https://oldschool.runescape.wiki/w/Theatre_of_Blood/Rewards): the hilt is a little rarer in Hard Mode and the other items a little more common. |
| Theatre of Blood | Lil' Zik 1/650 in Hard Mode | 1/500 | [Lil' Zik](https://oldschool.runescape.wiki/w/Lil%27_Zik): 1/650 at best in normal raids and 1/500 at best in Hard Mode, from your own performance. |

## From other sources

- **Doom of Mokhaiotl:** per-delve-level rates from the [Delve Calculator](https://runelite.net/plugin-hub/show/delve-calculator) by Speaax.
- **Tumeken's guardian (ToA pet):** the [chest page](https://oldschool.runescape.wiki/w/Chest_(Tombs_of_Amascut)) gives 1% per 350,000 − 700 × raid level points, where the level counts in full up to 400 and a third above that (at most 550), and it isn't capped at 55%. On Rate uses that formula for every raid it read your points for. Next to a purple that's about 1/33 of the chance at raid level 150, 1/31 at 300, 1/19 at 400 and 1/14 at 500. Raids without points use 1/30 of the setting's purple chance.
- **Vorkath's head:** 1/50 per kill ([Vorkath's head](https://oldschool.runescape.wiki/w/Vorkath's_head)), and your 50th kill drops one if you have none yet. The guarantee only lasts until the first head: once one has dropped there is no more pity, and nothing repeats at kill 100, 150 and so on (confirmed by the plugin owner on 27 Oct 2026). A typical player is expected to have kills/50 + 0.98^50 heads from kill 50 on (about 0.36 more than 1/50 alone), whatever you have so far, and everyone has at least one by then. Luck is judged against that exact spread. (The Kalphite Queen's tattered head, guaranteed on the 256th kill, is a different item; On Rate tracks the normal Kq head.)
- **Raids:** unique weights from the wiki pages for [Chambers of Xeric](https://oldschool.runescape.wiki/w/Chambers_of_Xeric/Rewards), [Theatre of Blood](https://oldschool.runescape.wiki/w/Theatre_of_Blood/Rewards) [Tombs of Amascut](https://oldschool.runescape.wiki/w/Tombs_of_Amascut/Rewards) and [The Fractured Archive](https://oldschool.runescape.wiki/w/The_Fractured_Archive) (Rondache 5, Zorya's tome 4, Horn of Bran 3, Ascension crossbows 2, Obligator 1 out of 15, from Jagex's loot mechanics post two weeks after release; Orion 1/750, Archivist's folio 1/15 (only while you don't own one) and elemental fragments 1/14 per completion for everyone, 1/20 before the game update of 11 November 2026). The purple chance comes from your points (see [HOW-IT-WORKS.md](HOW-IT-WORKS.md#settings)) or from the settings.
- **The Gauntlet, Dagannoth Kings, Hespori, Obor, Bryophyta:** wiki rates, not rechecked in this pass because they haven't changed in years.
- **Vorkath, and the Alchemical Hydra's heads, jar and pet:** wiki rates. Their tables didn't load during the check, so they weren't rechecked this time.

## Checking again

When Jagex changes a drop rate:

1. Look the item up on the wiki.
2. Change the `rate` in `bosses.json`.
3. Add a row to "Fixed in this check" above, and update **Last full check** at the top when you've rechecked every boss.

The tests check that every rate is between 0 and 1, and that every boss has a way to count kills.

## GP value of untradeable uniques

An item you can't trade has no Grand Exchange price, so On Rate prices it from what it makes (`valueFrom` in `bosses.json`). If one of the items in a formula has no price, the item counts as 0 GP.

| Item | Worth |
|---|---|
| Noxious point, blade, pommel | Noxious halberd ÷ 3 (the GP you got counts full sets of three only) |
| Araxyte fang | Amulet of rancour − Amulet of torture (as on the wiki) |
| Elder venator fang | Necklace of rupture − Necklace of anguish |
| Mokhaiotl cloth | Confliction gauntlets − Tormented bracelet − 10,000 × Demon tear (as on the wiki) |
| Magus, Venator, Bellator, Ultor vestige | its ring − 3 × Chromium ingot |
| Executioner's axe head, Eye of the duke, Leviathan's lure, Siren's staff | Soulreaper axe ÷ 4 (an estimate: four bosses each drop one piece) |
| Hydra's eye, fang, heart (one row) | Brimstone ring ÷ 3 each |
| Ancient icon | 5,000 × Ancient essence (as on the wiki) |

Pets, most jars, the Hydra heads and similar have no conversion and stay at 0 GP.
