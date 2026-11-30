package com.minicraft;

/** Seasonal themes. Christmas runs 1 December to 6 January; the launcher can force it with -Dminiclient.xmas=true/false. */
public final class Season {
	public static final boolean XMAS = xmas();

	private static boolean xmas() {
		String p = System.getProperty("miniclient.xmas");
		if ("false".equals(p)) return false;
		if ("true".equals(p)) return true;
		java.time.LocalDate d = java.time.LocalDate.now();
		return d.getMonthValue() == 12 || (d.getMonthValue() == 1 && d.getDayOfMonth() <= 6);
	}
}
