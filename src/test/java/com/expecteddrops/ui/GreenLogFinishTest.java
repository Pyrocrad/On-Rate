package com.expecteddrops.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.onrate.engine.data.BossCatalog;
import com.onrate.engine.stats.RaidSettings;
import com.onrate.engine.tracking.Tracker;
import java.awt.Component;
import java.awt.Container;
import java.io.Reader;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Test;

/** The Green log judged on finishing the log (as EKC), and the Chasing card for the last items. */
public class GreenLogFinishTest
{
	static
	{
		com.onrate.engine.data.KillTimes.bundled(new Gson());
		com.onrate.engine.data.LadlorChart.bundled(new Gson());
	}

	/** Vorkath at 4,000 kills with this many of each counted item. */
	private static Tracker vorkath(int skeletal) throws Exception
	{
		Tracker tracker;
		try (Reader reader = com.onrate.engine.data.Bundled.reader("bosses.json"))
		{
			tracker = new Tracker(BossCatalog.load(new Gson(), reader));
		}
		Map<String, Integer> items = new LinkedHashMap<>();
		items.put("Vorkath's head", 80);
		items.put("Dragonbone necklace", 4);
		items.put("Jar of decay", 1);
		items.put("Vorki", 1);
		items.put("Skeletal visage", skeletal);
		tracker.onClogPage("Vorkath", java.util.Collections.singletonList("Vorkath kills: 4000"), items);
		return tracker;
	}

	private static String page(Tracker tracker)
	{
		RaidSettings raids = raid -> 0.035;
		ExpectedDropsPanel panel = new ExpectedDropsPanel(tracker, null, () -> raids, s -> -1, () -> { },
			s -> 0L, () -> new ViewOptions(ItemView.TARGET_BARS, false, false, false, true));
		panel.setSize(225, 20000);
		panel.showBoss("Vorkath");
		panel.refresh();
		StringBuilder text = new StringBuilder();
		collect(panel, text);
		return text.toString();
	}

	private static void collect(Component c, StringBuilder text)
	{
		if (c.isVisible() && c instanceof javax.swing.JLabel)
		{
			text.append(((javax.swing.JLabel) c).getText()).append('\n');
		}
		if (c instanceof Container && c.isVisible())
		{
			for (Component child : ((Container) c).getComponents())
			{
				collect(child, text);
			}
		}
	}

	@Test
	public void theLastItemGetsAChasingCard() throws Exception
	{
		String page = page(vorkath(0));
		assertTrue(page, page.contains("of players would have it all by now"));
		assertTrue(page, page.contains("CHASING") && page.contains("Skeletal visage"));
		assertTrue(page, page.contains("4,000 kills without one"));
	}

	@Test
	public void aFinishedLogAsksForTheKillWhenItIsNotKnown() throws Exception
	{
		String page = page(vorkath(1));
		assertTrue(page, page.contains("at which kill?"));
		assertFalse(page, page.contains("CHASING"));
	}

	@Test
	public void aFinishedLogIsJudgedOnTheKillItWasFinishedAt() throws Exception
	{
		Tracker tracker = vorkath(1);
		tracker.addPastDrop("Vorkath", "Vorkath's head", 50, true);
		tracker.addPastDrop("Vorkath", "Dragonbone necklace", 900, true);
		tracker.addPastDrop("Vorkath", "Jar of decay", 1200, true);
		tracker.addPastDrop("Vorkath", "Vorki", 2100, true);
		tracker.addPastDrop("Vorkath", "Skeletal visage", 2500, true);
		String page = page(tracker);
		assertTrue(page, page.contains("Done at kill 2,500"));
		assertTrue(page, page.contains("quicker than"));
	}
}
