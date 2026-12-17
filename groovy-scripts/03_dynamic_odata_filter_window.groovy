import com.sap.gateway.ip.core.customdev.util.Message
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Computes an ISO-8601 UTC polling window for scheduled batch iFlows (default: 15 minutes)
 * and sets exchange properties for OData $filter queries and timestamped file exports.
 *
 * Exchange Properties Read:
 *   - PollingWindowMinutes (optional, defaults to "15")
 *   - LastSuccessfulSync   (optional ISO-8601 timestamp from Data Store)
 *
 * Exchange Properties Set:
 *   - ODataFilterWindow
 *   - CurrentSyncTimestamp
 *   - ExportFileName
 */
Message processData(Message message) {
    def properties = message.getProperties()
    int windowMinutes = (properties.get("PollingWindowMinutes") ?: "15").toString().toInteger()
    String lastSync = properties.get("LastSuccessfulSync")?.toString()?.trim()

    Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS)
    Instant windowStart = lastSync ? Instant.parse(lastSync) : now.minus(windowMinutes, ChronoUnit.MINUTES)

    String startIso = DateTimeFormatter.ISO_INSTANT.format(windowStart)
    String endIso = DateTimeFormatter.ISO_INSTANT.format(now)
    String fileStamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
        .withZone(ZoneOffset.UTC)
        .format(now)

    String odataFilter = "LastModifiedAt ge datetimeoffset'${startIso}' and LastModifiedAt le datetimeoffset'${endIso}'"

    message.setProperty("ODataFilterWindow", odataFilter)
    message.setProperty("CurrentSyncTimestamp", endIso)
    message.setProperty("ExportFileName", "accrual_report_${fileStamp}.json")
    return message
}
