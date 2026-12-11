<?xml version="1.0" encoding="UTF-8"?>
<!--
* SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
* SPDX-License-Identifier: MIT
-->
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:eo="https://www.eolang.org" xmlns:xs="http://www.w3.org/2001/XMLSchema" version="2.0" id="shadowed-attribute">
  <xsl:import href="/org/eolang/funcs/lineno.xsl"/>
  <xsl:import href="/org/eolang/funcs/escape.xsl"/>
  <xsl:import href="/org/eolang/funcs/void-name.xsl"/>
  <xsl:import href="/org/eolang/funcs/special-name.xsl"/>
  <xsl:import href="/org/eolang/funcs/defect-context.xsl"/>
  <xsl:output encoding="UTF-8" method="xml"/>
  <!--
  An attribute of a formation, void or not, shadows an attribute with
  the same name of any formation that encloses it, since inside the
  nested formation the outer one is reachable only through "^". Only
  the nearest enclosing formation is reported, sibling formations are
  never compared, and special names, like "φ", "ρ" and the ones the
  parser generates, are skipped, since the programmer doesn't pick them.
  A receiver, like "text" in "[^text]", is "ρ" with a local name, and
  it is compared by that name, since the programmer picks it.
  When no enclosing formation has the name, it is compared with the
  names of the top-level objects of the file, since inside the nested
  formation the name no longer means the top-level object. A top-level
  object itself is never reported, since nothing encloses it.
  -->
  <xsl:key name="attributes" match="o[eo:shadowable(.) and ancestor::o[not(@base)]]" use="concat(generate-id(ancestor::o[not(@base)][1]), '|', eo:written(.))"/>
  <xsl:function name="eo:written" as="xs:string">
    <xsl:param name="o"/>
    <xsl:sequence select="eo:void-title(($o/@local, $o/@name)[1])"/>
  </xsl:function>
  <xsl:function name="eo:shadowable" as="xs:boolean">
    <xsl:param name="o"/>
    <xsl:sequence select="exists($o/@name) and not(eo:special(eo:written($o)))"/>
  </xsl:function>
  <xsl:function name="eo:owner" as="xs:string">
    <xsl:param name="formation"/>
    <xsl:variable name="name" select="($formation/@local, $formation/@name[not(contains(., '🌵'))])[1]"/>
    <xsl:sequence select="if ($name) then concat('object ', eo:escape($name)) else 'anonymous object'"/>
  </xsl:function>
  <xsl:template match="/">
    <defects>
      <xsl:for-each select="//o[eo:shadowable(.) and ancestor::o[not(@base)]]">
        <xsl:variable name="name" select="eo:written(.)"/>
        <xsl:variable name="inner" select="ancestor::o[not(@base)][1]"/>
        <xsl:variable name="outer" select="($inner/ancestor::o[not(@base)][exists(key('attributes', concat(generate-id(.), '|', $name)))])[last()]"/>
        <xsl:variable name="top" select="not($outer) and exists(/object/o[eo:shadowable(.) and eo:written(.) = $name])"/>
        <xsl:if test="$outer or $top">
          <xsl:variable name="line" select="eo:lineno(@line)"/>
          <defect>
            <xsl:attribute name="line">
              <xsl:value-of select="$line"/>
            </xsl:attribute>
            <xsl:if test="$line = '0'">
              <xsl:attribute name="context">
                <xsl:value-of select="eo:defect-context(.)"/>
              </xsl:attribute>
            </xsl:if>
            <xsl:attribute name="severity">warning</xsl:attribute>
            <xsl:text>The attribute </xsl:text>
            <xsl:value-of select="eo:escape($name)"/>
            <xsl:text> of the </xsl:text>
            <xsl:value-of select="eo:owner($inner)"/>
            <xsl:choose>
              <xsl:when test="$outer">
                <xsl:text> shadows the attribute </xsl:text>
                <xsl:value-of select="eo:escape($name)"/>
                <xsl:text> of its enclosing </xsl:text>
                <xsl:value-of select="eo:owner($outer)"/>
              </xsl:when>
              <xsl:otherwise>
                <xsl:text> shadows the top-level object </xsl:text>
                <xsl:value-of select="eo:escape($name)"/>
              </xsl:otherwise>
            </xsl:choose>
          </defect>
        </xsl:if>
      </xsl:for-each>
    </defects>
  </xsl:template>
</xsl:stylesheet>
