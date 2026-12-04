/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import java.util.regex.Pattern;

/**
 * A run of asterisks or underscores in Markdown text.
 *
 * <p>It follows the rules of CommonMark: a run opens an emphasis when it is
 * left-flanking and closes one when it is right-flanking, while an
 * underscore inside a word does neither. The run is pairless when it is
 * left as plain text, though it is able to open or close an emphasis.</p>
 *
 * @since 0.7.0
 */
final class DelimiterRun {

    /**
     * Unicode punctuation and symbols.
     */
    private static final Pattern PUNCTUATION = Pattern.compile("[\\p{P}\\p{S}]");

    /**
     * Text around the run.
     */
    private final String source;

    /**
     * Position of the first mark of the run.
     */
    private final int start;

    /**
     * Position right after the last mark of the run.
     */
    private final int end;

    /**
     * Ctor.
     *
     * @param src Text around the run
     * @param first Position of the first mark of the run
     * @param after Position right after the last mark of the run
     */
    DelimiterRun(final String src, final int first, final int after) {
        this.source = src;
        this.start = first;
        this.end = after;
    }

    /**
     * Whether the run is able to open or close an emphasis.
     *
     * @return TRUE if it is
     */
    boolean pairless() {
        final boolean result;
        if (this.source.charAt(this.start) == '*') {
            result = this.left() || this.right();
        } else {
            result = this.opens() || this.closes();
        }
        return result;
    }

    private boolean opens() {
        return this.left() && (!this.right() || DelimiterRun.punctuation(this.before()));
    }

    private boolean closes() {
        return this.right() && (!this.left() || DelimiterRun.punctuation(this.after()));
    }

    private boolean left() {
        return !Character.isWhitespace(this.after())
            && (!DelimiterRun.punctuation(this.after()) || DelimiterRun.loose(this.before()));
    }

    private boolean right() {
        return !Character.isWhitespace(this.before())
            && (!DelimiterRun.punctuation(this.before()) || DelimiterRun.loose(this.after()));
    }

    private char before() {
        return this.around(this.start - 1);
    }

    private char after() {
        return this.around(this.end);
    }

    private char around(final int pos) {
        final char chr;
        if (pos < 0 || pos >= this.source.length()) {
            chr = ' ';
        } else {
            chr = this.source.charAt(pos);
        }
        return chr;
    }

    private static boolean loose(final char chr) {
        return Character.isWhitespace(chr) || DelimiterRun.punctuation(chr);
    }

    private static boolean punctuation(final char chr) {
        return DelimiterRun.PUNCTUATION.matcher(String.valueOf(chr)).matches();
    }
}
