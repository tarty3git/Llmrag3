# Functional Specification Document
## Software Development Document Environment (SDDE)
### com.cth.sdm Package Suite

---

## 1. Document Control
- **Title:** Functional Specification Document for Software Development Document Environment (SDDE)
- **Version:** 1.0.0
- **Author:** Senior Systems Architect / Expert Software Engineer
- **Status:** APPROVED

---

## 2. Product Overview
The **Software Development Document Environment (SDDE)** is an enterprise-grade web application designed to orchestrate and track deliverable compliance through the standard 7 phases of the software development lifecycle (SDLC). The application combines robust document control, automatic file ingestion watchers, maker-checker authorization workflows, dynamic security audit logging, and a cutting-edge local **Retrieval-Augmented Generation (RAG)** engine powered by Ollama and FAISS.

---

## 3. Key Core Features & System Specifications

### 3.1 7-Phase Document Deliverable Framework
The system enforces tracking across seven custom categories:
1. **Initiation:** Project Charter, Feasibility Study, Business Case
2. **Requirements:** Requirement Specification Document, Use Case Document, System Architecture Document
3. **Design:** High Level Design, Low Level Design, Database Schema Design
4. **Implementation:** Source Code Delivery, Unit Test Plan, Build Walkthrough Instructions
5. **Verification:** System Integration Test Report, User Acceptance Test Plan, UAT Signoff
6. **Deployment:** Deployment Plan, User Manual / Walkthrough, Operations Support Guide
7. **Maintenance/Closure:** Post Implementation Review, Project Sign-off, Lessons Learned Report

### 3.2 Dynamic Configurable Auto Ingestion
- **Polling Watcher Folder:** The backend automatically polls a configurable directory (e.g., `./polling_folder`) every 10 seconds.
- **Auto Pickup:** Any files named matching the template deliverable prefix (e.g. `P101_project_charter.xlsx` or `P201_spec.docx`) are automatically ingested, parsed by specialized application handlers, and routed to checker approval queue.

### 3.3 Maker-Checker Approval Workflow
- **Maker:** Can upload or submit files for the deliverables.
- **Checker:** Evaluates the deliverable details, views parsed contents online, and executes Approval or Rejection with comments.

### 3.4 Local AI RAG Recommendation Assistant
- **Parsing:** Documents are parsed and partitioned into manageable semantic chunks.
- **FAISS Vector Indexing:** Sentence-level chunks are mapped to high-dimension embedding spaces (`sentence-transformers` / `nomic-embed-text`) and stored in a high-speed flat vector index.
- **Chat Recommendations:** Checker and Makers can prompt the LLM Chat Assistant to retrieve context-rich citations and recommendation guides for any SDLC deliverables.

### 3.5 Security Controls & Toggle Settings
- **LDAP Windows Active Directory Mocking:** Fully toggleable from the dashboard.
- **SMS/Email Simulators:** MFA toggles available to simulate alerts on logins or checker notifications.
- **Audit Trails:** Date/time timestamps logged immutably for file changes, status updates, and login validation.

---

## 4. Technology Stack
- **Backend Framework:** Spring Boot (v3.2.4), Java 21
- **Database Support:** Oracle, PostgreSQL, Microsoft SQL Server, H2 (for dev/demo execution)
- **Document Parsing Core:** Apache POI (Word, Excel, PowerPoint), javax.xml, openpyxl, python-docx, python-pptx, pypdf
- **AI RAG Core:** Flask (Python), FAISS vector store, SentenceTransformers embedding, local Ollama (Llama3.2)
- **Frontend Layer:** React Single-Page App with Tailwind CSS

---

## 5. JUnit Testing Framework
Standard JUnit tests verify user registrations, lock management, LDAP simulation overrides, and document watcher polling logic.
