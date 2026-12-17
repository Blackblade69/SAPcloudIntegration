# SAP Cloud Integration (CPI) Portfolio

A collection of NDA-safe, reusable **SAP BTP Integration Suite (Cloud Integration / CPI)** Groovy scripts, XSLT transformations, enterprise iFlow architecture blueprints, Postman API test kits, and production support runbooks using mock/synthetic schemas.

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
- [`01_json_to_xml_transform.groovy`](./groovy-scripts/01_json_to_xml_transform.groovy) — Converts incoming JSON purchase orders into structured XML using `JsonSlurper` and `MarkupBuilder`.
- [`02_employee_delta_comparison.groovy`](./groovy-scripts/02_employee_delta_comparison.groovy) — Compares parallel employee snapshots to classify `NEW`, `INACTIVE`, and `ON_LEAVE` records.
- [`03_dynamic_odata_filter_window.groovy`](./groovy-scripts/03_dynamic_odata_filter_window.groovy) — Builds dynamic UTC ISO-8601 `$filter` windows for scheduled 15-minute batch jobs and timestamped export filenames.
- [`04_mpl_attachment_and_error_logger.groovy`](./groovy-scripts/04_mpl_attachment_and_error_logger.groovy) — Captures exception metadata, writes Message Processing Log (MPL) attachments, and builds structured alert JSON.
- [`samples/`](./groovy-scripts/samples/) — Synthetic mock JSON payloads (`mock_order.json`, `mock_employees_prev.json`, `mock_employees_curr.json`).

### 2. XSLT Mappings ([`xslt-mappings/`](./xslt-mappings/))
- [`01_strip_empty_nodes_and_namespaces.xsl`](./xslt-mappings/01_strip_empty_nodes_and_namespaces.xsl) — Removes empty leaf nodes and strips XML namespaces prior to downstream mapping.
- [`02_group_accrual_lines_by_cost_center.xsl`](./xslt-mappings/02_group_accrual_lines_by_cost_center.xsl) — Aggregates financial accrual line items by `CostCenter` using XSLT 1.0 Muenchian grouping.
- [`samples/mock_accrual_input.xml`](./xslt-mappings/samples/mock_accrual_input.xml) — Mock XML test input for XSLT validation.

### 3. Enterprise Integration Patterns ([`integration-patterns/`](./integration-patterns/))
- [`01_multicast_join_gather.md`](./integration-patterns/01_multicast_join_gather.md) — Parallel Multicast -> Join -> Gather employee data comparison flow.
- [`02_odata_pagination_to_cloud_storage.md`](./integration-patterns/02_odata_pagination_to_cloud_storage.md) — Scheduled OData delta polling with pagination, XSLT aggregation, and cloud storage export.
- [`03_exception_subprocess_and_retry.md`](./integration-patterns/03_exception_subprocess_and_retry.md) — Exception Subprocess error handling, Data Store retry queues, and support alerting.

### 4. API Testing & Production Operations
- [`postman/sap_cpi_oauth_odata_collection.json`](./postman/sap_cpi_oauth_odata_collection.json) — Postman v2.1 collection demonstrating OAuth 2.0 Client Credentials token retrieval and endpoint assertions.
- [`postman/environment.template.json`](./postman/environment.template.json) — Sanitized Postman environment template with placeholder variables (no credentials stored).
- [`CPI_PRODUCTION_RUNBOOK.md`](./CPI_PRODUCTION_RUNBOOK.md) — Production troubleshooting matrix for `401/403`, `429`, SFTP, SSL Keystore, and payload parsing failures.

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
