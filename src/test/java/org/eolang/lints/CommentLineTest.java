/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CommentLine}.
 *
 * @since 0.7.0
 */
final class CommentLineTest {

    @Test
    void countsLineFromStartOfComment() {
        MatcherAssert.assertThat(
            "The line of the comment is not counted from the first line of the comment",
            new CommentLine(17, 4).number(1),
            Matchers.equalTo(15)
        );
    }

    @Test
    void findsLastLineOfComment() {
        MatcherAssert.assertThat(
            "The last line of the comment is not the line the comment points to",
            new CommentLine(23, 3).number(2),
            Matchers.equalTo(23)
        );
    }

    @Test
    void fallsBackToLastLineWhenCommentDoesNotFit() {
        MatcherAssert.assertThat(
            "The line the comment points to is not used when the comment does not fit above it",
            new CommentLine(2, 5).number(0),
            Matchers.equalTo(2)
        );
    }

    @Test
    void fallsBackToLastLineWhenItIsUnknown() {
        MatcherAssert.assertThat(
            "The unknown line of the comment is not kept as it is",
            new CommentLine(0, 3).number(1),
            Matchers.equalTo(0)
        );
    }
}
