package com.expecteddrops.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.onrate.engine.data.Bundled;
import com.onrate.engine.stats.AccountStats;
import com.onrate.engine.stats.BossStats;
import com.onrate.engine.stats.RaidSettings;
import com.onrate.engine.stats.RowStats;
import com.onrate.engine.tracking.Tracker;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.Before;
import org.junit.Test;

/**
 * The box under the verdict that asks about the kills from before On Rate: the kill count on the day an item was
 * added (Immaculate mole skin, Steel ring) or its rate changed (Belle's folly), and the older teams at a group boss.
 */
public class AskBoxTest
{
	private static final RaidSettings RAIDS = raid -> 0;
	private static final String SKIN = "Immaculate mole skin";
	private static final String MOLE_DAY = "2026-05-13";

	static
	{
		com.onrate.engine.data.KillTimes.bundled(new Gson());
		com.onrate.engine.data.LadlorChart.bundled(new Gson());
	}

	private Tracker tracker;

	@Before
	public void setUp()
	{
		tracker = new Tracker(Bundled.catalog(new Gson()));
		tracker.setSettings(RAIDS);
	}

	private void log(String boss, int kc, Object... items)
	{
		Map<String, Integer> page = new LinkedHashMap<>();
		for (int i = 0; i < items.length; i += 2)
		{
			page.put((String) items[i], (Integer) items[i + 1]);
		}
		tracker.onClogPage(boss, Collections.singletonList(boss + " kills: " + kc), page);
	}

	private void kill(String boss, int kc, long when)
	{
		tracker.onChatMessage("Your " + boss + " kill count is: <col=ff0000>" + kc + "</col>.", when);
	}

	private static RowStats row(BossStats s, String label)
	{
		return s.getRows().stream().filter(r -> r.getLabel().equals(label)).findFirst().get();
	}

	private RowStats account(String boss)
	{
		AccountStats account = tracker.accountStats(RAIDS);
		return account.getRows().stream().filter(r -> r.getLabel().equals(boss)).findFirst().orElse(null);
	}

	/** Every visible label and button text of a boss page. */
	private List<String> page(String boss, ItemView view) throws Exception
	{
		List<String> texts = new ArrayList<>();
		SwingUtilities.invokeAndWait(() ->
		{
			ExpectedDropsPanel panel = new ExpectedDropsPanel(tracker, null, () -> RAIDS, s -> -1, () -> { },
				s -> 0L, () -> new ViewOptions(view, false, false, false, false, true));
			panel.setSize(225, 3000);
			panel.showBoss(boss);
			panel.refresh();
			collect(panel, texts);
		});
		return texts;
	}

	@Test
	public void aWaitingItemHasNoGpValueYet() throws Exception
	{
		log("Giant Mole", 1300, SKIN, 1, "Baby mole", 0);
		ExpectedDropsPanel panel = new ExpectedDropsPanel(tracker, null, () -> RAIDS, s -> -1, () -> { },
			s -> s.equals(SKIN) ? 1_000_000L : 0L, () -> new ViewOptions(ItemView.TARGET_BARS, true, false, false, false, true));
		java.lang.reflect.Method m = ExpectedDropsPanel.class.getDeclaredMethod("bossValueOf", BossStats.class);
		m.setAccessible(true);
		assertNull(m.invoke(panel, tracker.stats("Giant Mole", RAIDS)));
		tracker.setKcAtChange("Giant Mole", MOLE_DAY, 1150);
		assertEquals(3_000_000, ((double[]) m.invoke(panel, tracker.stats("Giant Mole", RAIDS)))[1], 1);
	}

	private static void collect(Container c, List<String> out)
	{
		for (Component child : c.getComponents())
		{
			if (!child.isVisible())
			{
				continue;
			}
			String text = child instanceof JLabel ? ((JLabel) child).getText() : child instanceof JButton ? ((JButton) child).getText() : null;
			if (text != null)
			{
				out.add(text.replaceAll("<[^>]*>", "").trim());
			}
			if (child instanceof Container)
			{
				collect((Container) child, out);
			}
		}
	}

	private static boolean any(List<String> texts, String part)
	{
		return texts.stream().anyMatch(t -> t.contains(part));
	}

