package com.onrate.engine.stats;

import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

import com.onrate.engine.math.Luck;
import com.onrate.engine.math.Poisson;

/**
 * Numbers for one row in the panel.
 */
public class RowStats
{
	@Getter private final String label;
	@Getter private final String iconItem;
	@Getter private double rate;
	@Getter private final double expected;
	@Getter private final int received;
	@Getter private final boolean any;
	@Getter private boolean once;
	@Getter private int cap;
	@Getter private Integer streak;
	@Getter private boolean streakExact;
	/** Fewest and most kills between two drops On Rate saw, or null. */
	@Getter private Integer fastest;
	@Getter private Integer longest;
	@Getter private double driestMultiple = Double.NaN;
	@Getter private String driestItem;
	private String mark = "";
	/** Not counted yet: the boss's totals leave it out until the player enters a kill count (Immaculate mole skin). */
	@Setter private boolean waiting;
	/** How the expected count is made up (see {@link Parts}), or null for a single plain count. */
	@Getter private Parts parts;
	/** Set on a copy made for a list ordered by something else (see {@link #withDisplayLuck}). */
	private Double luckOverride;

	/**
	 * What a total (the "Any" row, the account, a drop with a sure copy) is made of: copies that
	 * drop for certain, a part with no limit, and items of which only a few copies count, each
	 * with its uncapped expected. Its luck and chance come from these, not from a Poisson of the
	 * total: a pet's "have it or not" isn't Poisson, nor is a sure copy.
	 */
	public static final class Parts
	{
		private int sure;
		private double plain;
		private final List<Double> cappedMeans = new ArrayList<>();
		private final List<Integer> caps = new ArrayList<>();
		/** Items sure on one kill for a player with none yet: {kills, rate, kill with the guarantee}. */
		private final List<double[]> guaranteed = new ArrayList<>();

		/** {@code count} copies that drop for certain. */
		public Parts addSure(int count)
		{
			sure += count;
			return this;
		}

		/** Expected copies with no limit. */
		public Parts addPlain(double expected)
		{
			plain += expected;
			return this;
		}

		/**
		 * An item rolled at {@code rate} per kill that is sure on kill {@code at} for a player with
		 * none yet (Vorkath's head on the 50th), seen after {@code kills} kills.
		 */
		public Parts addGuaranteed(double kills, double rate, int at)
		{
			guaranteed.add(new double[]{kills, rate, at});
			return this;
		}

		/** An item of which at most {@code cap} copies count, with its uncapped expected. */
		public Parts addCapped(double expected, int cap)
		{
			cappedMeans.add(expected);
			caps.add(cap);
			return this;
		}

		/** Everything a row stands for: its own parts, or else its plain or capped count. */
		public Parts add(RowStats row)
		{
			if (row.parts != null)
			{
				sure += row.parts.sure;
				plain += row.parts.plain;
				cappedMeans.addAll(row.parts.cappedMeans);
				caps.addAll(row.parts.caps);
				guaranteed.addAll(row.parts.guaranteed);
			}
			else if (row.cap > 0)
			{
				addCapped(row.expected, row.cap);
			}
			else
			{
				addPlain(row.expected);
			}
			return this;
		}

		/** Expected copies that count. */
		public double expected()
		{
			double total = sure + plain + guaranteedTotal();
			for (int i = 0; i < caps.size(); i++)
			{
				total += Poisson.expectedCapped(cappedMeans.get(i), caps.get(i));
			}
			return total;
		}

		/** Expected copies if nothing were capped: what the drop rates add up to. */
		double uncapped()
		{
			double total = sure + plain + guaranteedTotal();
			for (double m : cappedMeans)
			{
				total += m;
			}
			return total;
		}

		private double guaranteedTotal()
		{
			double total = 0;
			for (double[] g : guaranteed)
			{
				total += Poisson.guaranteedExpected(g[0], g[1], (int) g[2]);
			}
			return total;
		}

