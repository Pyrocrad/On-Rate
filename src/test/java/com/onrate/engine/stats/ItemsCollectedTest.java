package com.onrate.engine.stats;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

/** Items collected: different items you have against the average player, and the kills for all of them. */
public class ItemsCollectedTest
{
	private static RowStats item(double rate, double expected, int received)
	{
		return new RowStats("item", "item", rate, expected, received, false);
	}

	@Test
	public void eachItemCountsOnceByItsChanceSoFar()
	{
		RowStats d = RowStats.collected(Arrays.asList(item(0.01, 1.0, 3), item(0.005, 0.5, 0)));
		assertEquals(1, d.getReceived());
		assertEquals(2, (int) d.getRate());
		assertEquals(2 - Math.exp(-1) - Math.exp(-0.5), d.getExpected(), 1e-9);
	}

	@Test
	public void killsForAllMatchesTheExactFormula()
	{
		// Zulrah's 7 items; the exact answer comes from adding 1 / (sum of rates) over every group of items,
		// plus for odd-sized groups and minus for even ones
		double[] rates = {1 / 512.0, 1 / 512.0, 1 / 512.0, 1 / 6553.6, 1 / 6553.6, 1 / 3000.0, 1 / 4000.0};
		List<RowStats> items = new ArrayList<>();
		for (double rate : rates)
		{
			items.add(item(rate, 0, 0));
		}
		double exact = 0;
		for (int mask = 1; mask < 1 << rates.length; mask++)
		{
			double sum = 0;
			for (int i = 0; i < rates.length; i++)
			{
				sum += (mask >> i & 1) == 1 ? rates[i] : 0;
			}
			exact += (Integer.bitCount(mask) % 2 == 1 ? 1 : -1) / sum;
		}
		assertEquals(10_993.7, exact, 0.1);
		assertEquals(exact, RowStats.killsForAll(items), 1);
		// one item: its plain average
		assertEquals(512, RowStats.killsForAll(Collections.singletonList(item(1 / 512.0, 0, 0))), 0.1);
	}

	@Test
	public void noAnswerWithoutRates()
	{
		assertTrue(Double.isNaN(RowStats.killsForAll(Collections.emptyList())));
		assertTrue(Double.isNaN(RowStats.killsForAll(Arrays.asList(item(0.01, 0, 0), item(0, 0, 0)))));
	}

	@Test
	public void finishingTheLogIsJudgedLikeEkc()
	{
		// two items with ln 2 expected each: each is had by half of players, both by a quarter
		double half = Math.log(2);
		List<RowStats> two = Arrays.asList(item(0.001, half, 0), item(0.001, half, 1));
		assertEquals(0.25, RowStats.chanceAll(two, 1), 1e-9);
		// at half your kill count: 1 - 2^-0.5 each
		double atHalf = 1 - Math.pow(2, -0.5);
		assertEquals(atHalf * atHalf, RowStats.chanceAll(two, 0.5), 1e-9);
		// not done while 3 in 4 aren't done either: the middle of them, a bit dry
		assertEquals(0.375, RowStats.finishLuck(false, 0.25), 1e-9);
		// done at a kill count where a quarter of players are done: quicker than 3 in 4, spooned
		assertEquals(0.875, RowStats.finishLuck(true, 0.25), 1e-9);
		// early in the log almost nobody is done, so not done is on rate
		assertEquals(0.495, RowStats.finishLuck(false, 0.01), 1e-9);
	}
}
