/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import org.cactoos.list.ListOf;
import org.commonmark.parser.IncludeSourceSpans;
import org.commonmark.parser.Parser;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link MdFlaws}.
 *
 * @since 0.7.0
 */
final class MdFlawsTest {

    @Test
    void findsNothingInPlainText() {
        final MdFlaws flaws = new MdFlaws("Counts the apples.", new CommentLine(7, 1));
        Parser.builder().includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES).build()
            .parse("Counts the apples.").accept(flaws);
        MatcherAssert.assertThat(
            "The plain text has flaws",
            flaws.found(),
            Matchers.emptyIterable()
        );
    }

    @Test
    void findsEveryKindOfFlaw() {
        final String text = "Takes `x and [y with <i>z</i> as **w.";
        final MdFlaws flaws = new MdFlaws(text, new CommentLine(3, 1));
        Parser.builder().includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES).build()
            .parse(text).accept(flaws);
        MatcherAssert.assertThat(
            "Not every kind of flaw is found",
            flaws.found(),
            Matchers.hasSize(4)
        );
    }

    @Test
    void reportsLineOfCommentInSource() {
        final String text = String.join(String.valueOf('\n'), "Counts the apples.", "Takes `x.");
        final MdFlaws flaws = new MdFlaws(text, new CommentLine(12, 2));
        Parser.builder().includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES).build()
            .parse(text).accept(flaws);
        MatcherAssert.assertThat(
            "The flaw is not reported at its line of the source",
            new ListOf<>(flaws.found()).get(0).line(),
            Matchers.equalTo(12)
        );
    }

    @Test
    void skipsEscapedBacktick() {
        final String text = "Prints \\` to the screen.";
        final MdFlaws flaws = new MdFlaws(text, new CommentLine(5, 1));
        Parser.builder().includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES).build()
            .parse(text).accept(flaws);
        MatcherAssert.assertThat(
            "The escaped backtick is a flaw",
            flaws.found(),
            Matchers.emptyIterable()
        );
    }

    @Test
    void keepsPercentSignOfHtmlInMessage() {
        final String text = "Shows <b title=\"100%\">it</b> here.";
        final MdFlaws flaws = new MdFlaws(text, new CommentLine(9, 1));
        Parser.builder().includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES).build()
            .parse(text).accept(flaws);
        MatcherAssert.assertThat(
            "The percent sign of raw HTML is lost in the message",
            new ListOf<>(flaws.found()).get(0).text(),
            Matchers.containsString("100%")
        );
    }
}
