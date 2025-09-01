package com.bank.util;

import org.apache.commons.lang3.StringUtils;

public class CardNumberMasker {
    private static final int VISIBLE_DIGITS = 4;
    private static final int MASKED_DIGITS = 12;
    private static final String MASK_CHARACTER = "*";
    private static final String SEPARATOR = " ";

    public static String maskCardNumber(String cardNumber) {
        if (StringUtils.isBlank(cardNumber) || cardNumber.length() != 16) {
            return cardNumber;
        }

        String maskedPart = StringUtils.repeat(MASK_CHARACTER, MASKED_DIGITS);
        String visiblePart = cardNumber.substring(cardNumber.length() - VISIBLE_DIGITS);

        // Форматируем как **** **** **** 1234
        return String.format("%s%s%s%s%s",
                maskedPart.substring(0, 4), SEPARATOR,
                maskedPart.substring(4, 8), SEPARATOR,
                maskedPart.substring(8, 12), SEPARATOR,
                visiblePart);
    }
}