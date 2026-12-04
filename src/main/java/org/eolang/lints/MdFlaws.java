/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.HtmlBlock;
import org.commonmark.node.HtmlInline;
import org.commonmark.node.SourceSpan;
import org.commonmark.node.Text;

/**
 * Flaws of Markdown in the text of one comment.
 *
 * <p>It walks the parsed comment and remembers the first flaw of every
 * kind. It looks at the source behind each plain text node, since the parser
 * drops the backslashes of escaped characters. A backtick, a bracket, or a
 * pairless {@link DelimiterRun} left in plain text is a broken construct,
 * while any raw HTML is a flaw on its own.</p>
 *
 * @since 0.7.0
 */
final class MdFlaws extends AbstractVisitor {

    /**
     * Text of the comment.
     */
    private final String source;

    /**
     * Lines of the comment in the source.
     */
    private final CommentLine line;

    /**
     * First defect of every kind.
     */
    private final Map<String, Defect> first;

    /**
     * Ctor.
     *
     * @param src Text of the comment
     * @param lne Lines of the comment in the source
     */
    MdFlaws(final String src, final CommentLine lne) {
        this.source = src;
        this.line = lne;
        this.first = new LinkedHashMap<>(0);
    }

    @Override
    public void visit(final Text text) {
        for (final SourceSpan span : text.getSourceSpans()) {
            final int end = span.getInputIndex() + span.getLength();
            int pos = span.getInputIndex();
            while (pos < end) {
                pos = this.step(span, pos, end);
            }
        }
    }

    @Override
    public void visit(final HtmlInline html) {
        this.html(html.getSourceSpans().get(0), html.getLiteral());
    }

    @Override
    public void visit(final HtmlBlock html) {
        this.html(
            html.getSourceSpans().get(0),
            html.getLiteral().lines().findFirst().orElse("").trim()
        );
    }

    /**
     * Defects found, one of every kind.
     *
     * @return Defects
     */
    Collection<Defect> found() {
        return this.first.values();
    }

    private int step(final SourceSpan span, final int pos, final int end) {
        final char chr = this.source.charAt(pos);
        int next = pos + 1;
        if (chr == '\\') {
            if (next < end
                && "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~".indexOf(this.source.charAt(next)) >= 0) {
                next += 1;
            }
        } else if (chr == '*' || chr == '_') {
            while (next < end && this.source.charAt(next) == chr) {
                next += 1;
            }
            this.emphasis(span, pos, next);
        } else {
            this.mark(span, pos);
        }
        return next;
    }

    private void mark(final SourceSpan span, final int pos) {
        final char chr = this.source.charAt(pos);
        if (chr == '`') {
            this.report(
                "code",
                span,
                pos,
                "The backtick at the line no.%d at the position no.%d opens a code span that is never closed"
            );
        } else if (chr == '[' || chr == ']') {
            this.report(
                "link",
                span,
                pos,
                String.format(
                    "The bracket \"%s\" at the line no.%%d at the position no.%%d is not a part of a valid link",
                    chr
                )
            );
        }
    }

    private void emphasis(final SourceSpan span, final int start, final int end) {
        if (new DelimiterRun(this.source, start, end).pairless()) {
            this.report(
                "emphasis",
                span,
                start,
                String.format(
                    "The \"%s\" at the line no.%%d at the position no.%%d opens or closes an emphasis that has no pair",
                    this.source.substring(start, end)
                )
            );
        }
    }

    private void html(final SourceSpan span, final String tag) {
        this.report(
            "html",
            span,
            span.getInputIndex(),
            String.format(
                "Raw HTML is not allowed in comments, while \"%s\" is used at the line no.%%d at the position no.%%d",
                tag.replace("%", "%%")
            )
        );
    }

    private void report(
        final String kind, final SourceSpan span, final int pos, final String message
    ) {
        final int lne = this.line.number(span.getLineIndex());
        this.first.putIfAbsent(
            kind,
            new Defect.Default(
                "comment-broken-markdown",
                Severity.WARNING,
                lne,
                String.format(
                    message,
                    lne,
                    span.getColumnIndex() + pos - span.getInputIndex() + 1
                )
            )
        );
    }
}
