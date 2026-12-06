package com.onrate.engine.tracking;

import com.onrate.engine.data.BossCatalog;
import com.onrate.engine.data.DropDefinition;
import com.onrate.engine.math.Rates;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Drops whose rate a game update changed (Belle's folly: 1/400, then 1/256 from 4 Feb 2026, then 1/75
 * from 22 Jul 2026): each kill counts at the rate of its day.
 * <p>
 * Kills On Rate saw have a date. The kills from before On Rate (up to the kill count it first saw) don't:
 * the kill count on the day of a change is then the player's estimate, or unknown. Unknown, the kills
 * could be from any period, so a boss page shows the range (all of them at the slowest rate to all at the
 * fastest) and the account overview counts only the kills On Rate saw. Pure functions, no RuneLite.
 */
public final class RatePeriods
{
	private RatePeriods()
	{
	}

	/** Which numbers to work out when some kill counts at a change are unknown. */
	public enum Mode
	{
		/** The older kills at the rates that give the fewest expected (the boss page's lower end). */
		FEWEST,
		/** The older kills at the rates that give the most expected (the boss page's upper end). */
		MOST,
		/** Only the kills On Rate saw (the account overview); everything when nothing is unknown. */
		SEEN
	}

	/** One change of a drop's rate: the day and the rates before and after it. */
	static final class Change
	{
		final String day;
		final long millis;
		final double before;
		final double after;

		Change(String day, double before, double after)
		{
			this.day = day;
			this.millis = dayMillis(day);
			this.before = before;
			this.after = after;
		}
	}

	/** Start of a day (yyyy-MM-dd) in UTC, in epoch milliseconds. */
	static long dayMillis(String day)
	{
		return LocalDate.parse(day).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
	}

	/** The changes of a drop's rate, oldest first; empty when it never changed. */
	static List<Change> changes(DropDefinition drop)
	{
		List<DropDefinition.OldRate> old = drop.oldRates();
		if (old.isEmpty() || drop.getRate() == null)
		{
			return Collections.emptyList();
		}
		List<Change> changes = new ArrayList<>();
		for (int i = 0; i < old.size(); i++)
		{
			String after = i + 1 < old.size() ? old.get(i + 1).rate() : drop.getRate();
			changes.add(new Change(old.get(i).until(), Rates.parse(old.get(i).rate()), Rates.parse(after)));
		}
		return changes;
	}

	/** True when this drop's rate changed at some point. */
	public static boolean changed(DropDefinition drop)
	{
		return !drop.oldRates().isEmpty() && drop.getRate() != null;
	}

	/** Kills from before On Rate: up to the kill count it first saw (all of them when it never started). */
	static int olderKills(BossProgress p, int kc)
	{
		return p == null || p.trackingStartKc == null ? kc : Math.max(0, Math.min(p.trackingStartKc, kc));
	}

	/**
	 * The kill count on a day as On Rate saw it: the highest count of a dated kill before that day, or null
	 * when it saw none (it wasn't running yet, or saw no kill there before that day).
	 */
	static Integer seenKcAt(BossProgress p, long millis)
	{
		if (p == null || p.kills == null)
		{
			return null;
		}
		int best = -1;
		for (KillEntry k : p.kills)
		{
			if (k.time > 0 && k.time < millis)
			{
				best = Math.max(best, k.kc);
			}
		}
		return best >= 0 ? best : null;
	}

	/** The player's estimate for a change's day, or null. */
	static Integer estimateAt(BossProgress p, String day)
	{
		return p == null || p.kcAtChange == null ? null : p.kcAtChange.get(day);
	}

