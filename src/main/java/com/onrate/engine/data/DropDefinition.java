package com.onrate.engine.data;


import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * One row in a boss's unique list, as read from bosses.json.
 */
public class DropDefinition
{
	@Getter private String name;
	private String label;
	@Getter private String rate;
	@Getter @Setter private Double weight;
	@Getter @Setter private String perUnique;
	/** Tombs of Amascut: lowest raid level where this unique drops normally (below it, 1 in 50 is kept). */
	@Getter @Setter private Integer minRaidLevel;
	/** A drop that is guaranteed on this kill (Vorkath's head on the 50th): that kill's roll becomes a sure drop. */
	@Getter private Integer guaranteedAt;
	/** Tombs of Amascut: weight from a raid level on (e.g. {"400": 4}); below the lowest key the normal weight. */
	private Map<String, Double> levelWeights;
	/** Items that drop in stacks: average stack size. The collection log counts items, not drops. */
	private Double stack;
	/** Most copies the collection log can count (2 for the two Royal Titans prayer scrolls). */
	private Integer max;
	/** Rate per minion kill (God Wars bodyguards), added for each minion of the boss. */
	@Getter private String minionRate;
	@Setter private List<String> match;
	@Setter private Boolean any;
	@Setter private Boolean pet;
	private Boolean clogShared;
	/** True for items you can only get once (a prayer scroll you read). Pets count as once too. */
	private Boolean once;
	/** True when this drop does not scale with damage share at team bosses (e.g. Bran). */
	private Boolean noShare;
	/** Other monsters that drop this item, whose drops the collection log counts here too. */
	@Getter private String alsoFrom;
	/** What an untradeable item is worth, from tradeable ones ("Noxious halberd / 3"). See {@link ValueFormula}. */
	@Getter private String valueFrom;
	/** A line for the item's hover about how it drops (e.g. no repeats until you have all four). */
	@Getter private String note;
	/**
	 * A row of different items that come one per drop, in a fixed order (the Hydra's eye, fang and heart):
	 * the collection log needs this many drops of the row. Null for a normal row (one is enough).
	 */
	private Integer pieces;
	/**
	 * The item whose picture the row shows when it isn't the row's own item (the Brimstone ring for the
	 * Hydra's ring pieces). Only for drawing: prices, matching and saved settings keep the row's own name.
	 */
	private String icon;
	/** Per-level rates for delve bosses, keyed "1".."9" (9 = level 8+). */
	@Setter private Map<String, String> levelRates;
	/** Per-part rates for combined pages, keyed by part name. */
	private Map<String, String> partRates;
	/** Raid modes whose unique table differs: weight per part name. */
	private Map<String, Double> partWeights;
	/**
	 * Earlier drop rates, oldest first, each with the day it ended (a game update changed it), e.g.
	 * Belle's folly: 1/400 until 2026-02-04, then 1/256 until 2026-07-22; {@link #rate} is the rate since.
	 * Null for a drop whose rate never changed.
	 */
	private List<OldRate> oldRates;

	/** One earlier rate of a drop: the rate and the day (yyyy-MM-dd, UTC) the update ended it. */
	public static final class OldRate
	{
		private String rate;
		private String until;

		public OldRate()
		{
		}

		public OldRate(String rate, String until)
		{
			this.rate = rate;
			this.until = until;
		}

		public String rate()
		{
			return rate;
		}

		public String until()
		{
			return until;
		}
	}

	public DropDefinition()
	{
	}

	public DropDefinition(String name, String rate)
	{
		this.name = name;
		this.rate = rate;
	}

	/** Text shown in the panel: the label if set, otherwise the item name. */
	public String getDisplayName()
	{
		return label != null && !label.isEmpty() ? label : name;
	}

	/** Weight of this item in one raid mode (falls back to the normal weight). */
	public Double getWeight(String part)
	{
		if (partWeights != null && part != null && partWeights.containsKey(part))
		{
			return partWeights.get(part);
		}
		return weight;
	}

	/** This item's weight at a raid level: the entry for the highest level at or below it. */
	public Double getWeightAtLevel(int raidLevel)
	{
		Double w = weight;
		int best = Integer.MIN_VALUE;
		if (levelWeights != null)
		{
			for (Map.Entry<String, Double> e : levelWeights.entrySet())
			{
				int level = Integer.parseInt(e.getKey());
				if (level <= raidLevel && level > best)
				{
					best = level;
					w = e.getValue();
				}
			}
		}
		return w;
	}

	public boolean hasLevelWeights()
	{
		return levelWeights != null && !levelWeights.isEmpty();
	}

	/** Collection log quantity turned into a number of drops for stackable items. */
	public int dropsFromQuantity(int quantity)
	{
		if (stack == null || stack <= 1 || quantity <= 0)
		{
			return quantity;
		}
		return Math.max(1, (int) Math.round(quantity / stack));
	}

	/** The item name plus every extra name that counts for this row. */
	public List<String> getAllNames()
	{
		List<String> names = new ArrayList<>();
		names.add(name);
		if (match != null)
		{
			names.addAll(match);
		}
		return Collections.unmodifiableList(names);
	}

	/**
	 * How many drops of this row the collection log needs: 1, or the "pieces" from the data. Named without a get
	 * prefix on purpose: the parity tests compare every getter with the original's.
	 */
	public int pieces()
	{
		return pieces == null || pieces < 1 ? 1 : pieces;
	}

	/** The "icon" item (the picture the row shows instead of its own item), or null. No get prefix: see {@link #pieces()}. */
	public String iconItem()
	{
		return icon;
	}

	/** Drops of this row the collection log still needs when you have {@code received}. */
	public int piecesMissing(int received)
	{
		return Math.max(0, pieces() - Math.max(0, received));
	}

	/**
	 * The earlier rates of this drop, oldest first (empty when it never changed). Named without a get
	 * prefix on purpose: see {@link #pieces()}.
	 */
	public List<OldRate> oldRates()
	{
		return oldRates == null ? Collections.emptyList() : Collections.unmodifiableList(oldRates);
	}

	/** For tests: sets the earlier rates. */
	public void oldRates(List<OldRate> rates)
	{
		this.oldRates = rates;
	}

	public boolean hasLevelRates()
	{
		return levelRates != null && !levelRates.isEmpty();
	}

	/** Rate text for a delve level, or null if the item can't drop there. */
	public String getLevelRate(int level)
	{
		return levelRates == null ? null : levelRates.get(String.valueOf(level));
	}

	/** Rate text for one part of a combined page, or null if that part doesn't drop it. */
	public String getPartRate(String part)
	{
		return partRates == null ? null : partRates.get(part);
	}

	public boolean hasPartRates()
	{
		return partRates != null && !partRates.isEmpty();
	}

	public boolean countsTowardAny()
	{
		return any == null || any;
	}

	public boolean isPet()
	{
		return pet != null && pet;
	}

	/**
	 * Items the collection log counts at most once: pets (duplicates aren't logged) and
	 * items that stop dropping after the first, like Royal Titans prayer scrolls.
	 */
	public boolean isOnce()
	{
		return isPet() || (once != null && once);
	}

	/**
	 * Most copies that count: 1 for pets and once-only items, the "max" from the data for a
	 * row of several once-only items (the two Royal Titans scrolls), 0 for no limit.
	 */
	public int getMax()
	{
		if (isOnce())
		{
			return 1;
		}
		return max == null ? 0 : max;
	}

	public boolean isNoShare()
	{
		return noShare != null && noShare;
	}

	public boolean isClogSharedFlag()
	{
		return clogShared != null && clogShared;
	}
}

