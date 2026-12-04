/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import com.github.lombrozo.xnav.Xnav;
import com.jcabi.xml.XML;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Lint for reserved names.
 *
 * @since 0.0.44
 */
final class LtReservedName implements Lint {

    /**
     * Reserved names.
     * The key is object name, the value is the path to EO file.
     */
    private final Map<String, String> reserved;

    /**
     * Ctor.
     */
    LtReservedName() {
        this(new ReservedNames());
    }

    /**
     * Ctor.
     *
     * @param names Reserved names
     */
    LtReservedName(final Map<String, String> names) {
        this.reserved = names;
    }

    @Override
    public String name() {
        return "reserved-name";
    }

    @Override
    public Collection<Defect> defects(final XML xmir) throws IOException {
        final Xnav xml = new Xnav(xmir.inner());
        final String pkg = xml.path("/object/metas/meta[head='package']/tail")
            .findFirst()
            .flatMap(Xnav::text)
            .map(tail -> String.format("%s.", tail))
            .orElse("");
        return Stream.concat(
            xml.path("/object/o[@name]").filter(object -> !this.defining(object, pkg)),
            xml.path("//o/o[@name or @local]")
        ).filter(
            object -> LtReservedName.objectName(object)
                .map(this.reserved::containsKey)
                .orElse(false)
        ).map(
            object -> {
                final String found = LtReservedName.objectName(object).orElse("");
                return new Defect.Default(
                    this.name(),
                    Severity.WARNING,
                    new LineOf(object).value(),
                    String.format(
                        "Object name \"%s\" is already reserved by object in the \"%s\"",
                        found,
                        this.reserved.get(found)
                    )
                );
            }
        ).collect(Collectors.toList());
    }

    @Override
    public String motive() throws IOException {
        return new MotiveFrom("names", this.name()).asString();
    }

    @Override
    public Fix fix() {
        return new FxEmpty();
    }

    private boolean defining(final Xnav object, final String pkg) {
        return LtReservedName.objectName(object).map(
            name -> String.format("%s%s.eo", pkg, name).equals(this.reserved.get(name))
        ).orElse(false);
    }

    private static Optional<String> objectName(final Xnav object) {
        final Optional<String> local = object.attribute("local").text();
        final Optional<String> result;
        if (local.isPresent()) {
            result = local;
        } else {
            result = object.attribute("name").text().map(name -> name.replaceFirst("^v🌵", ""));
        }
        return result;
    }
}