	/**
	 * True when some kill count at a change of this drop is unknown: On Rate didn't see it and the player
	 * gave no estimate, so the older kills could be from any period.
	 */
	public static boolean open(DropDefinition drop, BossProgress p, int kc)
	{
		if (kc <= 0 || olderKills(p, kc) <= 0)
		{
			return false;
		}
		for (Change c : changes(drop))
		{
			if (seenKcAt(p, c.millis) == null && estimateAt(p, c.day) == null)
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * This drop's kills as kills at its current rate: each kill weighted by the rate of its period over the
	 * current rate (a kill at 1/400 counts 75/400 of one at 1/75). Unknown kill counts at a change take the
	 * values {@code mode} asks for; {@link Mode#SEEN} counts only the kills after the ones from before On Rate
	 * while anything is unknown. Equals {@code kc} for a drop whose rate never changed.
	 */
	public static double weightedKills(DropDefinition drop, BossProgress p, int kc, Mode mode)
	{
		List<Change> changes = changes(drop);
		double current = Rates.parse(drop.getRate());
		if (changes.isEmpty() || kc <= 0 || current <= 0)
		{
			return Math.max(0, kc);
		}
		int n = changes.size();
		int older = olderKills(p, kc);
		int[] fixed = new int[n];
		List<Integer> open = new ArrayList<>();
		for (int i = 0; i < n; i++)
		{
			Change c = changes.get(i);
			Integer seen = seenKcAt(p, c.millis);
			Integer estimate = estimateAt(p, c.day);
			if (seen != null)
			{
				fixed[i] = Math.min(seen, kc);
			}
			else if (estimate != null)
			{
				// an estimate is for the kills from before On Rate: it can't be past where it started
				fixed[i] = Math.max(0, Math.min(estimate, older));
			}
			else
			{
				open.add(i);
			}
		}
		if (mode == Mode.SEEN && !open.isEmpty())
		{
			// an unknown count is somewhere in the older kills: the kills On Rate saw are all after it
			int[] k = fixed.clone();
			for (int i : open)
			{
				k[i] = older;
			}
			return weighted(changes, k, kc, older, current);
		}
		// an unknown count lies between the known ones around it (and within the older kills)
		int[] lo = new int[n];
		int[] hi = new int[n];
		for (int i : open)
		{
			lo[i] = 0;
			hi[i] = older;
			for (int j = 0; j < n; j++)
			{
				if (open.contains(j))
				{
					continue;
				}
				if (j < i)
				{
					lo[i] = Math.max(lo[i], fixed[j]);
				}
				else
				{
					hi[i] = Math.min(hi[i], fixed[j]);
				}
			}
			hi[i] = Math.max(lo[i], hi[i]);
		}
		double best = Double.NaN;
		// every unknown count at one end or the other: the extremes are among these
		for (int mask = 0; mask < (1 << open.size()); mask++)
		{
			int[] k = fixed.clone();
			for (int j = 0; j < open.size(); j++)
			{
				int i = open.get(j);
				k[i] = (mask & (1 << j)) != 0 ? hi[i] : lo[i];
			}
			double w = weighted(changes, k, kc, 0, current);
			if (Double.isNaN(best) || (mode == Mode.MOST ? w > best : w < best))
			{
				best = w;
			}
		}
		return best;
	}

	/**
	 * Kills after {@code from} weighted by their period's rate over the current rate, with the kill count at
	 * each change in {@code k} (made to go up: a later count below an earlier one is taken as the earlier one).
	 */
	private static double weighted(List<Change> changes, int[] k, int kc, int from, double current)
	{
		double total = 0;
		int start = 0;
		for (int i = 0; i < changes.size(); i++)
		{
			int end = Math.min(kc, Math.max(start, k[i]));
			total += Math.max(0, end - Math.max(start, from)) * changes.get(i).before / current;
			start = end;
		}
		total += Math.max(0, kc - Math.max(start, from)) * changes.get(changes.size() - 1).after / current;
		return total;
	}

	/**
	 * Copies of this drop On Rate saw after the kills from before it, from the kills it keeps; null when it
	 * may have let some of those kills go (it keeps the last {@link Tracker#MAX_KILLS}).
	 */
	static Integer seenReceived(DropDefinition drop, BossProgress p, int kc)
	{
		if (p == null || p.kills == null || p.kills.size() >= Tracker.MAX_KILLS)
		{
			return null;
		}
		int older = olderKills(p, kc);
		List<String> names = new ArrayList<>();
		for (String name : drop.getAllNames())
		{
			names.add(BossCatalog.normalize(name));
		}
		names.add(BossCatalog.normalize(drop.getDisplayName()));
		int got = 0;
		for (KillEntry k : p.kills)
		{
			if (k.kc <= older)
			{
				continue;
			}
			for (KillEntry.DropEntry d : k.getDrops())
			{
				if (d.name != null && names.contains(BossCatalog.normalize(d.name)))
				{
					got++;
				}
			}
		}
		return got;
	}

	/** What the boss page shows about one change: its day, the rates, and the kill count known for it. */
	public static final class ChangeInfo
	{
		private final String day;
		private final String item;
		private final String before;
		private final String after;
		private final Integer seenKc;
		private final Integer estimate;
		private final int olderKills;

		ChangeInfo(String day, String item, String before, String after, Integer seenKc, Integer estimate, int olderKills)
		{
			this.day = day;
			this.item = item;
			this.before = before;
			this.after = after;
			this.seenKc = seenKc;
			this.estimate = estimate;
			this.olderKills = olderKills;
		}

		/** The day of the update (yyyy-MM-dd). */
		public String day()
		{
			return day;
		}

		/** The item whose rate changed (its name as the panel shows it). */
		public String item()
		{
			return item;
		}

		/** The rate before the update, as text ("1/400"). */
		public String before()
		{
			return before;
		}

		/** The rate from the update on, as text. */
		public String after()
		{
			return after;
		}

		/** The kill count on that day as On Rate saw it, or null when it didn't. */
		public Integer seenKc()
		{
			return seenKc;
		}

		/** The player's estimate for that day, or null. */
		public Integer estimate()
		{
			return estimate;
		}

		/** Kills from before On Rate: the most an estimate can be. */
		public int olderKills()
		{
			return olderKills;
		}
	}

	/** Every rate change of this boss's drops, oldest first, with what is known about the kill count on its day. */
	static List<ChangeInfo> infos(List<DropDefinition> drops, BossProgress p, int kc)
	{
		List<ChangeInfo> infos = new ArrayList<>();
		for (DropDefinition drop : drops)
		{
			List<DropDefinition.OldRate> old = drop.oldRates();
			for (int i = 0; i < old.size() && drop.getRate() != null; i++)
			{
				String day = old.get(i).until();
				String after = i + 1 < old.size() ? old.get(i + 1).rate() : drop.getRate();
				infos.add(new ChangeInfo(day, drop.getDisplayName(), old.get(i).rate(), after,
					seenKcAt(p, dayMillis(day)), estimateAt(p, day), olderKills(p, kc)));
			}
		}
		infos.sort((a, b) -> a.day.compareTo(b.day));
		return infos;
	}
}
