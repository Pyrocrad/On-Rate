package com.expecteddrops.ui;

import com.expecteddrops.ExpectedDropsPlugin;
import com.onrate.engine.data.BossCatalog;
import com.onrate.engine.stats.BossStats;
import com.onrate.engine.stats.RowStats;
import com.onrate.engine.stats.SharedPool;
import com.onrate.engine.tracking.Tracker;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/** The "also drops from" note in the hover of an item and of a shared item. */
public class AlsoFromNoteTest
{
	private static Tracker tracker() throws Exception
	{
		try (Reader reader = com.onrate.engine.data.Bundled.reader("bosses.json"))
		{
			Tracker tracker = new Tracker(BossCatalog.load(new Gson(), reader));
			tracker.setSettings(raid -> 0.03);
			return tracker;
		}
	}

	private static String itemTip(RowStats row, BossStats stats) throws Exception
	{
		Method m = ExpectedDropsPanel.class.getDeclaredMethod("tooltip", RowStats.class, BossStats.class, String.class,
			java.util.List.class, com.onrate.engine.stats.ItemTime.class, java.util.List.class);
		m.setAccessible(true);
		return (String) m.invoke(null, row, stats, "kill", java.util.Collections.emptyList(), null, java.util.Collections.emptyList());
	}

	private static String poolTip(SharedPool pool) throws Exception
	{
		Method m = ExpectedDropsPanel.class.getDeclaredMethod("poolTooltip", SharedPool.class, RowStats.class, boolean.class);
		m.setAccessible(true);
		return (String) m.invoke(null, pool, pool.toRow(), ExpectedDropsPanel.hasSplitMenu(pool, true));
	}

	@Test
	public void anItemOtherMonstersDropOffersToLeaveItOut() throws Exception
	{
		Tracker tracker = tracker();
		Map<String, Integer> page = new LinkedHashMap<>();
		page.put("Kraken tentacle", 3);
		tracker.onClogPage("Kraken", Collections.singletonList("Kraken kills: 800"), page);
		BossStats stats = tracker.stats("Kraken", raid -> 0.03);
		String tentacle = null;
		String jar = null;
		for (RowStats row : stats.getRows())
		{
			if (row.getLabel().equals("Kraken tentacle"))
			{
				tentacle = itemTip(row, stats);
			}
			else if (row.getLabel().equals("Jar of dirt"))
			{
				jar = itemTip(row, stats);
			}
		}
		assertTrue(tentacle, tentacle.contains("Also drops from cave krakens, and the collection log counts those too."));
		assertTrue(tentacle.contains("Right-click to leave it out."));
		assertFalse(jar, jar.contains("Also drops from"));
	}

	@Test
	public void aSharedItemOtherMonstersDropSaysItCanLookLuckier() throws Exception
	{
		Tracker tracker = tracker();
		boolean seen = false;
		for (SharedPool pool : tracker.sharedPools(raid -> 0.03))
		{
			String tip = poolTip(pool);
			if (pool.getItemName().equals("Dragon chainbody"))
			{
				assertTrue(tip, tip.contains("Also drops from dust devils and smoke devils, and the collection log counts "
					+ "those too, so this can look luckier than it is."));
				// shared items have no right-click to leave them out
				assertFalse(tip.contains("Right-click"));
				seen = true;
			}
			else if (pool.getItemName().equals("Dragon pickaxe"))
			{
				assertFalse(tip, tip.contains("Also drops from"));
			}
		}
		assertTrue(seen);
	}

	@Test
	public void aSharedItemHoverOnlyMentionsRightClickWhenTheMenuIsThere() throws Exception
	{
		Tracker tracker = tracker();
		Method m = ExpectedDropsPanel.class.getDeclaredMethod("poolTooltip", SharedPool.class, RowStats.class, boolean.class);
		m.setAccessible(true);
		for (SharedPool pool : tracker.sharedPools(raid -> 0.03))
		{
			String without = (String) m.invoke(null, pool, pool.toRow(), false);
			assertFalse(pool.getItemName(), without.contains("Right-click"));
			String with = (String) m.invoke(null, pool, pool.toRow(), ExpectedDropsPanel.hasSplitMenu(pool, true));
			assertEquals(pool.getItemName(), ExpectedDropsPanel.hasSplitMenu(pool, true), with.contains("Right-click"));
			if (pool.getOlderCopies() > 0 && pool.isSplittable() && pool.getKey() != null)
			{
				// older copies need somewhere to go
				assertFalse(ExpectedDropsPanel.hasSplitMenu(pool, false));
			}
		}
	}

	@Test
	public void theAnyUniqueRowHasNoLeaveOutMenu() throws Exception
	{
		Tracker tracker = tracker();
		BossStats stats = tracker.stats("Kraken", raid -> 0.03);
		assertFalse(ExpectedDropsPanel.hasLeaveOutMenu(stats.getAnyRow()));
		for (RowStats row : stats.getRows())
		{
			assertEquals(row.getLabel(), row.getIconItem() != null, ExpectedDropsPanel.hasLeaveOutMenu(row));
		}
	}
}
