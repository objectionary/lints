/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import com.jcabi.xml.XML;
import com.jcabi.xml.XMLDocument;
import fixtures.EoProgram;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.cactoos.io.InputOf;
import org.cactoos.list.ListOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link LtBrokenMarkdown}.
 *
 * @since 0.7.0
 */
final class LtBrokenMarkdownTest {

    @Test
    void catchesUnclosedCodeSpan() throws IOException {
        MatcherAssert.assertThat(
            "The unclosed code span is not reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Returns `x if it is positive.")
            ),
            Matchers.hasSize(1)
        );
    }

    @Test
    void allowsClosedCodeSpan() throws IOException {
        MatcherAssert.assertThat(
            "The closed code span is reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Returns `x` if it is positive.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void allowsEscapedBacktick() throws IOException {
        MatcherAssert.assertThat(
            "The escaped backtick is reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Prints the \\` symbol to the screen.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void catchesLinkWithoutClosingParenthesis() throws IOException {
        MatcherAssert.assertThat(
            "The link without closing parenthesis is not reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Read [the docs](https://www.eolang.org first.")
            ),
            Matchers.hasSize(1)
        );
    }

    @Test
    void catchesBracketsWithoutTarget() throws IOException {
        MatcherAssert.assertThat(
            "The brackets without link target are not reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Read [the docs] before using it.")
            ),
            Matchers.hasSize(1)
        );
    }

    @Test
    void allowsInlineLink() throws IOException {
        MatcherAssert.assertThat(
            "The valid inline link is reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Read [the docs](https://www.eolang.org) first.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void allowsEscapedBrackets() throws IOException {
        MatcherAssert.assertThat(
            "The escaped brackets are reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Takes the \\[first\\] item of the array.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void allowsBracketsInsideCodeSpan() throws IOException {
        MatcherAssert.assertThat(
            "The brackets inside code span are reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Takes `a[0]` of the array.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void catchesRawInlineHtml() throws IOException {
        MatcherAssert.assertThat(
            "The raw inline HTML is not reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Returns <b>true</b> if found.")
            ),
            Matchers.hasSize(1)
        );
    }

    @Test
    void catchesRawHtmlBlock() throws IOException {
        MatcherAssert.assertThat(
            "The raw HTML block is not reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Draws a table.", "#", "# <table>", "# </table>")
            ),
            Matchers.hasSize(1)
        );
    }

    @Test
    void allowsComparisonSigns() throws IOException {
        MatcherAssert.assertThat(
            "The comparison signs are reported as HTML",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Is true when x < y and y > z.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void catchesUnclosedStrongEmphasis() throws IOException {
        MatcherAssert.assertThat(
            "The unclosed strong emphasis is not reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Returns **true if found.")
            ),
            Matchers.hasSize(1)
        );
    }

    @Test
    void catchesUnclosedUnderscoreEmphasis() throws IOException {
        MatcherAssert.assertThat(
            "The unclosed underscore emphasis is not reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Returns _true if found.")
            ),
            Matchers.hasSize(1)
        );
    }

    @Test
    void catchesUnopenedEmphasis() throws IOException {
        MatcherAssert.assertThat(
            "The emphasis without opening is not reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Returns true* if found.")
            ),
            Matchers.hasSize(1)
        );
    }

    @Test
    void allowsBalancedEmphasis() throws IOException {
        MatcherAssert.assertThat(
            "The balanced emphasis is reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Returns **true** if _found_.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void allowsEmphasisAcrossLines() throws IOException {
        MatcherAssert.assertThat(
            "The emphasis that spans two lines is reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Returns *very", "# true* if found.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void allowsAsteriskSurroundedBySpaces() throws IOException {
        MatcherAssert.assertThat(
            "The multiplication sign is reported as emphasis",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Returns x * y as a number.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void allowsUnderscoreInsideWord() throws IOException {
        MatcherAssert.assertThat(
            "The underscore inside a word is reported as emphasis",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Reads the max_size attribute.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void allowsEscapedAsterisk() throws IOException {
        MatcherAssert.assertThat(
            "The escaped asterisk is reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Returns \\*true if found.")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void allowsMarkersInsideCodeBlock() throws IOException {
        MatcherAssert.assertThat(
            "The markers inside a code block are reported",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Use it like this:", "#", "#     **x `y [z <b>")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void reportsOneDefectPerKindOfFlaw() throws IOException {
        MatcherAssert.assertThat(
            "The same kind of flaw is reported more than once in one comment",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Joins [first] and [second] together.")
            ),
            Matchers.hasSize(1)
        );
    }

    @Test
    void reportsEveryKindOfFlaw() throws IOException {
        MatcherAssert.assertThat(
            "Different kinds of flaws are not reported separately",
            new LtBrokenMarkdown().defects(
                LtBrokenMarkdownTest.program("# Joins `first and [second together.")
            ),
            Matchers.hasSize(2)
        );
    }

    @Test
    void reportsLineOfFlawInMultilineComment() throws IOException {
        MatcherAssert.assertThat(
            "The defect does not point to the line of the comment with the flaw",
            new ListOf<>(
                new LtBrokenMarkdown().defects(
                    LtBrokenMarkdownTest.program("# First line.", "# Second `line.", "# Third.")
                )
            ).get(0).line(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void reportsPositionOfFlawInsideLine() throws IOException {
        MatcherAssert.assertThat(
            "The position of the flaw is not counted from the start of its line",
            new ListOf<>(
                new LtBrokenMarkdown().defects(
                    LtBrokenMarkdownTest.program("# First line.", "# Ab **cd.")
                )
            ).get(0).text(),
            Matchers.containsString("at the line no.2 at the position no.4")
        );
    }

    @Test
    void namesTheHtmlTagInMessage() throws IOException {
        MatcherAssert.assertThat(
            "The message does not name the raw HTML tag",
            new ListOf<>(
                new LtBrokenMarkdown().defects(
                    LtBrokenMarkdownTest.program("# Breaks the line<br/>here.")
                )
            ).get(0).text(),
            Matchers.containsString("<br/>")
        );
    }

    @Test
    void reportsDefectAsWarning() throws IOException {
        MatcherAssert.assertThat(
            "The broken Markdown is not reported as a warning",
            new ListOf<>(
                new LtBrokenMarkdown().defects(
                    LtBrokenMarkdownTest.program("# Returns `x.")
                )
            ).get(0).severity(),
            Matchers.equalTo(Severity.WARNING)
        );
    }

    @Test
    void reportsDefectUnderItsRule() throws IOException {
        MatcherAssert.assertThat(
            "The defect is not reported under the comment-broken-markdown rule",
            new ListOf<>(
                new LtBrokenMarkdown().defects(
                    LtBrokenMarkdownTest.program("# Returns `x.")
                )
            ).get(0).rule(),
            Matchers.equalTo("comment-broken-markdown")
        );
    }

    @Test
    void handlesCommentWithoutText() throws IOException {
        MatcherAssert.assertThat(
            "The comment without text is reported",
            new LtBrokenMarkdown().defects(
                new XMLDocument("<object><comments><comment line=\"4\"/></comments></object>")
            ),
            Matchers.emptyIterable()
        );
    }

    @Test
    void hasExpectedName() {
        MatcherAssert.assertThat(
            "The name of the lint is not comment-broken-markdown",
            new LtBrokenMarkdown().name(),
            Matchers.equalTo("comment-broken-markdown")
        );
    }

    private static XML program(final String... comment) {
        final List<String> src = new ArrayList<>(6);
        src.addAll(Arrays.asList(comment));
        src.add("");
        src.add("[] > foo");
        final String txt = String.join(String.valueOf('\n'), src);
        return new EoProgram(txt, new InputOf(txt, StandardCharsets.UTF_8)).parse();
    }
}
