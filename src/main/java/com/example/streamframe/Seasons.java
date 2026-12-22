package com.example.streamframe;

import java.time.LocalDate;
import java.time.MonthDay;

/** Wählt anhand des Datums automatisch das passende Rahmen-Design. */
public final class Seasons {
	private Seasons() {}

	public static FrameTheme current() {
		LocalDate today = LocalDate.now();
		LocalDate easter = easterSunday(today.getYear());
		if (!today.isBefore(easter.minusDays(14)) && !today.isAfter(easter.plusDays(1))) {
			return FrameTheme.OSTERN;
		}

		MonthDay md = MonthDay.from(today);
		if (!md.isBefore(MonthDay.of(10, 15)) && !md.isAfter(MonthDay.of(11, 1))) {
			return FrameTheme.HALLOWEEN;
		}
		if (!md.isBefore(MonthDay.of(12, 1)) && !md.isAfter(MonthDay.of(12, 26))) {
			return FrameTheme.WEIHNACHTEN;
		}
		if (md.isAfter(MonthDay.of(12, 26)) || md.isBefore(MonthDay.of(2, 16))) {
			return FrameTheme.SCHNEE;
		}
		return FrameTheme.STANDARD;
	}

	/** Ostersonntag nach dem Gauß-Algorithmus (gregorianischer Kalender). */
	static LocalDate easterSunday(int year) {
		int a = year % 19;
		int b = year / 100;
		int c = year % 100;
		int d = b / 4;
		int e = b % 4;
		int f = (b + 8) / 25;
		int g = (b - f + 1) / 3;
		int h = (19 * a + b - d - g + 15) % 30;
		int i = c / 4;
		int k = c % 4;
		int l = (32 + 2 * e + 2 * i - h - k) % 7;
		int m = (a + 11 * h + 22 * l) / 451;
		int month = (h + l - 7 * m + 114) / 31;
		int day = ((h + l - 7 * m + 114) % 31) + 1;
		return LocalDate.of(year, month, day);
	}
}