	@Test
	public void theMoleSkinWaitsForTheKillCount() throws Exception
	{
		log("Giant Mole", 1300, SKIN, 1, "Baby mole", 0);
		BossStats s = tracker.stats("Giant Mole", RAIDS);
		assertNull("no range", s.rangeHigh());
		assertTrue(row(s, SKIN).waiting());
		assertEquals("still shown as got", 1, row(s, SKIN).getReceived());
		assertEquals(0, s.getAnyRow().getReceived());
		assertEquals(1 - Math.exp(-1300 / 3000.0), s.getAnyRow().getExpected(), 1e-9);
		assertEquals(0, account("Giant Mole").getReceived());
		for (ItemView view : ItemView.values())
		{
			List<String> texts = page("Giant Mole", view);
			assertTrue(any(texts, SKIN + " only drops since 13 May 2026. It isn't counted until you enter your kc."));
			assertTrue(texts.contains("Kc on 13 May 2026") && texts.contains("Enter") && texts.contains("1 got"));
		}
		assertTrue(tracker.bossesToAsk().contains("Giant Mole"));

		tracker.setKcAtChange("Giant Mole", MOLE_DAY, 1150);
		s = tracker.stats("Giant Mole", RAIDS);
		assertFalse(row(s, SKIN).waiting());
		assertEquals(150 / 50.0, row(s, SKIN).getExpected(), 1e-9);
		assertEquals(1, s.getAnyRow().getReceived());
		List<String> texts = page("Giant Mole", ItemView.TARGET_BARS);
		assertTrue(texts.contains("Kc on 13 May 2026: 1,150") && texts.contains("Change"));
		assertFalse(any(texts, "isn't counted until"));
		assertFalse(tracker.bossesToAsk().contains("Giant Mole"));
	}

	@Test
	public void aDryStreakCountsFromTheDayTheItemWasAdded()
	{
		log("Giant Mole", 1300, SKIN, 0, "Baby mole", 0);
		assertFalse(row(tracker.stats("Giant Mole", RAIDS), SKIN).isStreakExact());
		tracker.setKcAtChange("Giant Mole", MOLE_DAY, 1150);
		assertEquals(150, (int) row(tracker.stats("Giant Mole", RAIDS), SKIN).getStreak());
	}

	@Test
	public void theSteelRingWaitsToo()
	{
		log("Deranged Archaeologist", 900, "Steel ring", 2);
		assertTrue(row(tracker.stats("Deranged Archaeologist", RAIDS), "Steel ring").waiting());
		tracker.setKcAtChange("Deranged Archaeologist", "2025-06-25", 769);
		assertEquals(3, row(tracker.stats("Deranged Archaeologist", RAIDS), "Steel ring").getExpected(), 1e-9);
	}

	@Test
	public void gryphonKeepsItsRangeAndAsksForBothDays() throws Exception
	{
		log("Shellbane Gryphon", 1480, "Belle's folly (tarnished)", 4);
		List<String> texts = page("Shellbane Gryphon", ItemView.TARGET_BARS);
		assertTrue(any(texts, "got more common twice. Enter your kc for one clear verdict."));
		assertTrue(texts.contains("Kc on 4 Feb 2026") && texts.contains("Kc on 22 Jul 2026"));
		assertFalse(texts.contains("RATE CHANGES"));
	}

	@Test
	public void nexHasNoVerdictUntilTheTeamsAreKnown() throws Exception
	{
		log("Nex", 1300, "Zaryte vambraces", 5, "Nihil horn", 4);
		for (ItemView view : ItemView.values())
		{
			List<String> texts = page("Nex", view);
			assertTrue(texts.contains("Team size?") && texts.contains("9 got") && texts.contains("5 got"));
			assertTrue(any(texts, "but not for your 1,300 older kills."));
			assertTrue(texts.contains("Your teams") && texts.contains("Enter"));
			assertFalse(any(texts, "Very dry") || any(texts, "Extremely dry"));
		}
		assertNull("not in the overview yet", account("Nex"));
		assertTrue(tracker.bossesToAsk().contains("Nex"));
		assertFalse(tracker.accountStats(RAIDS).getUnsynced().contains("Nex"));

		// 100 solo, 300 duo, 300 trio, 250 in teams of 4 to 6, the other 350 at masses
		double share = ExpectedDropsPanel.teamShare(1300, new int[]{100, 300, 300, 250});
		assertEquals((100 + 150 + 100 + 50 + 350 / 30.0) / 1300, share, 1e-9);
		tracker.setOlderShare("Nex", share);
		List<String> texts = page("Nex", ItemView.TARGET_BARS);
		assertTrue(texts.toString(), texts.contains("Older kills count as 412 solo") && texts.contains("Change"));
		assertFalse(texts.contains("Team size?"));
		assertEquals(9, account("Nex").getReceived());
	}

