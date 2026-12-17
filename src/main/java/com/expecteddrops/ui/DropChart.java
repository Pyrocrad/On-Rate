package com.expecteddrops.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JToolTip;
import net.runelite.client.ui.FontManager;

/**
 * The picture at the bottom of an item row's hover. With copies: how many typical players have about as many as you at this
 * kill count (Poisson, five bars around the expected count), your bar outlined. Without: the chance of at least one against how many drop rates
 * you've done (1 - e^-x), a dot where you are and lines at 50% and 90%.
 */
class DropChart extends JComponent
{
	private final double expected;
	private final int received;
	private final Color you;

	DropChart(double expected, int received, Color you)
	{
		this.expected = expected;
		this.received = received;
		this.you = you;
		setPreferredSize(new Dimension(100, 82));
		setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
		setFont(FontManager.getRunescapeSmallFont());
		setForeground(Theme.TEXT_MUTED);
		setAlignmentX(LEFT_ALIGNMENT);
	}

	/**
	 * The five bars around the expected count: {first bar's lowest count, counts per bar, then each bar's share of
	 * typical players} (Poisson). The first bar also holds every count below it, the last every count above.
	 */
	static double[] bars(double expected)
	{
		int step = Math.max(1, (int) Math.ceil(Math.sqrt(expected) / 2));
		int lo = Math.max(0, (int) Math.round(expected) - 5 * step / 2);
		double[] out = new double[7];
		out[0] = lo;
		out[1] = step;
		double rest = 1;
		// in logs, so a big expected count doesn't round e^-expected down to 0
		double log = -expected;
		for (int k = 0; k < lo + 4 * step; k++)
		{
			if (k > 0)
			{
				log += Math.log(expected / k);
			}
			out[2 + (k < lo ? 0 : (k - lo) / step)] += Math.exp(log);
			rest -= Math.exp(log);
		}
		out[6] = Math.max(0, rest);
		return out;
	}

	/**
	 * A tooltip for {@code owner}: its usual text, with {@code chart} under it. Swing draws a tooltip's text
	 * itself, so the text goes in a label and the tooltip keeps only its background and border.
	 */
	static JToolTip tooltip(JComponent owner, DropChart chart)
	{
		JLabel text = new JLabel();
		JToolTip tip = new JToolTip()
		{
			@Override
			public void setTipText(String tipText)
			{
				text.setText(tipText);
				text.setFont(getFont());
				text.setForeground(getForeground());
				super.setTipText(null);
			}

			@Override
			public Dimension getPreferredSize()
			{
				return getLayout().preferredLayoutSize(this);
			}
		};
		tip.setComponent(owner);
		tip.setLayout(new BorderLayout(0, 6));
		tip.add(text, BorderLayout.CENTER);
		tip.add(chart, BorderLayout.SOUTH);
		return tip;
	}

	@Override
	protected void paintComponent(Graphics graphics)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int w = getWidth() - 1;
		int base = getHeight() - 14;
		int top = 24;
		g.drawString(received > 0 ? "Typical players by copies, yours outlined" : "Chance of one, by drop rates done", 0, 10);
		if (received > 0)
		{
			double[] bars = bars(expected);
			int lo = (int) bars[0];
			int step = (int) bars[1];
			int mine = received < lo + step ? 0 : Math.min(4, (received - lo) / step);
			double max = 0;
			for (int k = 2; k < 7; k++)
			{
				max = Math.max(max, bars[k]);
			}
			int bw = (w - 16) / 5;
			for (int k = 0; k < 5; k++)
			{
				int x = k * (bw + 4);
				int h = (int) Math.round((base - top - 12) * bars[k + 2] / max);
				int from = lo + k * step;
				g.setColor(k == mine ? you : Theme.OUTLINE);
				g.fillRect(x, base - h, bw, h);
				g.setColor(k == mine ? Color.WHITE : Theme.TEXT_MUTED);
				if (k == mine)
				{
					g.drawRect(x, base - h, bw - 1, h);
				}
				g.drawString(Math.round(bars[k + 2] * 100) + "%", x, base - h - 2);
				g.drawString(k == 4 ? from + "+" : k == 0 && lo > 0 ? "<" + (from + step) : step == 1 ? String.valueOf(from)
					: from + "-" + (from + step - 1), x, base + 12);
			}
		}
		else
		{
			double span = Math.max(3, expected * 1.25);
			for (double c : new double[]{0.5, 0.9})
			{
				int y = base - (int) Math.round((base - top) * c);
				g.setColor(Theme.OUTLINE);
				g.drawLine(0, y, w, y);
				g.setColor(Theme.TEXT_MUTED);
				g.drawString(Math.round(c * 100) + "%", 0, y - 1);
			}
			g.setColor(Theme.TEXT_MUTED);
			for (int m = 1; m <= span; m += span > 6 ? 2 : 1)
			{
				g.drawString(m + "x", (int) Math.round(w * m / span) - 12, base + 12);
			}
			g.setColor(Theme.TEXT);
			g.setStroke(new BasicStroke(1.5f));
			int px = 0;
			int py = base;
			for (int x = 1; x <= w; x++)
			{
				int y = base - (int) Math.round((base - top) * (1 - Math.exp(-span * x / w)));
				g.drawLine(px, py, x, y);
				px = x;
				py = y;
			}
			int x = (int) Math.round(w * expected / span);
			int y = base - (int) Math.round((base - top) * (1 - Math.exp(-expected)));
			g.setColor(you);
			g.fillOval(x - 4, y - 4, 8, 8);
			g.setColor(Color.WHITE);
			g.drawOval(x - 4, y - 4, 8, 8);
		}
		g.dispose();
	}
}
