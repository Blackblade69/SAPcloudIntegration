<?xml version="1.0" encoding="UTF-8"?>
<!--
  Groups flat accrual line items by CostCenter using XSLT 1.0 Muenchian grouping
  and calculates the total accrual amount per CostCenter.
-->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
  <xsl:strip-space elements="*"/>

  <xsl:key name="kByCostCenter" match="AccrualLine" use="CostCenter"/>

  <xsl:template match="/AccrualReport">
    <AccrualSummary>
      <GeneratedPeriod><xsl:value-of select="Period"/></GeneratedPeriod>
      <Currency><xsl:value-of select="Currency"/></Currency>
      <CostCenters>
        <xsl:for-each select="AccrualLine[generate-id() = generate-id(key('kByCostCenter', CostCenter)[1])]">
          <xsl:variable name="cc" select="CostCenter"/>
          <CostCenterGroup>
            <CostCenter><xsl:value-of select="$cc"/></CostCenter>
            <LineCount><xsl:value-of select="count(key('kByCostCenter', $cc))"/></LineCount>
            <TotalAmount><xsl:value-of select="format-number(sum(key('kByCostCenter', $cc)/Amount), '0.00')"/></TotalAmount>
            <Items>
              <xsl:for-each select="key('kByCostCenter', $cc)">
                <Item>
                  <DocumentId><xsl:value-of select="DocumentId"/></DocumentId>
                  <VendorCode><xsl:value-of select="VendorCode"/></VendorCode>
                  <Amount><xsl:value-of select="format-number(Amount, '0.00')"/></Amount>
                </Item>
              </xsl:for-each>
            </Items>
          </CostCenterGroup>
        </xsl:for-each>
      </CostCenters>
    </AccrualSummary>
  </xsl:template>
</xsl:stylesheet>
