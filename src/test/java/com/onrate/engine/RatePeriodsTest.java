package com.onrate.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.onrate.engine.data.Bundled;
import com.onrate.engine.stats.AccountStats;
import com.onrate.engine.stats.BossStats;
import com.onrate.engine.stats.RaidSettings;
import com.onrate.engine.stats.RowStats;
import com.onrate.engine.tracking.RatePeriods;
import com.onrate.engine.tracking.Tracker;
import com.onrate.engine.tracking.TrackerState;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/**
 * Belle's folly at the Shellbane Gryphon: 1/400 until 4 Feb 2026, 1/256 until 22 Jul 2026, 1/75 since.
 * Kills On Rate saw count at the rate of their day; the kills from before On Rate give a range on the
 * boss page and are left out of the account overview, until the player estimates their kill count
 * on the days of the changes.
 */
public class RatePeriodsTest
{
	private static final String BOSS = "Shellbane Gryphon";
	private static final String BELLE = "Belle's folly (tarnished)";
	private static final RaidSettings RAIDS = raid -> 0;
	private static final double JAR = 1 / 2000.0;
	private static final double GULL = 1 / 3000.0;
	private static final long NOV = day("2026-11-01");
	/** Jar of feathers and the Gull over all 1,544 kills (the Gull is a pet: have it or not). */
	private static final double OTHERS = 1544 * JAR + 1 - Math.exp(-1544 * GULL);

	private Tracker tracker;

	private static long day(String d)
	{
		return LocalDate.parse(d).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
	}

	@Before
	public void setUp()
	{
		tracker = new Tracker(Bundled.catalog(new Gson()));
		tracker.setSettings(RAIDS);
	}

	/** The log page: {@code kc} kills and {@code belles} Belle's folly, all from before On Rate. */
	private void logPage(int kc, int belles)
	{
		Map<String, Integer> items = new LinkedHashMap<>();
		items.put(BELLE, belles);
		items.put("Jar of feathers", 0);
		items.put("Gull", 0);
		tracker.onClogPage(BOSS, Collections.singletonList(BOSS + " kills: " + kc), items);
	}

	private void kill(int kc, long when)
	{
		tracker.onChatMessage("Your " + BOSS + " kill count is: <col=ff0000>" + kc + "</col>.", when);
	}

	private static RowStats belle(BossStats s)
	{
		return s.getRows().stream().filter(r -> r.getLabel().startsWith("Belle")).findFirst().get();
	}

	private RowStats accountRow()
	{
		AccountStats account = tracker.accountStats(RAIDS);
		return account.getRows().stream().filter(r -> r.getLabel().equals(BOSS)).findFirst().orElse(null);
	}

	/** 1,480 kills from before On Rate (4 Belle's folly), then 64 that On Rate saw in November. */
	private void playExample()
	{
		logPage(1480, 4);
		for (int kc = 1481; kc <= 1544; kc++)
		{
			kill(kc, NOV + kc * 60_000L);
		}
	}

	@Test
	public void olderKillsGiveARangeOnTheBossPage()
	{
		playExample();
		BossStats low = tracker.stats(BOSS, RAIDS);
		assertEquals(1544, low.getKillCount());
		assertEquals(1480 / 400.0 + 64 / 75.0, belle(low).getExpected(), 1e-9);
		BossStats high = low.rangeHigh();
		assertNotNull(high);
		assertEquals(1544 / 75.0, belle(high).getExpected(), 1e-9);
		// Jar of feathers and the Gull never changed: the same at both ends
		assertEquals(1480 / 400.0 + 64 / 75.0 + OTHERS, low.getAnyRow().getExpected(), 1e-9);
		assertEquals(1544 / 75.0 + OTHERS, high.getAnyRow().getExpected(), 1e-9);
		assertEquals(4, low.getAnyRow().getReceived());
		assertEquals(4, high.getAnyRow().getReceived());
	}

	@Test
	public void theOverviewCountsOnlyTheKillsOnRateSaw()
	{
		playExample();
		RowStats row = accountRow();
		assertNotNull(row);
		// Belle's folly: the 64 kills since November at 1/75, none of them gave one; the rest of the boss uses every kill
		assertEquals(64 / 75.0 + OTHERS, row.getExpected(), 1e-9);
		assertEquals(0, row.getReceived());
	}

