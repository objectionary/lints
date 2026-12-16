/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import com.github.lombrozo.xnav.Xnav;
import com.jcabi.xml.XML;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Lint for mystery objects.
 * A mystery object is referred to by a bare name, while it is neither
 * defined in the program, nor imported with {@code +alias}, nor a root object
 * of the home repository. The parser turns such a name into {@code Φ.NAME},
 * which points nowhere at runtime. Objects of nested home packages, like
 * {@code bytes.as-number}, are not root objects and need an alias.
 * Root objects listed by hand in {@link HomeRoots} count as well, since a
 * new root object reaches the reserved names only with a release of home.
 * Without reserved names this lint stays silent, since it cannot tell root
 * objects apart from mystery ones.
 *
 * @since 0.7.0
 */
final class LtMystery implements Lint {

    /**
     * Object reference by a single bare name, like {@code Φ.bar}.
     */
    private static final Pattern BARE = Pattern.compile("Φ\\.([^.]+)");

    /**
     * Reserved names.
     * The key is object name, the value is the path to EO file.
     */
    private final Map<String, String> reserved;

    /**
     * Root objects listed by hand.
     */
    private final Collection<String> roots;

    /**
     * Ctor.
     */
    LtMystery() {
        this(new ReservedNames());
    }

    /**
     * Ctor.
     *
     * @param names Reserved names
     */
    LtMystery(final Map<String, String> names) {
        this(names, new HomeRoots());
    }

    /**
     * Ctor.
     *
     * @param names Reserved names
     * @param listed Root objects listed by hand
     */
    LtMystery(final Map<String, String> names, final Collection<String> listed) {
        this.reserved = names;
        this.roots = listed;
    }

    @Override
    public String name() {
        return "mystery-object";
    }

    @Override
    public Collection<Defect> defects(final XML xmir) {
        final Collection<Defect> defects;
        if (this.reserved.isEmpty()) {
            defects = Collections.emptyList();
        } else {
            final Xnav xml = new Xnav(xmir.inner());
            final Set<String> known = LtMystery.known(xml);
            defects = xml.path("//o[@base]").filter(
                object -> object.attribute("base").text()
                    .flatMap(LtMystery::bare)
                    .filter(name -> !known.contains(name) && !this.root(name))
                    .isPresent()
            ).map(this::defect).collect(Collectors.toList());
        }
        return defects;
    }

    @Override
    public String motive() throws IOException {
        return new MotiveFrom("names", this.name()).asString();
    }

    @Override
    public Fix fix() {
        return new FxEmpty();
    }

    private Defect defect(final Xnav object) {
        return new Defect.Default(
            this.name(),
            Severity.ERROR,
            new LineOf(object).value(),
            String.format(
                "The object \"%s\" is neither defined in this program, nor imported with +alias, nor a root object of home",
                object.attribute("base").text().flatMap(LtMystery::bare).orElse("")
            )
        );
    }

    private boolean root(final String name) {
        return String.format("%s.eo", name).equals(this.reserved.get(name))
            || this.roots.contains(name);
    }

    private static Set<String> known(final Xnav xml) {
        return Stream.of(
            xml.path("/object[not(metas/meta[head='package'])]/o[@name]")
                .map(object -> object.attribute("name").text()),
            xml.path("/object/metas/meta[head='alias']/part").map(
                part -> part.text().flatMap(LtMystery::bare)
            )
        ).flatMap(Function.identity())
            .flatMap(Optional::stream)
            .collect(Collectors.toSet());
    }

    private static Optional<String> bare(final String base) {
        return Optional.of(LtMystery.BARE.matcher(base))
            .filter(Matcher::matches)
            .map(matcher -> matcher.group(1));
    }
}
