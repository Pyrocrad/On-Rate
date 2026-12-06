package com.onrate.engine.tracking;

import java.util.Set;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What we know about one boss for one account. Saved as JSON in the RuneLite profile.
 */
public class BossProgress
{
	/** Latest kill count per chat counter name (e.g. normal and challenge mode). */
	Map<String, Integer> chatKc = new HashMap<>();
	/** Latest kill count per collection log counter label. */
	Map<String, Integer> clogKc = new HashMap<>();
	/** Kills seen through the loot tracker since the plugin was installed. */
	int lootKills;
	/** Loot-only bosses: lootKills when the log page was last read, to add kills since then. */
	Integer lootKillsAtSync;
	/** Group bosses: kills per team size (players around you at the kill) that On Rate saw. */
	Map<Integer, Integer> teamKills = new HashMap<>();
	/** Received count per normalized item name. */
	Map<String, Integer> received = new HashMap<>();
	/** True once the boss's collection log page has been opened. */
	boolean clogSynced;
	/** Delve bosses only: completions per delve level (9 = "8+"). */
	Map<Integer, Integer> levelKc = new HashMap<>();
	/** Delve bosses only: true once the scoreboard has been read. */
	boolean levelsSynced;
	/** Kill count at the last drop of each item that On Rate saw (normalized item name). */
	Map<String, Integer> lastDropKc = new HashMap<>();
	/** Kill count when On Rate first knew it; how long ago older drops came is unknown. */
	Integer trackingStartKc;
	/**
	 * Content with loot per reward roll (Tempoross): the rolls from before On Rate counted them,
	 * estimated once (subdues times the rolls per subdue, minus the permits not spent yet).
	 * Null until known. Rolls counted since are in {@link #lootKills}.
	 */
	Integer rollBase;
	/** Wave runs (Fortis Colosseum): runs claimed, per the wave they were claimed at. Null in older saves. */
	Map<Integer, Integer> waveClaims;
	/** Fewest kills between two drops of an item that On Rate saw (normalized item name). Null in older saves. */
	Map<String, Integer> fastestGap;
	/** Most kills between two drops of an item that On Rate saw. Null in older saves. */
	Map<String, Integer> longestGap;
	/** Wave runs: last-wave claims On Rate had counted when the log page was last read. */
	Integer lastWaveClaimsAtSync;
	/**
	 * Group bosses: the share of a kill used for the kills from before On Rate counted teams,
	 * fixed when it started counting. Null until then (they count as solo).
	 */
	Double olderShare;
	/**
	 * Items the player left out of the calculations (normalized item names), e.g. an Araxyte
	 * head that came from a slayer task, or jars they don't care about. Null in older saves.
	 */
	Set<String> leftOut;
	/**
	 * Copies of shared items (pool key) On Rate saw this boss drop, for judging them per boss
	 * (see {@link PoolSplit}). Null in older saves.
	 */
	Map<String, Integer> poolSeen;
	/**
	 * Bosses with a drop whose rate changed (Belle's folly): the player's estimated kill count on the
	 * day of each change, keyed by that day (yyyy-MM-dd), for the kills from before On Rate. Null in
	 * older saves and until the player enters one.
	 */
	Map<String, Integer> kcAtChange;
	/** Highest milestone already announced per item in its current dry streak. */
	Map<String, Integer> milestone = new HashMap<>();
	/** Kill count at the last milestone check, so a big jump (first sync) stays quiet. */
	Integer lastCheckedKc;
	/**
	 * Raids only: times read from another plugin's log (Raid Data Tracker), per raid mode: {when it
	 * ended in epoch millis, how long it took in millis}. Null in older saves and until something is imported.
	 */
	Map<String, List<long[]>> importedTimes;
	/** Raids only: each raid finished with On Rate, with its points (see RaidRecord). */
	/**
	 * Saved raids with their points. Kept out of the main save (it's saved per raid under its own
	 * key, only when a raid is added), so a kill elsewhere doesn't rewrite all of them.
	 */
	transient List<RaidRecord> raids = new ArrayList<>();
	/** Raids as earlier versions saved them, inside the main data; moved out when loaded. */
	@com.google.gson.annotations.SerializedName("raids")
	List<RaidRecord> savedRaids;
	/**
	 * The last kills On Rate saw, newest last, for the History section. Saved under its own
	 * key per boss (see Tracker#changedKills), not with the rest of this.
	 */
	transient List<KillEntry> kills = new ArrayList<>();

	void ensureMaps()
	{
		if (chatKc == null)
		{
			chatKc = new HashMap<>();
		}
		if (clogKc == null)
		{
			clogKc = new HashMap<>();
		}
		if (levelKc == null)
		{
			levelKc = new HashMap<>();
		}
		if (lastDropKc == null)
		{
			lastDropKc = new HashMap<>();
		}
		if (milestone == null)
		{
			milestone = new HashMap<>();
		}
		if (raids == null)
		{
			raids = new ArrayList<>();
		}
		if (kills == null)
		{
			kills = new ArrayList<>();
		}
		if (received == null)
		{
			received = new HashMap<>();
		}
		if (teamKills == null)
		{
			teamKills = new HashMap<>();
		}
	}
}