		/** True once a player with none is bound to have one: some guaranteed kill has passed. */
		private boolean certain()
		{
			for (double[] g : guaranteed)
			{
				if (g[0] >= g[2])
				{
					return true;
				}
			}
			return sure > 0;
		}

		double[] shares(int received)
		{
			double[] means = new double[cappedMeans.size()];
			int[] limits = new int[caps.size()];
			for (int i = 0; i < means.length; i++)
			{
				means[i] = cappedMeans.get(i);
				limits[i] = caps.get(i);
			}
			return Poisson.sharesSum(received, sure, plain, means, limits, guaranteed);
		}
	}

	public RowStats(String label, String iconItem, double rate, double expected, int received, boolean any)
	{
		this.label = label;
		this.iconItem = iconItem;
		this.rate = rate;
		this.expected = expected;
		this.received = received;
		this.any = any;
	}

	/**
	 * Marks this row as an item the collection log counts at most once (a pet, a prayer
	 * scroll). The expected number stays as is; luck becomes "have it or not".
	 */
	public RowStats once(int receivedCapped)
	{
		return capped(1, receivedCapped);
	}

	/**
	 * Marks this row as counting at most {@code cap} copies (the two Royal Titans prayer
	 * scrolls in one row). Luck tops out once you have them all.
	 */
	public RowStats capped(int cap, int receivedCapped)
	{
		RowStats copy = new RowStats(label, iconItem, rate, expected, receivedCapped, any);
		copy.once = cap == 1;
		copy.cap = cap;
		copy.streak = streak;
		copy.streakExact = streakExact;
		copy.fastest = fastest;
		copy.longest = longest;
		copy.parts = parts;
		return copy;
	}

	/**
	 * A copy that reports {@code luck} (NaN for none) as its luck, for a list ordered by something
	 * other than uniques (GP value): its word, dot and colour then follow that. The row's numbers
	 * and the shares behind its hover stay its own.
	 */
	public RowStats withDisplayLuck(double luck)
	{
		RowStats copy = new RowStats(label, iconItem, rate, expected, received, any);
		copy.once = once;
		copy.cap = cap;
		copy.streak = streak;
		copy.streakExact = streakExact;
		copy.fastest = fastest;
		copy.longest = longest;
		copy.driestMultiple = driestMultiple;
		copy.driestItem = driestItem;
		copy.mark = mark;
		copy.parts = parts;
		copy.luckOverride = luck;
		return copy;
	}

	/**
	 * Items collected: how many of these items you have at least one of, against the average player at
	 * your kill count (each item counts once, by its chance so far). The rate holds the number of items.
	 */
	public static RowStats collected(List<RowStats> items)
	{
		Parts parts = new Parts();
		int have = 0;
		for (RowStats r : items)
		{
			have += r.getReceived() > 0 ? 1 : 0;
			if (r.getChanceAtLeastOne() >= 1)
			{
				parts.addSure(1);
			}
			else
			{
				parts.addCapped(r.getUncappedExpected(), 1);
			}
		}
		return new RowStats("Items collected", null, items.size(), parts.expected(), have, true).withParts(parts);
	}

	/**
	 * The chance a player has every one of these items after {@code scale} times the kills behind their expected
	 * counts (1: by now; 0.5: at half your kill count). An item that is sure by now counts as had.
	 */
	public static double chanceAll(List<RowStats> items, double scale)
	{
		double all = 1;
		for (RowStats r : items)
		{
			all *= r.getChanceAtLeastOne() >= 1 ? 1 : Poisson.chanceAtLeastOne(r.getUncappedExpected() * scale);
		}
		return all;
	}

	/**
	 * The Green log's luck at finishing the log, from the chance to have all of it (see {@link #chanceAll}). Not done
	 * yet: the middle of the players not done either, (1 - chance) / 2. Done: the middle of the players done by then,
	 * 1 - chance / 2. So "not done" is never worse than on rate while most players aren't done either.
	 */
	public static double finishLuck(boolean done, double chance)
	{
		return done ? 1 - chance / 2 : (1 - chance) / 2;
	}

