import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.xml.MarkupBuilder

/**
 * Converts an incoming JSON purchase order payload into a structured XML document
 * suitable for downstream SOAP/IDoc or graphical message mapping steps in SAP CPI.
 *
 * Mock/NDA-safe example using generic schemas.
 */
Message processData(Message message) {
    String body = message.getBody(String) ?: ""
    if (!body.trim()) {
        throw new IllegalArgumentException("Input JSON body is empty.")
    }

    def json = new JsonSlurper().parseText(body)
    def writer = new StringWriter()
    def xml = new MarkupBuilder(writer)
    xml.mkp.xmlDeclaration(version: "1.0", encoding: "UTF-8")

    xml.PurchaseOrder {
        OrderHeader {
            OrderId(json.orderId ?: "")
            VendorId(json.vendorId ?: "")
            Currency(json.currency ?: "USD")
            OrderDate(json.orderDate ?: "")
            TotalAmount(json.items ? json.items.collect { (it.quantity ?: 0) * (it.unitPrice ?: 0.0) }.sum() : 0.0)
        }
        OrderItems {
            (json.items ?: []).each { item ->
                Item {
                    LineNumber(item.lineNumber ?: "")
                    MaterialCode(item.materialCode ?: "")
                    Description(item.description ?: "")
                    Quantity(item.quantity ?: 0)
                    UnitPrice(item.unitPrice ?: 0.0)
                }
            }
        }
    }

    message.setBody(writer.toString())
    message.setHeader("Content-Type", "application/xml")
    return message
}
