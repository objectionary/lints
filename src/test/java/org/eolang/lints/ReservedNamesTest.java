/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import org.cactoos.io.InputOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ReservedNames}.
 * The tests tagged with "reserved" should be executed only in the reserved profile,
 * since the CSV file with reserved names is generated only in that profile.
 *
 * @since 0.0.49
 */
final class ReservedNamesTest {

    @Tag("reserved")
    @Test
    void findsReservedOnClasspath() {
        MatcherAssert.assertThat(
            "Reserved objects are not found on classpath, but they should be",
            new ReservedNames(),
            Matchers.aMapWithSize(Matchers.greaterThan(0))
        );
    }

    @Tag("reserved")
    @Test
    void readsReservedInCorrectFormat() {
        MatcherAssert.assertThat(
            "Reserved names do not match with expected format",
            new ReservedNames().values(),
            Matchers.everyItem(
                Matchers.hasToString(
                    Matchers.matchesRegex(
                        "(?:[a-zA-Z_][a-zA-Z0-9_-]*\\.)*[a-zA-Z_][a-zA-Z0-9_-]*\\.eo"
                    )
                )
            )
        );
    }

    @Test
    void readsNameWithPathFromCsv() {
        MatcherAssert.assertThat(
            "Reserved name is not read from CSV",
            new ReservedNames(
                new InputOf(
                    String.join(
                        System.lineSeparator(),
                        "\"id\",\"path\"",
                        "\"zorba\",\"qux.zorba.eo\"",
                        "\"vex-7\",\"vex-7.eo\""
                    )
                )
            ),
            Matchers.hasEntry("zorba", "qux.zorba.eo")
        );
    }

    @Test
    void readsNothingFromEmptyCsv() {
        MatcherAssert.assertThat(
            "Reserved names are not empty, though CSV is empty",
            new ReservedNames(new InputOf("")),
            Matchers.anEmptyMap()
        );
    }

    @Test
    void rejectsMalformedCsvRow() {
        Assertions.assertThrows(
            IllegalStateException.class,
            () -> new ReservedNames(
                new InputOf(String.join(System.lineSeparator(), "\"id\",\"path\"", "broken row"))
            ),
            "Malformed CSV row is accepted, but it should not"
        );
    }
}
