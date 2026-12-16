/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import com.jcabi.xml.XMLDocument;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.cactoos.Input;
import org.cactoos.io.ResourceOf;
import org.cactoos.list.ListEnvelope;
import org.cactoos.text.TextOf;
import org.cactoos.text.UncheckedText;

/**
 * Root objects of the home repository, listed by hand.
 * They are the names of the {@code eo:home-objects} variable in
 * {@code org/eolang/funcs/home-object.xsl}, which the package lints read too.
 * A new root object of {@code objectionary/eo} joins that list right away,
 * while the reserved names only learn about it from a later release of home.
 *
 * @since 0.10.1
 */
final class HomeRoots extends ListEnvelope<String> {

    /**
     * One quoted name.
     */
    private static final Pattern NAME = Pattern.compile("'([^']+)'");

    /**
     * Ctor.
     */
    HomeRoots() {
        this(new ResourceOf("org/eolang/funcs/home-object.xsl"));
    }

    /**
     * Ctor.
     *
     * @param xsl The stylesheet with the variable
     */
    HomeRoots(final Input xsl) {
        super(HomeRoots.parsed(xsl));
    }

    private static List<String> parsed(final Input xsl) {
        final Matcher matcher = HomeRoots.NAME.matcher(
            new XMLDocument(new UncheckedText(new TextOf(xsl)).asString()).xpath(
                "//*[local-name()='variable' and @name='eo:home-objects']/@select"
            ).get(0)
        );
        final List<String> names = new ArrayList<>(64);
        while (matcher.find()) {
            names.add(matcher.group(1));
        }
        return names;
    }
}
