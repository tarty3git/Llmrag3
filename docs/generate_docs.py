import os
from docx import Document as DocxDocument
from pptx import Presentation
from pptx.util import Inches, Pt
import openpyxl

def generate_word_spec():
    doc = DocxDocument()
    doc.add_heading('Software Development Document Environment (SDDE)', 0)
    doc.add_heading('Functional Specification & Walkthrough Document', level=1)

    doc.add_paragraph(
        "This document outlines the complete system specification and walkthrough instructions for "
        "the Software Development Document Environment. The system provides: \n"
        "- 7-Phase Document Deliverable Framework (P101 to P703)\n"
        "- Automatic Ingestion and File Polling Watcher\n"
        "- Maker-Checker Workflow Authorization\n"
        "- Local AI Retrieval-Augmented Generation (RAG) recommendations with FAISS & Ollama\n"
    )

    doc.add_heading('System Administration & Settings Configuration', level=2)
    doc.add_paragraph(
        "Administrators can toggle LDAP Windows Active Directory logins, SMS/Email simulator notifications, "
        "and edit system brand labels dynamically from the Admin Panel."
    )

    os.makedirs("docs", exist_ok=True)
    doc.save("docs/SDDE_Functional_Specification.docx")
    print("Generated docx functional specification.")

def generate_excel_matrix():
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "Deliverables Matrix"

    headers = ["Phase", "Document ID", "Deliverable Name", "Document Code", "Default Version"]
    ws.append(headers)

    data = [
        ["Phase 1: Initiation", "P101", "Project Charter", "SDM-P101", "1.0"],
        ["Phase 1: Initiation", "P102", "Feasibility Study", "SDM-P102", "1.0"],
        ["Phase 2: Requirements", "P201", "Requirement Specification Document", "SDM-P201", "1.0"],
        ["Phase 3: Design", "P301", "High Level Design", "SDM-P301", "1.0"],
        ["Phase 4: Implementation", "P401", "Source Code Delivery", "SDM-P401", "1.0"],
        ["Phase 5: Verification", "P501", "System Integration Test Report", "SDM-P501", "1.0"],
        ["Phase 6: Deployment", "P601", "Deployment Plan", "SDM-P601", "1.0"],
        ["Phase 7: Maintenance", "P701", "Post Implementation Review", "SDM-P701", "1.0"],
    ]

    for row in data:
        ws.append(row)

    wb.save("docs/SDDE_Deliverables_Matrix.xlsx")
    print("Generated xlsx deliverables matrix.")

def generate_pptx_slides():
    prs = Presentation()

    # Slide 1: Title
    slide_layout = prs.slide_layouts[0]
    slide = prs.slides.add_slide(slide_layout)
    title = slide.shapes.title
    subtitle = slide.placeholders[1]
    title.text = "SDDE System Presentation"
    subtitle.text = "Software Development Document Environment\nEnterprise Document Management & Local AI RAG"

    # Slide 2: Core Architecture
    slide_layout = prs.slide_layouts[1]
    slide = prs.slides.add_slide(slide_layout)
    shapes = slide.shapes
    title_shape = shapes.title
    title_shape.text = "Core Solution Pillars"

    body_shape = shapes.placeholders[1]
    tf = body_shape.text_frame
    tf.text = "1. Deliverable Document Compliance (7 Phase Tracking)"

    p = tf.add_paragraph()
    p.text = "2. File Watcher Automatic Polling Ingestion"
    p.level = 1

    p2 = tf.add_paragraph()
    p2.text = "3. Maker-Checker Integrity Verification"
    p2.level = 1

    p3 = tf.add_paragraph()
    p3.text = "4. Local AI Retrieval Augmented Generation Assistant"
    p3.level = 1

    prs.save("docs/SDDE_System_Presentation.pptx")
    print("Generated pptx presentation slides.")

if __name__ == "__main__":
    generate_word_spec()
    generate_excel_matrix()
    generate_pptx_slides()
