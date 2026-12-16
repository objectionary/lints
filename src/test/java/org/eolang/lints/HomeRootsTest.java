/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import org.cactoos.io.InputOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HomeRoots}.
 *
 * @since 0.10.1
 */
final class HomeRootsTest {

    @Test
    void readsRootObjectsListedByHand() {
        MatcherAssert.assertThat(
            "The hand-made list of home root objects misses 'list'",
            new HomeRoots(),
            Matchers.hasItem("list")
        );
    }

    @Test
    void readsEveryNameOfTheVariable() {
        MatcherAssert.assertThat(
            "Names of the home-objects variable are not all read",
            new HomeRoots(
                new InputOf(
                    String.join(
                        "",
                        "<xsl:stylesheet xmlns:xsl='http://www.w3.org/1999/XSL/Transform' ",
                        "xmlns:eo='https://www.eolang.org' version='2.0'>",
                        "<xsl:variable name='eo:home-objects' select=\"('kpre', 'zmut')\"/>",
                        "</xsl:stylesheet>"
                    )
                )
            ),
            Matchers.contains("kpre", "zmut")
        );
    }
}
