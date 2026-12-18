# SAP Cloud Integration (CPI) Portfolio

A practical, NDA-safe collection of **SAP BTP Integration Suite (Cloud Integration / CPI)** Groovy scripts, XSLT transformations, iFlow pattern notes, Postman test requests, and everyday support checklists using synthetic mock payloads.

---

## Technical Focus

| Area | Technologies & Patterns |
| :--- | :--- |
| **SAP Integration Platforms** | SAP BTP Integration Suite (Cloud Integration / CPI), SAP CPI-DS |
| **Adapters & Protocols** | REST, SOAP, OData, SFTP, HTTP, Mail |
| **Scripting & Mapping** | Groovy Scripting, Graphical Message Mappings, XSLT, Value Mappings |
| **Integration Patterns** | Multicast, Join, Gather, Content Modifier, Exception Subprocesses, Data Stores, Real-Time & Batch Flows |
| **Data Formats & Security** | XML, JSON, CSV, Flat Files, IDocs, OAuth 2.0, Basic Auth, Keystore / Client Certificates, SFTP Security |
| **Testing & Lifecycle** | Postman, Azure Blob Storage, Git Versioning, Manual Transport Export/Import |

---

## Repository Contents

### 1. Groovy Scripts ([`groovy-scripts/`](./groovy-scripts/))
- [`01_json_to_xml_transform.groovy`](./groovy-scripts/01_json_to_xml_transform.groovy) — Converts incoming JSON orders into structured XML using `JsonSlurper` and `MarkupBuilder`.
- [`02_employee_delta_comparison.groovy`](./groovy-scripts/02_employee_delta_comparison.groovy) — Compares two employee snapshots to classify `NEW`, `INACTIVE`, and `ON_LEAVE` records.
- [`03_dynamic_odata_filter_window.groovy`](./groovy-scripts/03_dynamic_odata_filter_window.groovy) — Builds dynamic UTC ISO-8601 `$filter` windows for scheduled 15-minute batch jobs and timestamped filenames.
- [`04_mpl_attachment_and_error_logger.groovy`](./groovy-scripts/04_mpl_attachment_and_error_logger.groovy) — Attaches error details to Message Processing Logs (MPL) and prepares alert JSON inside an Exception Subprocess.
- [`samples/`](./groovy-scripts/samples/) — Mock JSON payloads ([`mock_order.json`](./groovy-scripts/samples/mock_order.json), [`mock_employees_prev.json`](./groovy-scripts/samples/mock_employees_prev.json), [`mock_employees_curr.json`](./groovy-scripts/samples/mock_employees_curr.json)).

### 2. XSLT Mappings ([`xslt-mappings/`](./xslt-mappings/))
- [`01_strip_empty_nodes_and_namespaces.xsl`](./xslt-mappings/01_strip_empty_nodes_and_namespaces.xsl) — Removes empty XML tags and strips namespaces prior to Graphical Message Mapping.
- [`02_flatten_nested_xml_for_csv.xsl`](./xslt-mappings/02_flatten_nested_xml_for_csv.xsl) — Flattens nested header + line-item XML into repeating `<Row>` elements ready for CPI's XML-to-CSV Converter.
- [`03_filter_and_sort_accruals.xsl`](./xslt-mappings/03_filter_and_sort_accruals.xsl) — Filters out zero-amount lines, sorts records by `CostCenter` and `DocumentId`, and adds `RecordCount` & `TotalAmount`.
- [`04_wrap_soap_envelope.xsl`](./xslt-mappings/04_wrap_soap_envelope.xsl) — Wraps a mapped XML payload inside a standard SOAP 1.1 Envelope.
- [`samples/`](./xslt-mappings/samples/) — Mock XML test inputs ([`mock_accrual_input.xml`](./xslt-mappings/samples/mock_accrual_input.xml) and [`mock_nested_order.xml`](./xslt-mappings/samples/mock_nested_order.xml)).

### 3. Integration Pattern Notes ([`integration-patterns/`](./integration-patterns/))
- [`01_multicast_join_gather.md`](./integration-patterns/01_multicast_join_gather.md) — Parallel Multicast -> Join -> Gather employee data comparison flow.
- [`02_odata_pagination_to_cloud_storage.md`](./integration-patterns/02_odata_pagination_to_cloud_storage.md) — Scheduled OData extraction with pagination and cloud storage/SFTP export.
- [`03_exception_subprocess_and_retry.md`](./integration-patterns/03_exception_subprocess_and_retry.md) — Exception Subprocess error handling, Data Store persistence, and support alerting.

### 4. API Testing & Support Notes
- [`postman/README.md`](./postman/README.md) — Guide to testing CPI HTTPS/SOAP endpoints and OData APIs in Postman.
- [`postman/sap_cpi_oauth_odata_collection.json`](./postman/sap_cpi_oauth_odata_collection.json) — 4-request Postman collection (OAuth 2.0 token, JSON REST call, SOAP XML call, and OData GET check).
- [`postman/environment.template.json`](./postman/environment.template.json) — Placeholder Postman environment template (no real credentials).
- [`SUPPORT_NOTES.md`](./SUPPORT_NOTES.md) — Everyday troubleshooting checklist for `401/403`, SFTP, XML/JSON mapping, and timeout errors.

---

## Standard iFlow Processing Blueprint

```mermaid
flowchart LR
    A["Sender (HTTPS / Timer / SFTP)"] --> B["Content Modifier"]
    B --> C["Request Reply (OData / REST / SOAP)"]
    C --> D["Mapping / Groovy / XSLT"]
    D --> E["Receiver Adapter (REST / SFTP / Blob / Mail)"]
    E --> F["End"]
    D -.->|Error| G["Exception Subprocess + MPL Log + Alert"]
```