	@Test
	public void aGroupBossWithoutOlderKillsAsksNothing() throws Exception
	{
		tracker.setTeamSizeDetector(() -> 3);
		kill("Nex", 1, 1_790_000_000_000L);
		assertEquals(0, tracker.olderTeamKills("Nex"));
		assertFalse(page("Nex", ItemView.TARGET_BARS).contains("Enter"));
		// Yama has its own team setting
		log("Yama", 300);
		assertEquals(0, tracker.olderTeamKills("Yama"));
	}

	@Test
	public void theRunningTripKeepsItsOwnNumbers()
	{
		log("Giant Mole", 1300, SKIN, 1, "Baby mole", 0);
		long now = 1_790_000_000_000L;
		for (int kc = 1301; kc <= 1310; kc++)
		{
			kill("Giant Mole", kc, now + kc * 60_000L);
		}
		double before = tracker.tripStats().getExpected();
		tracker.setKcAtChange("Giant Mole", MOLE_DAY, 1150);
		assertEquals(before, tracker.tripStats().getExpected(), 1e-9);
		assertEquals(0, tracker.tripStats().getReceived());
		kill("Giant Mole", 1311, now + 1311 * 60_000L);
		assertEquals(before + 1 / 50.0, tracker.tripStats().getExpected(), 1e-3);
	}

	@Test
	public void numbersAreReadFromWhatYouType()
	{
		assertEquals(1150, ExpectedDropsPanel.digits("1,150", 2000));
		assertEquals(2000, ExpectedDropsPanel.digits("99999999999", 2000));
		assertEquals(0, ExpectedDropsPanel.digits("", 2000));
		// more kills typed than there are: the split still holds
		assertEquals(0.75, ExpectedDropsPanel.teamShare(100, new int[]{100, 100, 0, 0}), 1e-9);
		assertEquals(1 / 30.0, ExpectedDropsPanel.teamShare(1300, new int[4]), 1e-9);
	}

	@Test
	public void theCorrectedRates()
	{
		com.onrate.engine.data.BossCatalog catalog = Bundled.catalog(new Gson());
		com.onrate.engine.data.BossDefinition tob = catalog.byName("Theatre of Blood");
		assertEquals(18, tob.getTotalWeight("Hard Mode"), 1e-9);
		assertEquals(19, tob.getTotalWeight("Normal"), 1e-9);
		com.onrate.engine.data.DropDefinition fang = catalog.byName("Tombs of Amascut").getDrops().stream()
			.filter(d -> d.getName().equals("Osmumten's fang")).findFirst().get();
		assertEquals(7, fang.getWeightAtLevel(300), 1e-9);
		assertEquals(6.9, fang.getWeightAtLevel(305), 1e-9);
		assertEquals(5, fang.getWeightAtLevel(375), 1e-9);
		assertEquals(3, fang.getWeightAtLevel(540), 1e-9);
		// the Hueycoatl's pet is shared like its uniques, and one hide drop is 3 hides
		Map<String, Integer> page = new LinkedHashMap<>();
		page.put("Hueycoatl hide", 30);
		page.put("Huberte", 0);
		tracker.onClogPage("The Hueycoatl", Collections.singletonList("Hueycoatl kills: 400"), page);
		tracker.setOlderShare("Hueycoatl", 0.5);
		BossStats s = tracker.stats("Hueycoatl", RAIDS);
		assertEquals(10, row(s, "Hueycoatl hide").getReceived());
		assertEquals(0.5, row(s, "Huberte").getExpected() * catalogRate(catalog) / 400, 1e-9);
	}

	/** 1 / the pet's rate. */
	private static double catalogRate(com.onrate.engine.data.BossCatalog catalog)
	{
		return 1 / com.onrate.engine.math.Rates.parse(catalog.byName("Hueycoatl").getDrops().stream()
			.filter(d -> d.getName().equals("Huberte")).findFirst().get().getRate());
	}
}
