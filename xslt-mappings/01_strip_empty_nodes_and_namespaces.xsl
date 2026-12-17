<?xml version="1.0" encoding="UTF-8"?>
<!--
  Strips XML namespaces and omits empty leaf elements so downstream
  SAP CPI Graphical Message Mappings or JSON converters receive clean payloads.
-->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
  <xsl:strip-space elements="*"/>

  <!-- Remove elements that have neither text content nor child elements -->
  <xsl:template match="*[not(node())]"/>

  <!-- Copy elements without namespace prefixes/URIs -->
  <xsl:template match="*">
    <xsl:element name="{local-name()}">
      <xsl:apply-templates select="@*|node()"/>
    </xsl:element>
  </xsl:template>

  <!-- Copy attributes without namespace prefixes -->
  <xsl:template match="@*">
    <xsl:attribute name="{local-name()}">
      <xsl:value-of select="."/>
    </xsl:attribute>
  </xsl:template>
</xsl:stylesheet>
