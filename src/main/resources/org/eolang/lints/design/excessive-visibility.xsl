<?xml version="1.0" encoding="UTF-8"?>
<!--
* SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
* SPDX-License-Identifier: MIT
-->
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:eo="https://www.eolang.org" xmlns:xs="http://www.w3.org/2001/XMLSchema" id="excessive-visibility" version="2.0" exclude-result-prefixes="xs">
  <xsl:import href="/org/eolang/parser/_funcs.xsl"/>
  <xsl:import href="/org/eolang/funcs/lineno.xsl"/>
  <xsl:import href="/org/eolang/funcs/escape.xsl"/>
  <xsl:import href="/org/eolang/funcs/test-name.xsl"/>
  <xsl:import href="/org/eolang/funcs/defect-context.xsl"/>
  <xsl:output encoding="UTF-8" method="xml"/>
  <xsl:template match="/">
    <defects>
      <!--
      The absolute names of the formations the atoms of the program declare
      as their types, e.g. "Φ.posix.dir-return" for "/Q.posix.dir-return":
      the return type sits on the "λ" of an atom, the type of a void on the
      void itself, with a trailing "?" when the value may be absent and
      with the types of the record's fields in parentheses, as in
      "Φ.posix.dir-return(Φ.number,Φ.string)", both of which are cut off.
      -->
      <xsl:variable name="types" select="for $t in (//o/@atom, //o/@type) return replace($t, '\(.*$|\?$', '')"/>
      <xsl:for-each select="//o[eo:abstract(.) and @name]">
        <xsl:variable name="object" select="."/>
        <xsl:variable name="tests" select="o[eo:test-name(@name)]"/>
        <xsl:if test="exists($tests)">
          <!--
          Postfix bases and references through the test's receiver name a
          method at the head of the remaining path. A test application in
          the object's own scope may reach a method directly through ξ.
          Calls on any other receiver count from the third segment onward,
          since the parser folds dotted calls on plain names into the base.
          -->
          <xsl:variable name="references" as="xs:string*">
            <xsl:for-each select="$tests/descendant-or-self::o[@base]">
              <xsl:sequence select="subsequence(tokenize(@base, '\.'), 3)"/>
              <xsl:if test="matches(@base, '^(ξ(\.ρ)+\.|\.)') or (starts-with(@base, 'ξ.') and ancestor::o[eo:abstract(.)][1] is $object)">
                <xsl:variable name="path" select="replace(@base, '^(ξ(\.ρ)*\.|\.)', '')"/>
                <xsl:variable name="steps" select="tokenize($path, '\.')"/>
                <xsl:sequence select="$path, (for $step in 1 to (count($steps) - 1) return string-join(subsequence($steps, 1, $step), '.'))"/>
              </xsl:if>
            </xsl:for-each>
          </xsl:variable>
          <xsl:variable name="used" select="distinct-values($references)"/>
          <!--
          A number, string, byte array, boolean or tuple bound directly to
          the attribute is a constant, not a method: there is nothing to
          call on it from outside, so it is never "excessively visible" in
          the sense this rule is about, and obfuscating it with ">>" would
          only hide a value other files may legitimately read.
          -->
          <xsl:variable name="literals" select="('Φ.number', 'Φ.string', 'Φ.bytes', 'Φ.true', 'Φ.false', 'Φ.tuple')"/>
          <!--
          A method written as a formation, e.g. "[x y] > euclid", has no
          "@base" at all, yet it is as public as one written as an
          application, so it is checked the same way. An atom is left
          alone, because its body lives in the runtime, which finds it by
          its name, and so is a formation that an atom names as its type,
          since the annotation refers to it by its absolute name, which
          ">>" would take away. The "λ" that marks an atom is no method
          either.
          -->
          <xsl:for-each select="o[@name and not(@base = '∅') and not(@base = $literals) and not(@name = ('φ', 'λ')) and not(eo:atom(.)) and not(@loc = $types) and not(contains(@name, '🌵')) and not(eo:test-name(@name))]">
            <xsl:variable name="attr" select="@name"/>
            <xsl:if test="not($attr = $used)">
              <xsl:element name="defect">
                <xsl:variable name="line" select="eo:lineno(@line)"/>
                <xsl:attribute name="line">
                  <xsl:value-of select="$line"/>
                </xsl:attribute>
                <xsl:if test="$line = '0'">
                  <xsl:attribute name="context">
                    <xsl:value-of select="eo:defect-context(.)"/>
                  </xsl:attribute>
                </xsl:if>
                <xsl:attribute name="severity">
                  <xsl:text>warning</xsl:text>
                </xsl:attribute>
                <xsl:attribute name="experimental">
                  <xsl:text>true</xsl:text>
                </xsl:attribute>
                <xsl:text>The attribute </xsl:text>
                <xsl:value-of select="eo:escape($attr)"/>
                <xsl:text> is public, but no unit test refers to it; obfuscate it with &gt;&gt; instead of &gt;</xsl:text>
              </xsl:element>
            </xsl:if>
          </xsl:for-each>
        </xsl:if>
      </xsl:for-each>
    </defects>
  </xsl:template>
</xsl:stylesheet>
