import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonOutput

/**
 * Exception Subprocess helper: extracts HTTP status, Camel exception message, and correlation IDs,
 * attaches a sanitized diagnostic note to the SAP CPI Message Processing Log (MPL),
 * and produces a structured JSON payload for downstream alerting or Data Store retry queues.
 */
Message processData(Message message) {
    def headers = message.getHeaders()
    def properties = message.getProperties()

    String correlationId = headers.get("SAP_CorrelationId") ?: properties.get("SAP_MessageProcessingLogID") ?: "N/A"
    String httpCode = headers.get("CamelHttpResponseCode")?.toString() ?: "N/A"
    String interfaceName = properties.get("InterfaceName")?.toString() ?: "Generic_Integration_Flow"
    def exception = properties.get("CamelExceptionCaught")
    String errorMessage = exception ? exception.getMessage() : (properties.get("CustomErrorMessage") ?: "Unknown integration error")

    def errorPayload = [
        timestamp     : java.time.Instant.now().toString(),
        interfaceName : interfaceName,
        correlationId : correlationId,
        httpStatusCode: httpCode,
        errorMessage  : errorMessage
    ]
    String errorJson = JsonOutput.prettyPrint(JsonOutput.toJson(errorPayload))

    if (messageLogFactory != null) {
        def messageLog = messageLogFactory.getMessageLog(message)
        if (messageLog != null) {
            messageLog.setStringProperty("FailedInterface", interfaceName)
            messageLog.setStringProperty("HttpStatusCode", httpCode)
            messageLog.addAttachmentAsString("Diagnostic_Error_Summary", errorJson, "application/json")
        }
    }

    message.setBody(errorJson)
    message.setHeader("Content-Type", "application/json")
    return message
}