	/**
	 * The average kills to have every one of these items (what TempleOSRS calls EKC): the area under
	 * "not all of them yet", 1 - product of (1 - e^(-rate * kills)), summed in small steps. NaN when an
	 * item has no rate, or there are none.
	 */
	public static double killsForAll(List<RowStats> items)
	{
		double low = items.isEmpty() ? 0 : Double.MAX_VALUE;
		for (RowStats r : items)
		{
			low = Math.min(low, r.getRate());
		}
		if (low <= 0)
		{
			return Double.NaN;
		}
		double step = 0.01 / low;
		double sum = 0;
		// past 40 times the rarest item's average, "not all yet" is below 1 in 10^17
		for (double t = step / 2; t < 40 / low; t += step)
		{
			double all = 1;
			for (RowStats r : items)
			{
				all *= 1 - Math.exp(-r.getRate() * t);
			}
			sum += (1 - all) * step;
		}
		return sum;
	}

	/** Sets what this row's expected count is made of; its luck and chance then follow from it. */
	public RowStats withParts(Parts parts)
	{
		this.parts = parts;
		return this;
	}

	public boolean waiting()
	{
		return waiting;
	}

	/** Sets the dry streak: kills since the last copy (or since tracking began when not exact). */
	public RowStats withStreak(Integer kills, boolean exact)
	{
		this.streak = kills;
		this.streakExact = exact;
		return this;
	}

	/** Records since On Rate started: fewest and most kills between two drops (null if none). */
	public RowStats withRecords(Integer fastest, Integer longest)
	{
		this.fastest = fastest;
		this.longest = longest;
		return this;
	}

	/** For the "Any" row: the summed rate of all its items, so its streak can be expressed in rates. */
	public RowStats withRate(double rate)
	{
		this.rate = rate;
		return this;
	}

	/** For a boss row in the account overview: its driest item right now. */
	public RowStats withDriest(double multiple, String item)
	{
		this.driestMultiple = multiple;
		this.driestItem = item;
		return this;
	}

	/** The label as shown in the panel, with its mark. */
	public String getShownLabel()
	{
		return label + mark;
	}

	/** The streak in multiples of the drop rate: 1.0 means one full drop rate without a copy. */
	public double getStreakMultiple()
	{
		return streak == null ? Double.NaN : streak * rate;
	}

	/** True when you have every copy that counts (a pet you own, both titan scrolls). */
	public boolean isComplete()
	{
		return cap > 0 && received >= cap;
	}

	/**
	 * Expected copies if none were capped: kills times the drop rates. For a pet that's the
	 * pet's expected; for the "Any" row it's what "1x the unique rate" counts.
	 */
	public double getUncappedExpected()
	{
		return parts == null ? expected : parts.uncapped();
	}

	/**
	 * Chance of having had at least one by now. A cap doesn't change the chance of none, so
	 * this goes by the uncapped expected; a sure copy, or a guaranteed kill passed, makes it certain.
	 */
	public double getChanceAtLeastOne()
	{
		if (parts != null && parts.certain())
		{
			return 1;
		}
		return Poisson.chanceAtLeastOne(getUncappedExpected());
	}

	/**
	 * Luck (0..1, 0.5 = average) behind the verdict, tie-aware (see {@link Luck#tieAware}).
	 * NaN if nothing expected yet.
	 */
	public double getLuck()
	{
		if (luckOverride != null)
		{
			return luckOverride;
		}
		double[] s = getShares();
		return s == null ? Double.NaN : Luck.tieAware(s[0], s[1]);
	}

	/**
	 * Of players at the same kill count: {share with fewer, share with the same}; the rest have
	 * more. Null if nothing expected yet.
	 */
	public double[] getShares()
	{
		if (parts != null)
		{
			return parts.shares(received);
		}
		return cap > 0 ? Poisson.sharesCapped(received, expected, cap) : Poisson.shares(received, expected);
	}
}

