/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.lints;

import java.nio.file.Paths;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.cactoos.Input;
import org.cactoos.io.InputOf;
import org.cactoos.io.ResourceOf;
import org.cactoos.map.MapEnvelope;
import org.cactoos.text.TextOf;
import org.cactoos.text.UncheckedText;

/**
 * Reserved EO object names, read from the CSV file with home objects.
 * The key is the object name, the value is the path to its EO file.
 * The {@code reserved} Maven profile places this CSV file into the JAR;
 * without the file there are no reserved names at all.
 *
 * @since 0.0.49
 */
final class ReservedNames extends MapEnvelope<String, String> {

    /**
     * CSV row with object name and path.
     */
    private static final Pattern ROW = Pattern.compile("\"([^\"]+)\",\"([^\"]+)\"");

    /**
     * Ctor.
     */
    ReservedNames() {
        this(
            new ResourceOf(
                "reserved.csv",
                name -> new InputOf(""),
                ReservedNames.class
            )
        );
    }

    /**
     * Ctor.
     *
     * @param path Path to the CSV file with reserved names
     */
    ReservedNames(final String path) {
        this(new InputOf(Paths.get(path)));
    }

    /**
     * Ctor.
     *
     * @param csv CSV with reserved names
     */
    ReservedNames(final Input csv) {
        super(ReservedNames.parsed(csv));
    }

    private static Map<String, String> parsed(final Input csv) {
        return new UncheckedText(new TextOf(csv)).asString().lines()
            .skip(1L)
            .map(ReservedNames::row)
            .collect(Collectors.toMap(row -> row.group(1), row -> row.group(2)));
    }

    private static Matcher row(final String line) {
        final Matcher row = ReservedNames.ROW.matcher(line);
        if (!row.matches()) {
            throw new IllegalStateException(
                String.format("The CSV row \"%s\" with reserved name is malformed", line)
            );
        }
        return row;
    }
}
