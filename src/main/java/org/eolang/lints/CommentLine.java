/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

/**
 * Line of the source where a given line of a comment is.
 *
 * <p>The parser puts a comment block into a single {@code <comment/>}, with
 * one line of text per line of the source, and its {@code @line} pointing to
 * the last of them. When the comment does not fit above that line, or the
 * line is unknown, the {@code @line} itself is the best guess.</p>
 *
 * @since 0.7.0
 */
final class CommentLine {

    /**
     * Line of the source where the comment ends.
     */
    private final int last;

    /**
     * Total number of lines in the comment.
     */
    private final int total;

    /**
     * Ctor.
     *
     * @param last Line of the source where the comment ends
     * @param total Total number of lines in the comment
     */
    CommentLine(final int last, final int total) {
        this.last = last;
        this.total = total;
    }

    /**
     * Line of the source for the line of the comment.
     *
     * @param idx Index of the line inside the comment, starting from zero
     * @return Line of the source
     */
    int number(final int idx) {
        final int first = this.last - this.total + 1;
        final int line;
        if (this.last > 0 && first > 0) {
            line = first + idx;
        } else {
            line = this.last;
        }
        return line;
    }
}
