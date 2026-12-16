<?xml version="1.0" encoding="UTF-8"?>
<!--
* SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
* SPDX-License-Identifier: MIT
-->
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:eo="https://www.eolang.org" id="special-number-as-bytes" version="2.0">
  <xsl:import href="/org/eolang/funcs/lineno.xsl"/>
  <xsl:import href="/org/eolang/funcs/escape.xsl"/>
  <xsl:import href="/org/eolang/funcs/defect-context.xsl"/>
  <xsl:import href="/org/eolang/funcs/home-object.xsl"/>
  <xsl:output encoding="UTF-8" method="xml"/>
  <xsl:variable name="specials" as="element()*">
    <special bytes="7F-F8-00-00-00-00-00-00" name="nan"/>
    <special bytes="7F-F0-00-00-00-00-00-00" name="pinf"/>
    <special bytes="FF-F0-00-00-00-00-00-00" name="ninf"/>
  </xsl:variable>
  <xsl:template match="/">
    <defects>
      <xsl:if test="not(eo:home-object(/object/o[1]/@name, /object/metas/meta))">
        <xsl:for-each select="//o[@base='Φ.bytes']">
          <xsl:variable name="data" select="upper-case(normalize-space(string-join(o/text(), '')))"/>
          <xsl:variable name="special" select="$specials[@bytes = $data]"/>
          <xsl:if test="$special">
            <defect>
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
              <xsl:text>The bytes </xsl:text>
              <xsl:value-of select="eo:escape($data)"/>
              <xsl:text> spell out the special number "Q.</xsl:text>
              <xsl:value-of select="$special/@name"/>
              <xsl:text>", which should be referenced by its name instead</xsl:text>
            </defect>
          </xsl:if>
        </xsl:for-each>
      </xsl:if>
    </defects>
  </xsl:template>
</xsl:stylesheet>
