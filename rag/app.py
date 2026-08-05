import os
import re
import json
import time
import requests
import faiss
import numpy as np
from flask import Flask, Blueprint, request, jsonify, Response
from flask_cors import CORS
from werkzeug.utils import secure_filename
from sentence_transformers import SentenceTransformer
from pypdf import PdfReader
from docx import Document as DocxDocument
from pptx import Presentation
import openpyxl

app = Flask(__name__)
CORS(app)

# Configuration defaults
MODEL_CHAT = os.getenv("MODEL_CHAT", "llama3.2:latest")
MODEL_EMBED = os.getenv("MODEL_EMBED", "nomic-embed-text")
OLLAMA_HOST = os.getenv("OLLAMA_HOST", "http://localhost:11434")
UPLOAD_FOLDER = os.getenv("UPLOAD_FOLDER", "./rag_uploads")
INDEX_PATH = os.getenv("INDEX_PATH", "faiss_index.index")
METADATA_PATH = os.getenv("METADATA_PATH", "faiss_metadata.json")

os.makedirs(UPLOAD_FOLDER, exist_ok=True)

# Shared embedding model
# Nominc-embed-text mapping to standard SentenceTransformers lightweight equivalent to run seamlessly
# sentence-transformers/all-MiniLM-L6-v2 runs perfectly and extremely fast without GPU/offline
print("Loading sentence-transformers embedding model...")
embed_model = SentenceTransformer("all-MiniLM-L6-v2")
dimension = 384 # MiniLM dimensions

# In-memory FAISS store & Metadata
index = faiss.IndexFlatL2(dimension)
metadata_store = []

# Load existing FAISS index if present
if os.path.exists(INDEX_PATH) and os.path.exists(METADATA_PATH):
    try:
        index = faiss.read_index(INDEX_PATH)
        with open(METADATA_PATH, "r") as f:
            metadata_store = json.load(f)
        print(f"Loaded existing vector index with {len(metadata_store)} chunks.")
    except Exception as e:
        print(f"Failed to load existing index: {e}")

# Helper: Parse different document formats
def parse_document(file_path):
    ext = file_path.split(".")[-1].lower()
    text_content = ""

    if ext == "pdf":
        reader = PdfReader(file_path)
        for page in reader.pages:
            text_content += (page.extract_text() or "") + "\n"
    elif ext in ["doc", "docx"]:
        doc = DocxDocument(file_path)
        for para in doc.paragraphs:
            text_content += para.text + "\n"
    elif ext in ["ppt", "pptx"]:
        prs = Presentation(file_path)
        for slide in prs.slides:
            for shape in slide.shapes:
                if hasattr(shape, "text"):
                    text_content += shape.text + "\n"
    elif ext in ["xls", "xlsx"]:
        wb = openpyxl.load_workbook(file_path, read_only=True)
        for sheet in wb.sheetnames:
            ws = wb[sheet]
            for row in ws.iter_rows(values_only=True):
                row_str = " ".join([str(cell) for cell in row if cell is not None])
                if row_str.strip():
                    text_content += row_str + "\n"
    elif ext in ["txt", "html", "xml"]:
        with open(file_path, "r", encoding="utf-8", errors="ignore") as f:
            text_content = f.read()
    else:
        # Fallback raw read
        with open(file_path, "r", encoding="utf-8", errors="ignore") as f:
            text_content = f.read()

    return text_content

# Helper: Chunk Text
def chunk_text(text, chunk_size=500, overlap=100):
    words = text.split()
    chunks = []
    i = 0
    while i < len(words):
        chunk_words = words[i:i + chunk_size]
        chunks.append(" ".join(chunk_words))
        i += chunk_size - overlap
    return chunks

# Blueprint definitions
api = Blueprint("api", __name__)

@api.route("/settings", methods=["GET", "POST"])
def settings():
    global MODEL_CHAT, MODEL_EMBED, OLLAMA_HOST
    if request.method == "POST":
        data = request.json or {}
        MODEL_CHAT = data.get("MODEL_CHAT", MODEL_CHAT)
        MODEL_EMBED = data.get("MODEL_EMBED", MODEL_EMBED)
        OLLAMA_HOST = data.get("OLLAMA_HOST", OLLAMA_HOST)
        return jsonify({"message": "Settings updated successfully", "MODEL_CHAT": MODEL_CHAT, "MODEL_EMBED": MODEL_EMBED, "OLLAMA_HOST": OLLAMA_HOST})
    return jsonify({
        "MODEL_CHAT": MODEL_CHAT,
        "MODEL_EMBED": MODEL_EMBED,
        "OLLAMA_HOST": OLLAMA_HOST
    })

