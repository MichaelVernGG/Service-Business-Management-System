package com.michael.sbms.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class FormatUtil {

    private static final Locale PHILIPPINES_LOCALE = Locale.forLanguageTag("en-PH");

    private FormatUtil() {
        // Utility class.
    }

    public static String formatMoney(BigDecimal amount) {
        BigDecimal safeAmount = amount == null ? BigDecimal.ZERO : amount;
        return NumberFormat.getCurrencyInstance(PHILIPPINES_LOCALE).format(safeAmount);
    }
}
