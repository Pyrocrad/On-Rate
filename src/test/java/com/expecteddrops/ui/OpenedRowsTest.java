package com.expecteddrops.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.onrate.engine.data.BossCatalog;
import com.onrate.engine.stats.RaidSettings;
import com.onrate.engine.tracking.Tracker;
import java.awt.Component;
import java.awt.Container;
import java.io.Reader;
import java.util.Collections;
import org.junit.Test;

/** 1.17: the dry streak line, an opened item row with its chart, and the Not judged yet group. */
public class OpenedRowsTest
{
	static
	{
		com.onrate.engine.data.KillTimes.bundled(new Gson());
		com.onrate.engine.data.LadlorChart.bundled(new Gson());
	}

	/** Zulrah synced at 2,000 kills without a unique; Vorkath killed but its log page never opened. */
	private static ExpectedDropsPanel panel() throws Exception
	{
		Tracker tracker;
		try (Reader reader = com.onrate.engine.data.Bundled.reader("bosses.json"))
		{
			tracker = new Tracker(BossCatalog.load(new Gson(), reader));
		}
		tracker.onClogPage("Zulrah", Collections.singletonList("Zulrah kills: 2000"), Collections.singletonMap("Tanzanite fang", 0));
		tracker.onChatMessage("Your Vorkath kill count is: <col=ff0000>10</col>.", System.currentTimeMillis());
		RaidSettings raids = raid -> 0.035;
		ExpectedDropsPanel panel = new ExpectedDropsPanel(tracker, null, () -> raids, s -> -1, () -> { },
			s -> 0L, () -> new ViewOptions(ItemView.TARGET_BARS, false, false, false, true));
		panel.setSize(225, 20000);
		return panel;
	}

	private static void set(Object target, String field, Object value) throws Exception
	{
		java.lang.reflect.Field f = target.getClass().getDeclaredField(field);
		f.setAccessible(true);
		f.set(target, value);
	}

	/** True when a visible label's text contains {@code part}, or (with {@code part} null) a DropChart is shown. */
	private static boolean shows(Component c, String part)
	{
		if (!c.isVisible())
		{
			return false;
		}
		if (part == null ? c instanceof DropChart
			: c instanceof javax.swing.JLabel && String.valueOf(((javax.swing.JLabel) c).getText()).contains(part))
		{
			return true;
		}
		if (c instanceof Container)
		{
			for (Component child : ((Container) c).getComponents())
			{
				if (shows(child, part))
				{
					return true;
				}
			}
		}
		return false;
	}

	@Test
	public void longDryStreakShowsUnderTheTitle() throws Exception
	{
		ExpectedDropsPanel panel = panel();
		panel.showBoss("Zulrah");
		panel.refresh();
		assertTrue(shows(panel, "Dry streak: 2,000 kills since your last unique"));
	}

	/** The component whose hover has this title. */
	private static javax.swing.JComponent hoverOf(Component c, String title)
	{
		if (c instanceof javax.swing.JComponent && String.valueOf(((javax.swing.JComponent) c).getToolTipText()).contains("<b>" + title + "</b>"))
		{
			return (javax.swing.JComponent) c;
		}
		if (c instanceof Container)
		{
			for (Component child : ((Container) c).getComponents())
			{
				javax.swing.JComponent found = hoverOf(child, title);
				if (found != null)
				{
					return found;
				}
			}
		}
		return null;
	}

	@Test
	public void anItemsHoverEndsWithItsChart() throws Exception
	{
		ExpectedDropsPanel panel = panel();
		panel.showBoss("Zulrah");
		panel.refresh();
		assertFalse(shows(panel, null));
		javax.swing.JComponent row = hoverOf(panel, "Tanzanite fang");
		javax.swing.JToolTip tip = row.createToolTip();
		tip.setTipText(row.getToolTipText());
		assertTrue(shows(tip, null));
		assertTrue(shows(tip, "Drop rate"));
		// the row's parts have no hover of their own, so the row's shows over all of it
		for (Component part : row.getComponents())
		{
			assertNull(((javax.swing.JComponent) part).getToolTipText());
		}
		// the Any row has no chart: its hover uses the engine's exact split
		javax.swing.JComponent any = hoverOf(panel, "Any unique");
		if (any != null)
		{
			assertFalse(shows(any.createToolTip(), null));
		}
	}

	@Test
	public void bossesWithoutAVerdictAreListedWhenOpened() throws Exception
	{
		ExpectedDropsPanel panel = panel();
		panel.showBoss(ExpectedDropsPanel.ACCOUNT);
		panel.refresh();
		assertTrue(shows(panel, "NOT JUDGED YET (1)"));
		assertFalse(shows(panel, "Vorkath · log page not opened"));
		set(panel, "notJudgedOpen", true);
		panel.refresh();
		assertTrue(shows(panel, "Vorkath · log page not opened"));
	}
}
