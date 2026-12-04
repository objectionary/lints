/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import com.github.lombrozo.xnav.Xnav;
import com.jcabi.xml.XML;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.commonmark.parser.IncludeSourceSpans;
import org.commonmark.parser.Parser;

/**
 * A comment must be well-formed Markdown.
 *
 * <p>A Markdown parser never fails: whatever it cannot read as a code span,
 * a link, or an emphasis, it keeps as plain text. A backtick, a bracket, or
 * an emphasis mark that stays unescaped in plain text is thus a broken
 * construct, as {@link MdFlaws} explains. Raw HTML is reported too, since
 * a comment is not a web page. Only the first flaw of every kind is reported
 * in each comment.</p>
 *
 * @since 0.7.0
 */
final class LtBrokenMarkdown implements Lint {

    /**
     * Markdown parser.
     */
    private final Parser parser;

    /**
     * Ctor.
     */
    LtBrokenMarkdown() {
        this(
            Parser.builder()
                .includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES)
                .build()
        );
    }

    /**
     * Ctor.
     *
     * @param prs Markdown parser that keeps source spans of inline nodes
     */
    LtBrokenMarkdown(final Parser prs) {
        this.parser = prs;
    }

    @Override
    public Collection<Defect> defects(final XML xmir) throws IOException {
        final Collection<Defect> defects = new ArrayList<>(0);
        final List<Xnav> comments = new Xnav(xmir.inner())
            .path("/object/comments/comment")
            .collect(Collectors.toList());
        for (final Xnav comment : comments) {
            final String text = comment.text().orElse("");
            final MdFlaws flaws = new MdFlaws(
                text,
                new CommentLine(
                    new LineOf(comment).value(),
                    text.split(String.valueOf('\n'), -1).length
                )
            );
            this.parser.parse(text).accept(flaws);
            defects.addAll(flaws.found());
        }
        return defects;
    }

    @Override
    public String name() {
        return "comment-broken-markdown";
    }

    @Override
    public String motive() throws IOException {
        return new MotiveFrom("comments", this.name()).asString();
    }

    @Override
    public Fix fix() {
        return new FxEmpty();
    }
}
