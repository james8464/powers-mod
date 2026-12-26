package com.powers.companion;

import java.util.List;
import java.util.regex.Pattern;

/** English quantities in XP requests. Leave names and coordinate lists untouched. */
final class ShadowAmounts {
	private static final List<String> SMALL = List.of("zero", "one", "two", "three", "four", "five", "six",
			"seven", "eight", "nine", "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen",
			"sixteen", "seventeen", "eighteen", "nineteen");
	private static final List<String> TENS = List.of("twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety");
	private static final Pattern WORDS = Pattern.compile("\\b(?:(" + String.join("|", TENS) + ")(?:[ -]("
			+ String.join("|", SMALL.subList(1, 10)) + "))?|(" + String.join("|", SMALL) + "))\\b");

	private ShadowAmounts() { }

	static String digits(String input) {
		return WORDS.matcher(input).replaceAll(m -> Integer.toString(m.group(3) != null
				? SMALL.indexOf(m.group(3)) : (TENS.indexOf(m.group(1)) + 2) * 10
				+ (m.group(2) == null ? 0 : SMALL.indexOf(m.group(2)))));
	}
}
