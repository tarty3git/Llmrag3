# Functional Walkthrough & Instructions Guide
## Software Development Document Environment (SDDE)

---

## 1. Quick Start Walkthrough

### 1.1 Local Demo Mode (H2 Database)
1. Ensure Java 21 development kit and Maven are installed.
2. Build the package:
   ```bash
   ./build.bat   # (Windows)
   ./build.sh    # (Linux)
   ```
3. Run the application:
   ```bash
   ./start.bat   # (Windows)
   ./start.sh    # (Linux)
   ```
4. Access the web interface at `http://localhost:8080`.

### 1.2 Access & Roles
The system seeds three roles on initial execution:
- **System Admin:** `admin` / `admin123`
- **Maker (Engineer):** `maker` / `maker123`
- **Checker (Approver):** `checker` / `checker123`

---

## 2. Using Core Functions

### 2.1 Submitting a Deliverable Document (Maker Flow)
1. Log in as `maker` with password `maker123`.
2. Locate the target deliverable under one of the 7 phases (e.g. `P101: Project Charter`).
3. Click the Upload button and select any document (Word, Excel, PowerPoint, XML, TXT).
4. The system automatically parses the content and updates the status to **PENDING APPROVAL**.

### 2.2 Dynamic File Polling Folder Watcher Ingestion
1. Move any file named starting with `P101` or `P201` (e.g., `P101_ProjectCharter_V1.xlsx`) into the folder `./polling_folder`.
2. Within 10 seconds, the background thread detects the file, parses it, creates the approval transition, and deletes the file from the polling folder.

### 2.3 Reviewing & Approving Submissions (Checker Flow)
1. Log in as `checker` with password `checker123`.
2. Enter the **Approver Console** or click on the document card in the 7-Phase workspace.
3. Review the parsed document content in the real-time preview frame.
4. Input comments and click **Approve** or **Reject**.
5. Logged checker comments and updated statuses are propagated instantly to the Maker's view.

### 2.4 Using the AI Recommendation Bot (RAG Flow)
1. Start your local Ollama instance with `llama3.2:latest` pulled.
2. Ensure the Flask RAG service is active at `http://localhost:5000`.
3. Open the **AI LLM RAG Recommendation** tab.
4. Input queries like *"What recommendations do you have for High Level Design P301?"*
5. The system queries the FAISS flat index, retrieves citations, and streams local AI advice.
