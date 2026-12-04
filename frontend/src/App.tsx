
import { useState } from 'react'
import './App.css'

interface CvUploadResponse {
  fileName: string
  contentType: string
  extractedText: string
  characterCount: number
}

function App() {
  const [file, setFile] = useState<File | null>(null)
  const [result, setResult] = useState<CvUploadResponse | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const uploadCv = async () => {
    if (!file) {
      setError('Please select a PDF or DOCX file.')
      return
    }

    setLoading(true)
    setError('')
    setResult(null)

    try {
      const formData = new FormData()
      formData.append('file', file)

      const response = await fetch('/api/cv/upload', {
        method: 'POST',
        body: formData,
      })

      if (!response.ok) {
        const message = await response.text()
        throw new Error(message || `Upload failed: ${response.status}`)
      }

      const data: CvUploadResponse = await response.json()
      setResult(data)

    } catch (err) {
      setError(
          err instanceof Error ? err.message : 'Unable to upload CV.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
      <main className="app">
        <header>
          <h1>Local CV Intelligence Agent</h1>
          <p>Upload and extract your master CV locally.</p>
        </header>

        <section className="panel">
          <h2>Master CV Upload</h2>

          <p>Select your master CV in PDF or DOCX format.</p>

          <input
              type="file"
              accept=".pdf,.docx"
              onChange={(event) => {
                setFile(event.target.files?.[0] ?? null)
                setResult(null)
                setError('')
              }}
          />

          <p className="hint">Maximum file size: 5 MB</p>

          <button
              onClick={uploadCv}
              disabled={!file || loading}
          >
            {loading ? 'Extracting CV...' : 'Upload and Extract'}
          </button>

          {error && <div className="error">{error}</div>}

          {result && (
              <div className="response">
                <h3>CV Extraction Successful</h3>

                <p><strong>File:</strong> {result.fileName}</p>
                <p><strong>Format:</strong> {result.contentType}</p>
                <p><strong>Characters:</strong> {result.characterCount}</p>

                <h3>Extracted CV Content</h3>

                <textarea
                    className="extracted-text"
                    value={result.extractedText}
                    readOnly
                />

                <p className="hint">
                  Review this extracted text before proceeding to AI analysis.
                </p>
              </div>
          )}
        </section>

        <footer>
          Local processing · Apache Tika · Spring Boot · React
        </footer>
      </main>
  )
}

export default App
