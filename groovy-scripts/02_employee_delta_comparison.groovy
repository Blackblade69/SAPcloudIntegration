import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonOutput
import groovy.json.JsonSlurper

/**
 * Compares two employee snapshots ("previous" and "current") gathered from parallel
 * Multicast/Join branches and categorizes NEW, INACTIVE, and ON_LEAVE employees.
 *
 * Expects input JSON with top-level keys: { "previous": [...], "current": [...] }
 * Mock/NDA-safe example using synthetic employee records.
 */
Message processData(Message message) {
    String body = message.getBody(String) ?: ""
    if (!body.trim()) {
        throw new IllegalArgumentException("Input comparison JSON payload is empty.")
    }

    def payload = new JsonSlurper().parseText(body)
    List previousList = payload.previous ?: []
    List currentList = payload.current ?: []

    Map<String, Map> prevById = previousList.collectEntries { [(it.employeeId as String): it] }
    Map<String, Map> currById = currentList.collectEntries { [(it.employeeId as String): it] }

    List newHires = []
    List inactiveUsers = []
    List longLeaveUsers = []

    currById.each { empId, curr ->
        Map prev = prevById[empId]
        String status = (curr.status ?: "").toUpperCase()

        if (!prev) {
            newHires << [employeeId: empId, name: curr.name, department: curr.department, status: status]
        }
        if (status == "INACTIVE" && (!prev || (prev.status ?: "").toUpperCase() != "INACTIVE")) {
            inactiveUsers << [employeeId: empId, name: curr.name, department: curr.department, effectiveDate: curr.updatedAt]
        } else if (status == "ON_LEAVE" && (curr.leaveDays ?: 0) >= 30) {
            longLeaveUsers << [employeeId: empId, name: curr.name, department: curr.department, leaveDays: curr.leaveDays]
        }
    }

    // Flag employees missing from the latest active snapshot as inactive
    prevById.each { empId, prev ->
        if (!currById.containsKey(empId)) {
            inactiveUsers << [employeeId: empId, name: prev.name, department: prev.department, reason: "Missing in current snapshot"]
        }
    }

    def result = [
        summary: [
            previousCount : previousList.size(),
            currentCount  : currentList.size(),
            newCount      : newHires.size(),
            inactiveCount : inactiveUsers.size(),
            longLeaveCount: longLeaveUsers.size()
        ],
        newHires      : newHires,
        inactiveUsers : inactiveUsers,
        longLeaveUsers: longLeaveUsers
    ]

    message.setProperty("DeltaRecordCount", newHires.size() + inactiveUsers.size() + longLeaveUsers.size())
    message.setBody(JsonOutput.prettyPrint(JsonOutput.toJson(result)))
    message.setHeader("Content-Type", "application/json")
    return message
}
