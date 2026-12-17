<?xml version="1.0" encoding="UTF-8"?>
<!--
  Filters out zero/negative accrual lines, sorts remaining lines by CostCenter and DocumentId,
  formats amounts to two decimals, and outputs RecordCount and TotalAmount.
-->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
  <xsl:strip-space elements="*"/>

  <xsl:template match="/AccrualReport">
    <AccrualDelivery>
      <ReportingPeriod><xsl:value-of select="Period"/></ReportingPeriod>
      <Currency><xsl:value-of select="Currency"/></Currency>
      <RecordCount><xsl:value-of select="count(AccrualLine[Amount &gt; 0])"/></RecordCount>
      <TotalAmount><xsl:value-of select="format-number(sum(AccrualLine[Amount &gt; 0]/Amount), '0.00')"/></TotalAmount>
      <Records>
        <xsl:for-each select="AccrualLine[Amount &gt; 0]">
          <xsl:sort select="CostCenter" data-type="text" order="ascending"/>
          <xsl:sort select="DocumentId" data-type="text" order="ascending"/>
          <Record>
            <DocId><xsl:value-of select="DocumentId"/></DocId>
            <CostCenter><xsl:value-of select="CostCenter"/></CostCenter>
            <Vendor><xsl:value-of select="VendorCode"/></Vendor>
            <Amount><xsl:value-of select="format-number(Amount, '0.00')"/></Amount>
          </Record>
        </xsl:for-each>
      </Records>
    </AccrualDelivery>
  </xsl:template>
</xsl:stylesheet>
