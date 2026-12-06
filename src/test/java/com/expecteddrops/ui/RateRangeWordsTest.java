package com.expecteddrops.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** The words of a range verdict (a drop whose rate changed, older kills from unknown periods). */
public class RateRangeWordsTest
{
	@Test
	public void verdictsShareTheirLastWord()
	{
		assertEquals("A bit to extremely dry", Texts.verdictRange("A bit dry", "Extremely dry"));
		assertEquals("Dry to extremely dry", Texts.verdictRange("Dry", "Extremely dry"));
		assertEquals("On rate to very dry", Texts.verdictRange("On rate", "Very dry"));
		assertEquals("Very dry", Texts.verdictRange("Very dry", "Very dry"));
	}

	@Test
	public void tileWordingsShareTheirEnd()
	{
		assertEquals("1 in 3 to <1 in 10,000 as dry", Texts.luckRange("1 in 3 as dry", "<1 in 10,000 as dry"));
		assertEquals("about average to 1 in 39 as dry", Texts.luckRange("about average", "1 in 39 as dry"));
		assertEquals("1 in 39 as dry", Texts.luckRange("", "1 in 39 as dry"));
		assertEquals("1 in 3 as dry", Texts.luckRange("1 in 3 as dry", ""));
	}
}
