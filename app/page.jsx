"use client";
import { useState } from "react";
import "./page.css";

export default function Home() {
  const [file, setFile] = useState(null);
  const [msg, setMsg] = useState("");
  const [isUploading, setIsUploading] = useState(false);

  const uploadCSV = async () => {
    if (!file) {
      setMsg("⚠️ Please select a file first");
      return;
    }

    setIsUploading(true);
    setMsg("");

    try {
      const formData = new FormData();
      formData.append("file", file);

      const res = await fetch("http://localhost:8080/DataCleaner/upload-csv", {
        method: "POST",
        body: formData,
      });

      const data = await res.json();
      setMsg(`✅ Successfully inserted ${data.inserted} rows`);
      setFile(null);
    } catch (error) {
      setMsg("❌ Upload failed. Please try again.");
    } finally {
      setIsUploading(false);
    }
  };

  const handleFileChange = (e) => {
    const selectedFile = e.target.files[0];
    if (selectedFile) {
      setFile(selectedFile);
      setMsg("");
    }
  };

  return (
    <div className="container">
      <header className="header">
        <h1 className="title">CSV Data Manager</h1>
        <p className="subtitle">Upload and Process Order Items</p>
      </header>

      <div className="content">
        <section className="section upload-section">
          <div className="section-header">
            <h2 className="section-title">Upload CSV file</h2>
            {file && <span className="badge-success">File Ready</span>}
          </div>

          <div className="upload-area">
            <div className="file-input-wrapper">
              <label htmlFor="file-upload" className="file-label">
                <span className="file-icon">📁</span>
                <span className="file-text">
                  {file ? file.name : "Choose CSV File"}
                </span>
              </label>
              <input
                id="file-upload"
                type="file"
                accept=".csv"
                onChange={handleFileChange}
                className="file-input"
              />
            </div>

            {file && (
              <div className="file-info">
                <p className="file-details">
                  <strong>Selected:</strong> {file.name}
                  <br />
                  <strong>Size:</strong> {(file.size / 1024).toFixed(2)} KB
                </p>
              </div>
            )}

            <button
              onClick={uploadCSV}
              disabled={!file || isUploading}
              className={`btn btn-upload ${!file || isUploading ? "btn-disabled" : ""}`}
            >
              {isUploading ? (
                <>
                  <span className="spinner"></span>
                  Uploading...
                </>
              ) : (
                <>
                  ⬆️ Upload CSV
                </>
              )}
            </button>

            {msg && (
              <div className={`message ${msg.includes("✅") ? "success" : msg.includes("❌") ? "error" : "warning"}`}>
                {msg}
              </div>
            )}
          </div>

          <div className="upload-info">
            <h3 className="info-title">💡 Upload Instructions</h3>
            <ul className="info-list">
              <li>Select a CSV file containing order items</li>
              <li>Ensure the file has proper formatting</li>
              <li>Click `Upload CSV` to process the data</li>
              <li>Check the confirmation message after upload</li>
            </ul>
          </div>
        </section>
      </div>
    </div>
  );
}
