<?xml version="1.0" encoding="UTF-8"?>
<!--
* SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
* SPDX-License-Identifier: MIT
-->
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:eo="https://www.eolang.org" xmlns:xs="http://www.w3.org/2001/XMLSchema" version="2.0" id="unnamed-receiver">
  <xsl:import href="/org/eolang/funcs/lineno.xsl"/>
  <xsl:import href="/org/eolang/funcs/escape.xsl"/>
  <xsl:import href="/org/eolang/funcs/defect-context.xsl"/>
  <xsl:output encoding="UTF-8" method="xml"/>
  <!--
  A formation that declares its receiver as a bare "^", like "[^ x]",
  and then reads it, must give it a name, like "[^p x]", and read it as
  "p". The parser turns both "^.bar" and "p.bar" into "ξ.ρ.bar" and keeps
  the name only in "@local" of the "ρ" void, thus a read of the receiver
  of an unnamed one is always written as a bare "^". A read reaches the
  receiver of the formation when it makes more "ρ" hops than there are
  formations between it and the formation, and none of those formations
  declares a receiver of its own, which would stop the hops.
  -->
  <xsl:function name="eo:hops" as="xs:integer">
    <xsl:param name="base" as="xs:string"/>
    <xsl:sequence select="xs:integer(string-length(replace($base, '^ξ((\.ρ)+)(\..*)?$', '$1')) div 2)"/>
  </xsl:function>
  <xsl:function name="eo:reaches" as="xs:boolean">
    <xsl:param name="read" as="element()"/>
    <xsl:param name="formation" as="element()"/>
    <xsl:variable name="between" select="$read/ancestor::o[not(@base)][ancestor::o[. is $formation]]"/>
    <xsl:sequence select="eo:hops($read/@base) gt count($between) and not($between/o[@name='ρ' and @base='∅'])"/>
  </xsl:function>
  <xsl:function name="eo:owner" as="xs:string">
    <xsl:param name="formation"/>
    <xsl:variable name="name" select="($formation/@local, $formation/@name)[1]"/>
    <xsl:sequence select="if ($name) then concat('object ', eo:escape($name)) else 'anonymous object'"/>
  </xsl:function>
  <xsl:template match="/">
    <defects>
      <xsl:for-each select="//o[not(@base) and o[@name='ρ' and @base='∅' and not(@local)]]">
        <xsl:variable name="formation" select="."/>
        <xsl:if test="some $read in .//o[matches(@base, '^ξ\.ρ(\.|$)')] satisfies eo:reaches($read, $formation)">
          <xsl:variable name="receiver" select="o[@name='ρ' and @base='∅'][1]"/>
          <xsl:variable name="line" select="eo:lineno($receiver/@line)"/>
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
            <xsl:text> reads its receiver through a bare "^", name it in the list of voids, like "[^p]", and read it as "p"</xsl:text>
          </defect>
        </xsl:if>
      </xsl:for-each>
    </defects>
  </xsl:template>
</xsl:stylesheet>
