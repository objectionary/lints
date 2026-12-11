<?xml version="1.0" encoding="UTF-8"?>
<!--
* SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
* SPDX-License-Identifier: MIT
-->
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:eo="https://www.eolang.org" xmlns:xs="http://www.w3.org/2001/XMLSchema" version="2.0" id="unnamed-receiver">
  <xsl:import href="/org/eolang/funcs/lineno.xsl"/>
  <xsl:import href="/org/eolang/funcs/escape.xsl"/>
  <xsl:import href="/org/eolang/funcs/defect-context.xsl"/>
  <xsl:import href="/org/eolang/funcs/receiver.xsl"/>
  <xsl:output encoding="UTF-8" method="xml"/>
  <!--
  A formation that declares its receiver as a bare "^", like "[^ x]",
  and then reads it, must give it a name, like "[^p x]", and read it as
  "p". The parser turns both "^.bar" and "p.bar" into "ξ.ρ.bar" and keeps
  the name only in "@local" of the "ρ" void, thus a read of the receiver
  of an unnamed one is always written as a bare "^". Only a read that
  surely reaches the receiver, as "eo:reaches" tells, is reported.
  -->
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
