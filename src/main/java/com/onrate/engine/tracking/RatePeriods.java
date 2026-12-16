package com.onrate.engine.tracking;

import com.onrate.engine.data.DropDefinition;
import com.onrate.engine.math.Rates;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Drops whose rate a game update changed (Belle's folly: 1/400, then 1/256 from 4 Feb 2026, then 1/75
 * from 22 Jul 2026): each kill counts at the rate of its day.
 * <p>
 * Kills On Rate saw have a date. The kills from before On Rate (up to the kill count it first saw) don't:
 * the kill count on the day of a change is then the player's estimate, or unknown. Unknown, the kills
 * could be from any period, so a boss page shows the range (all of them at the slowest rate to all at the
 * fastest) and the account overview leaves that drop out. Pure functions, no RuneLite.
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
		MOST
	}

	/** One change of a drop's rate, with what is known about the kill count on its day. Fields only: the panel reads them. */
	public static final class Change
	{
		/** The day of the update (yyyy-MM-dd) and the item whose rate changed (as the panel shows it). */
		public final String day, item;
		/** The rates before and from the update on, as text ("1/400"). */
		public final String before, after;
		/** The kill count on that day as On Rate saw it, and the player's estimate; null when not known. */
		public final Integer seenKc, estimate;
		/** Kills from before On Rate: the most an estimate can be. */
		public final int olderKills;

		Change(String day, String item, String before, String after, BossProgress p, int kc)
		{
			this.day = day;
			this.item = item;
			this.before = before;
			this.after = after;
			olderKills = p == null || p.trackingStartKc == null ? kc : Math.max(0, Math.min(p.trackingStartKc, kc));
			// the highest count of a dated kill before that day: On Rate was running then
			long millis = LocalDate.parse(day).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
			int best = -1;
			for (KillEntry k : p == null || p.kills == null ? new ArrayList<KillEntry>() : p.kills)
			{
				if (k.time > 0 && k.time < millis)
				{
					best = Math.max(best, k.kc);
				}
			}
			seenKc = best >= 0 ? best : null;
			estimate = p == null || p.kcAtChange == null ? null : p.kcAtChange.get(day);
		}

		/** The drop was added that day: it didn't drop before. */
		public boolean added()
		{
			return Rates.parse(before) == 0;
		}

		/** Neither seen nor estimated: the older kills could be on either side of this day. */
		boolean open()
		{
			return seenKc == null && estimate == null;
		}
	}

	/** The changes of one drop's rate, oldest first (none when it never changed). */
	static List<Change> changes(DropDefinition drop, BossProgress p, int kc)
	{
		List<Change> changes = new ArrayList<>();
		List<DropDefinition.OldRate> old = drop.oldRates();
		for (int i = 0; i < old.size() && drop.getRate() != null; i++)
		{
			changes.add(new Change(old.get(i).until, drop.getDisplayName(), old.get(i).rate,
				i + 1 < old.size() ? old.get(i + 1).rate : drop.getRate(), p, kc));
		}
		return changes;
	}

	/** True for a drop added to the boss in a later update (its first old rate is 0): the Immaculate mole skin. */
	static boolean addedLater(DropDefinition drop)
	{
		return !drop.oldRates().isEmpty() && Rates.parse(drop.oldRates().get(0).rate) == 0;
	}

	/** True when some kill count at a change of this drop is unknown and there are older kills it matters for. */
	public static boolean open(DropDefinition drop, BossProgress p, int kc)
	{
		for (Change c : changes(drop, p, kc))
		{
			if (c.open() && c.olderKills > 0)
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * This drop's kills as kills at its current rate: each kill weighted by the rate of its period over the
	 * current rate (a kill at 1/400 counts 75/400 of one at 1/75). An unknown kill count at a change lies
	 * between the known ones around it; {@code mode} takes the end that gives the fewest or the most.
	 * {@code kc} when the rate never changed.
	 */
	public static double weightedKills(DropDefinition drop, BossProgress p, int kc, Mode mode)
	{
		List<Change> changes = changes(drop, p, kc);
		double current = Rates.parse(drop.getRate());
		if (changes.isEmpty() || kc <= 0 || current <= 0)
		{
			return Math.max(0, kc);
		}
		int older = changes.get(0).olderKills;
		// every unknown count at its lowest (0 or the known one before it), then at its highest
		double[] ends = new double[2];
		for (int end = 0; end < 2; end++)
		{
			double total = 0;
			int start = 0;
			for (int i = 0; i < changes.size(); i++)
			{
				Change c = changes.get(i);
				int at;
				if (!c.open())
				{
					// an estimate is for the kills from before On Rate: it can't be past where it started
					at = c.seenKc != null ? c.seenKc : Math.min(c.estimate, older);
				}
				else if (end == 0)
				{
					at = start;
				}
				else
				{
					at = older;
					for (int j = i + 1; j < changes.size(); j++)
					{
						Change n = changes.get(j);
						at = n.open() ? at : Math.min(at, n.seenKc != null ? n.seenKc : n.estimate);
					}
				}
				at = Math.min(kc, Math.max(start, at));
				total += (at - start) * Rates.parse(c.before) / current;
				start = at;
			}
			ends[end] = total + kc - start;
		}
		return mode == Mode.MOST ? Math.max(ends[0], ends[1]) : Math.min(ends[0], ends[1]);
	}
}
