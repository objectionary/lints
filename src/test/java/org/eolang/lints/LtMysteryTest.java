/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import fixtures.EoProgram;
import org.cactoos.io.InputOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link LtMystery}.
 * Most scenarios are covered by pure EO test packs under
 * {@code src/test/resources/org/eolang/lints/packs/single/mystery-object/},
 * exercised via {@link LtByXslTest#checksAllLints(String, String)} with the
 * generic {@code params} pack key. The tests below stay here because
 * they depend on the real reserved-name list downloaded by the
 * {@code reserved} Maven profile, which is unavailable to the generic
 * pack runner.
 *
 * @since 0.7.0
 */
final class LtMysteryTest {

    @Tag("reserved")
    @Test
    void catchesMysteryObjectWithNamesFromHome() throws Exception {
        MatcherAssert.assertThat(
            "Mystery object is not caught with reserved names from home",
            new LtMystery().defects(
                new EoProgram(
                    "mystery-from-home",
                    new InputOf(String.format("[] > foo%n  bipki 42 > x%n"))
                ).parse()
            ),
            Matchers.hasSize(1)
        );
    }

    @Tag("reserved")
    @Test
    void allowsRootObjectsWithNamesFromHome() throws Exception {
        MatcherAssert.assertThat(
            "Root objects of home are reported as mystery objects, but they should not",
            new LtMystery().defects(
                new EoProgram(
                    "roots-from-home",
                    new InputOf(
                        String.format(
                            "[] > foo%n  stdout \"hi\" > x%n  true > y%n  seq * 42 > z%n"
                        )
                    )
                ).parse()
            ),
            Matchers.empty()
        );
    }
}
