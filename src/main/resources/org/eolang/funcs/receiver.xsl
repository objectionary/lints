<?xml version="1.0" encoding="UTF-8"?>
<!--
* SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
* SPDX-License-Identifier: MIT
-->
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:eo="https://www.eolang.org" xmlns:xs="http://www.w3.org/2001/XMLSchema" id="receiver" version="2.0">
  <!--
  The parser turns a read of the receiver of a formation, through a bare
  "^" or through its name, like "p" in "[^p x]", into a "ξ.ρ…" reference
  with one "ρ" hop per formation it climbs out of. Both "unnamed-receiver"
  and "unused-parent" look at these hops, from opposite sides, so they
  share the functions here.
  -->
  <!--
  The number of leading "ρ" hops in a "ξ.ρ…" reference, including a bare
  "ξ.ρ" or "ξ.ρ.ρ" with nothing after the hops.
  -->
  <xsl:function name="eo:rho-hops" as="xs:integer">
    <xsl:param name="base" as="xs:string"/>
    <xsl:sequence select="xs:integer(string-length(replace($base, '^ξ((\.ρ)+)(\..*)?$', '$1')) div 2)"/>
  </xsl:function>
  <!--
  The formations between a read and the formation it sits in.
  -->
  <xsl:function name="eo:between" as="element()*">
    <xsl:param name="read" as="element()"/>
    <xsl:param name="formation" as="element()"/>
    <xsl:sequence select="$read/ancestor::o[not(@base)][ancestor::o[. is $formation]]"/>
  </xsl:function>
  <!--
  A read climbs out of the formation when it makes more "ρ" hops than
  there are formations between it and the formation. The parser counts
  these hops the same way for "^.^.bar" and for "p.bar", even when a
  formation in between declares a receiver of its own, thus such a read
  may still be meant for the receiver of the formation.
  -->
  <xsl:function name="eo:climbs" as="xs:boolean">
    <xsl:param name="read" as="element()"/>
    <xsl:param name="formation" as="element()"/>
    <xsl:sequence select="matches($read/@base, '^ξ\.ρ(\.|$)') and eo:rho-hops($read/@base) gt count(eo:between($read, $formation))"/>
  </xsl:function>
  <!--
  A read surely reaches the receiver of the formation when it climbs out
  of it and none of the formations in between declares a receiver of its
  own, which would stop the hops.
  -->
  <xsl:function name="eo:reaches" as="xs:boolean">
    <xsl:param name="read" as="element()"/>
    <xsl:param name="formation" as="element()"/>
    <xsl:sequence select="eo:climbs($read, $formation) and not(eo:between($read, $formation)/o[@name='ρ' and @base='∅'])"/>
  </xsl:function>
</xsl:stylesheet>
