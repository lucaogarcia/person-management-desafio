package com.devchallenge.person_management.util;

import org.apache.commons.lang3.StringUtils;

public final class CpfCnpjUtils {

    private CpfCnpjUtils() {}

    public static String normalize(String value) {
        return StringUtils.replaceAll(value, "[^0-9]", "");
    }
}
