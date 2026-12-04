/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link DelimiterRun}.
 *
 * @since 0.7.0
 */
final class DelimiterRunTest {

    @Test
    void opensEmphasisBeforeWord() {
        MatcherAssert.assertThat(
            "The asterisks before a word are not able to open an emphasis",
            new DelimiterRun("got **fresh data", 4, 6).pairless(),
            Matchers.is(true)
        );
    }

    @Test
    void closesEmphasisAfterWord() {
        MatcherAssert.assertThat(
            "The asterisk after a word is not able to close an emphasis",
            new DelimiterRun("fresh* data", 5, 6).pairless(),
            Matchers.is(true)
        );
    }

    @Test
    void staysAsTextBetweenSpaces() {
        MatcherAssert.assertThat(
            "The asterisk between spaces is able to open an emphasis",
            new DelimiterRun("x * y", 2, 3).pairless(),
            Matchers.is(false)
        );
    }

    @Test
    void staysAsTextInsideWord() {
        MatcherAssert.assertThat(
            "The underscore inside a word is able to open an emphasis",
            new DelimiterRun("max_size", 3, 4).pairless(),
            Matchers.is(false)
        );
    }

    @Test
    void opensEmphasisWithUnderscoreBeforeWord() {
        MatcherAssert.assertThat(
            "The underscore before a word is not able to open an emphasis",
            new DelimiterRun("is _quick", 3, 4).pairless(),
            Matchers.is(true)
        );
    }

    @Test
    void opensEmphasisAtStartOfText() {
        MatcherAssert.assertThat(
            "The underscore at the start of text is not able to open an emphasis",
            new DelimiterRun("_quick", 0, 1).pairless(),
            Matchers.is(true)
        );
    }

    @Test
    void opensEmphasisInsideWordAfterPunctuation() {
        MatcherAssert.assertThat(
            "The underscore after punctuation is not able to open an emphasis",
            new DelimiterRun("(_quick", 1, 2).pairless(),
            Matchers.is(true)
        );
    }
}
