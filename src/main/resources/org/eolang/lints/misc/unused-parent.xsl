<?xml version="1.0" encoding="UTF-8"?>
<!--
* SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
* SPDX-License-Identifier: MIT
-->
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:eo="https://www.eolang.org" xmlns:xs="http://www.w3.org/2001/XMLSchema" version="2.0" id="unused-parent">
  <xsl:import href="/org/eolang/funcs/lineno.xsl"/>
  <xsl:import href="/org/eolang/funcs/escape.xsl"/>
  <xsl:import href="/org/eolang/funcs/defect-context.xsl"/>
  <xsl:import href="/org/eolang/funcs/receiver.xsl"/>
  <xsl:output encoding="UTF-8" method="xml"/>
  <!--
  A formation that declares its parent in the list of voids, as a bare
  "^" or with a name, like "[^p x]", must read it, either in its own body
  or from a formation nested inside it. Every such read is a "ξ.ρ…"
  reference that climbs out of the formation, as "eo:climbs" tells. A read
  that climbs through a nested formation with a receiver of its own is
  counted as well, since the parser makes the same reference out of "p"
  and out of "^.^" there. An atom is never reported, since its native
  code may read the parent.
  -->
  <xsl:function name="eo:owner" as="xs:string">
    <xsl:param name="formation"/>
    <xsl:variable name="name" select="($formation/@local, $formation/@name)[1]"/>
    <xsl:sequence select="if ($name) then concat('object ', eo:escape($name)) else 'anonymous object'"/>
  </xsl:function>
  <xsl:template match="/">
    <defects>
      <xsl:for-each select="//o[not(@base) and not(o[@name='λ']) and o[@name='ρ' and @base='∅']]">
        <xsl:variable name="formation" select="."/>
        <xsl:if test="not(some $read in .//o[@base] satisfies eo:climbs($read, $formation))">
          <xsl:variable name="parent" select="o[@name='ρ' and @base='∅'][1]"/>
          <xsl:variable name="line" select="eo:lineno($parent/@line)"/>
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
            <xsl:text>The </xsl:text>
            <xsl:value-of select="eo:owner(.)"/>
            <xsl:text> declares its parent as "^</xsl:text>
            <xsl:value-of select="$parent/@local"/>
            <xsl:text>" in the list of voids, but never reads it, remove it from there</xsl:text>
          </defect>
        </xsl:if>
      </xsl:for-each>
    </defects>
  </xsl:template>
</xsl:stylesheet>