	@Test
	public void estimatesSplitTheOlderKillsAndEndTheRange()
	{
		playExample();
		tracker.setKcAtChange(BOSS, "2026-02-04", 600);
		tracker.setKcAtChange(BOSS, "2026-07-22", 1150);
		BossStats s = tracker.stats(BOSS, RAIDS);
		assertNull(s.rangeHigh());
		double belle = 600 / 400.0 + 550 / 256.0 + 394 / 75.0;
		assertEquals(belle, belle(s).getExpected(), 1e-9);
		// and the overview counts every kill again, with all 4
		RowStats row = accountRow();
		assertEquals(belle + OTHERS, row.getExpected(), 1e-9);
		assertEquals(4, row.getReceived());
	}

	@Test
	public void oneEstimateNarrowsTheRange()
	{
		playExample();
		tracker.setKcAtChange(BOSS, "2026-07-22", 1150);
		BossStats low = tracker.stats(BOSS, RAIDS);
		assertNotNull(low.rangeHigh());
		// before 22 Jul: 1/400 to 1/256; after it 1/75
		assertEquals(1150 / 400.0 + 394 / 75.0, belle(low).getExpected(), 1e-9);
		assertEquals(1150 / 256.0 + 394 / 75.0, belle(low.rangeHigh()).getExpected(), 1e-9);
	}

	@Test
	public void anEstimateCantGoPastTheKillsFromBeforeOnRate()
	{
		playExample();
		tracker.setKcAtChange(BOSS, "2026-02-04", 5000);
		tracker.setKcAtChange(BOSS, "2026-07-22", 9000);
		BossStats s = tracker.stats(BOSS, RAIDS);
		assertNull(s.rangeHigh());
		assertEquals(1480 / 400.0 + 64 / 75.0, belle(s).getExpected(), 1e-9);
	}

	@Test
	public void killsOnRateSawBeforeAChangeFixItsKillCount()
	{
		logPage(100, 0);
		// On Rate ran before 22 Jul: kills 101-200 in June, 201-300 in August
		for (int kc = 101; kc <= 200; kc++)
		{
			kill(kc, day("2026-06-01") + kc * 60_000L);
		}
		for (int kc = 201; kc <= 300; kc++)
		{
			kill(kc, day("2026-08-01") + kc * 60_000L);
		}
		List<RatePeriods.ChangeInfo> changes = tracker.rateChanges(BOSS);
		assertEquals(2, changes.size());
		assertEquals("2026-02-04", changes.get(0).day());
		assertNull(changes.get(0).seenKc());
		assertEquals(Integer.valueOf(200), changes.get(1).seenKc());
		assertEquals(100, changes.get(1).olderKills());
		BossStats low = tracker.stats(BOSS, RAIDS);
		// the 100 older kills: 1/400 or 1/256 (4 Feb unknown); June at 1/256, August at 1/75
		assertEquals(100 / 400.0 + 100 / 256.0 + 100 / 75.0, belle(low).getExpected(), 1e-9);
		assertEquals(100 / 256.0 + 100 / 256.0 + 100 / 75.0, belle(low.rangeHigh()).getExpected(), 1e-9);
	}

	@Test
	public void aBossWhoseRatesNeverChangedHasNoRange()
	{
		tracker.onChatMessage("Your Zulrah kill count is: <col=ff0000>500</col>.", NOV);
		assertNull(tracker.stats("Zulrah", RAIDS).rangeHigh());
		assertTrue(tracker.rateChanges("Zulrah").isEmpty());
	}

	@Test
	public void estimatesAreSavedAndLoaded()
	{
		playExample();
		tracker.setKcAtChange(BOSS, "2026-02-04", 600);
		tracker.setKcAtChange(BOSS, "2026-07-22", 1150);
		Gson gson = new Gson();
		Tracker loaded = new Tracker(Bundled.catalog(gson));
		loaded.setSettings(RAIDS);
		loaded.setState(gson.fromJson(gson.toJson(tracker.getState()), TrackerState.class));
		List<RatePeriods.ChangeInfo> changes = loaded.rateChanges(BOSS);
		assertEquals(Integer.valueOf(600), changes.get(0).estimate());
		assertEquals(Integer.valueOf(1150), changes.get(1).estimate());
	}
}
