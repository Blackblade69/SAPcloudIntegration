<?xml version="1.0" encoding="UTF-8"?>
<!--
  Flattens nested Order Header + Line Items XML into repeating <Row> records
  so SAP CPI's XML-to-CSV Converter can output a clean flat file for SFTP or Azure Blob.
-->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="xml" indent="yes" encoding="UTF-8"/>
  <xsl:strip-space elements="*"/>

  <xsl:template match="/PurchaseOrder">
    <Rows>
      <xsl:for-each select="OrderItems/Item">
        <Row>
          <OrderId><xsl:value-of select="../../OrderHeader/OrderId"/></OrderId>
          <VendorId><xsl:value-of select="../../OrderHeader/VendorId"/></VendorId>
          <Currency><xsl:value-of select="../../OrderHeader/Currency"/></Currency>
          <OrderDate><xsl:value-of select="../../OrderHeader/OrderDate"/></OrderDate>
          <LineNumber><xsl:value-of select="LineNumber"/></LineNumber>
          <MaterialCode><xsl:value-of select="MaterialCode"/></MaterialCode>
          <Quantity><xsl:value-of select="Quantity"/></Quantity>
          <UnitPrice><xsl:value-of select="format-number(UnitPrice, '0.00')"/></UnitPrice>
        </Row>
      </xsl:for-each>
    </Rows>
  </xsl:template>
</xsl:stylesheet>
