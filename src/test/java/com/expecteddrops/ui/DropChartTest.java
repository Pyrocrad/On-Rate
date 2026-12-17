package com.expecteddrops.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DropChartTest
{
	private static double sum(double[] b)
	{
		return b[2] + b[3] + b[4] + b[5] + b[6];
	}

	@Test
	public void aRareItemStartsAtNone()
	{
		double[] b = DropChart.bars(1.06);
		assertEquals(0, b[0], 0);
		assertEquals(1, b[1], 0);
		assertEquals(Math.exp(-1.06), b[2], 1e-9);
		assertEquals(1, sum(b), 1e-9);
	}

	@Test
	public void aCommonItemCentresOnTheExpectedCount()
	{
		// Vorkath's head at 21.5 expected: <18, 18-20, 21-23, 24-26, 27+, the middle bar the biggest
		double[] b = DropChart.bars(21.5);
		assertEquals(15, b[0], 0);
		assertEquals(3, b[1], 0);
		assertEquals(1, sum(b), 1e-9);
		for (int k = 2; k < 7; k++)
		{
			assertTrue(b[4] >= b[k]);
		}
	}

	@Test
	public void aHugeExpectedCountStillAddsUp()
	{
		assertEquals(1, sum(DropChart.bars(900)), 1e-6);
	}
}