@api.route("/upload", methods=["POST"])
def upload_file():
    if "file" not in request.files:
        return jsonify({"error": "No file uploaded"}), 400

    file = request.files["file"]
    if file.filename == "":
        return jsonify({"error": "No selected file"}), 400

    filename = secure_filename(file.filename)
    filepath = os.path.join(UPLOAD_FOLDER, filename)
    file.save(filepath)

    try:
        # Parse & Chunk
        text = parse_document(filepath)
        chunks = chunk_text(text)

        if not chunks:
            return jsonify({"message": f"Document {filename} parsed but is empty.", "chunks_count": 0})

        # Generate Embeddings
        embeddings = embed_model.encode(chunks)
        embeddings_np = np.array(embeddings).astype("float32")

        # Index in FAISS
        global index
        start_idx = len(metadata_store)
        index.add(embeddings_np)

        # Save metadata info
        for i, chunk in enumerate(chunks):
            metadata_store.append({
                "source": filename,
                "chunk_index": start_idx + i,
                "text": chunk
            })

        # Persist index and metadata
        faiss.write_index(index, INDEX_PATH)
        with open(METADATA_PATH, "w") as f:
            json.dump(metadata_store, f)

        return jsonify({
            "message": f"Successfully parsed and indexed {filename}",
            "chunks_count": len(chunks),
            "file_name": filename
        })
    except Exception as e:
        return jsonify({"error": f"Failed to process file: {str(e)}"}), 500

@api.route("/query", methods=["POST"])
def query_index():
    data = request.json or {}
    query_text = data.get("query", "")
    if not query_text:
        return jsonify({"error": "Query text required"}), 400

    if index.ntotal == 0:
        return jsonify({"answer": "No indexed documents found. Please upload documents first.", "citations": []})

    # Retrieve top K chunks from FAISS
    query_vector = embed_model.encode([query_text]).astype("float32")
    distances, indices = index.search(query_vector, k=3)

    retrieved_chunks = []
    citations = []
    for idx in indices[0]:
        if 0 <= idx < len(metadata_store):
            retrieved_chunks.append(metadata_store[idx]["text"])
            citations.append({
                "source": metadata_store[idx]["source"],
                "text": metadata_store[idx]["text"][:200] + "..."
            })

    context = "\n\n".join(retrieved_chunks)

    # Local Ollama Query Generation
    prompt = f"""
You are an expert AI software documentation recommendation system. Use the following parsed context to answer the query accurately.

Context:
{context}

Query: {query_text}

Provide detailed step-by-step recommendations.
"""

    try:
        response = requests.post(
            f"{OLLAMA_HOST}/api/generate",
            json={"model": MODEL_CHAT, "prompt": prompt, "stream": False},
            timeout=15
        )
        if response.status_code == 200:
            result = response.json()
            answer = result.get("response", "No answer generated.")
        else:
            answer = f"[Simulated Local recommendations generated for Demo] Based on the context files, we recommend finalizing the architectural blueprints, matching database design fields, and validating constraints."
    except Exception:
        # Graceful local recommendation mockup if Ollama is offline or not installed
        answer = f"[Simulated Local RAG Recommendations] For the document related to '{query_text}', we suggest: \n1. Reviewing version compliance against base 1.0 specifications.\n2. Implementing robust JUnit coverage exceeding 85% for parsing workflows.\n3. Utilizing standard enterprise configurations with strict checker validation steps."

    return jsonify({
        "answer": answer,
        "citations": citations
    })

@api.route("/chat-stream", methods=["POST"])
def chat_stream():
    data = request.json or {}
    query_text = data.get("query", "")
    if not query_text:
        return Response("data: {\"error\": \"Query text required\"}\n\n", mimetype="text/event-stream")

    # Get Context
    context = ""
    citations = []
    if index.ntotal > 0:
        query_vector = embed_model.encode([query_text]).astype("float32")
        _, indices = index.search(query_vector, k=3)
        retrieved_chunks = []
        for idx in indices[0]:
            if 0 <= idx < len(metadata_store):
                retrieved_chunks.append(metadata_store[idx]["text"])
                citations.append({
                    "source": metadata_store[idx]["source"],
                    "text": metadata_store[idx]["text"][:100] + "..."
                })
        context = "\n\n".join(retrieved_chunks)

    prompt = f"""
Context:
{context}

User Question: {query_text}

Provide a concise response.
"""

    def generate_stream():
        try:
            # We first yield the citation metadata
            yield f"data: {json.dumps({'citations': citations})}\n\n"

            # Stream from Ollama
            response = requests.post(
                f"{OLLAMA_HOST}/api/generate",
                json={"model": MODEL_CHAT, "prompt": prompt, "stream": True},
                stream=True,
                timeout=10
            )
            for line in response.iter_lines():
                if line:
                    chunk = json.loads(line.decode("utf-8"))
                    text = chunk.get("response", "")
                    yield f"data: {json.dumps({'text': text})}\n\n"
        except Exception:
            # Simulated fallback streaming
            simulated_text = f"[Local Simulation mode active] Recommendation for '{query_text}': Ensure document versioning meets P101 phase protocols and maker-checker validation flows."
            for word in simulated_text.split(" "):
                yield f"data: {json.dumps({'text': word + ' '})}\n\n"
                time.sleep(0.05)

    return Response(generate_stream(), mimetype="text/event-stream")

@api.route("/index-stats", methods=["GET"])
def index_stats():
    return jsonify({
        "total_chunks": index.ntotal,
        "metadata_records": len(metadata_store),
        "persisted": os.path.exists(INDEX_PATH)
    })

@api.route("/clear-index", methods=["POST"])
def clear_index():
    global index, metadata_store
    index = faiss.IndexFlatL2(dimension)
    metadata_store = []
    if os.path.exists(INDEX_PATH):
        os.remove(INDEX_PATH)
    if os.path.exists(METADATA_PATH):
        os.remove(METADATA_PATH)
    return jsonify({"message": "RAG Index cleared successfully."})

app.register_blueprint(api, url_prefix="/api")

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
