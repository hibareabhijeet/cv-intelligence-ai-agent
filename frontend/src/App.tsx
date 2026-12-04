
import { useEffect, useState } from 'react'
import './App.css'
import JobDescriptionManager from './components/JobDescriptionManager'

interface CvUploadResponse {
  fileName: string
  contentType: string
  extractedText: string
  characterCount: number
}

interface MasterCv extends CvUploadResponse {
  id: string
  version: number
  approvedAt: string
  updatedAt: string
}

function App() {
  const [file, setFile] = useState<File | null>(null)
  const [cv, setCv] = useState<CvUploadResponse | null>(null)
  const [savedCv, setSavedCv] = useState<MasterCv | null>(null)
  const [loading, setLoading] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const loadMasterCv = async () => {
    try {
      const response = await fetch('/api/cv/master')

      if (response.status === 404) {
        setSavedCv(null)
        return
      }

      if (!response.ok) throw new Error('Unable to load master CV')

      setSavedCv(await response.json())
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Load failed')
    }
  }

  useEffect(() => {
    loadMasterCv()
  }, [])

  const uploadCv = async () => {
    if (!file) return

    setLoading(true)
    setError('')
    setMessage('')

    try {
      const formData = new FormData()
      formData.append('file', file)

      const response = await fetch('/api/cv/upload', {
        method: 'POST',
        body: formData,
      })

      if (!response.ok) throw new Error(await response.text())

      setCv(await response.json())
      setMessage('CV extracted successfully. Review before approval.')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Upload failed')
    } finally {
      setLoading(false)
    }
  }

  const approveCv = async () => {
    if (!cv) return

    setLoading(true)
    setError('')

    try {
      const response = await fetch('/api/cv/master/approve', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(cv),
      })

      if (!response.ok) throw new Error(await response.text())

      const saved: MasterCv = await response.json()
      setSavedCv(saved)
      setCv(null)
      setMessage(`Master CV approved. Version ${saved.version}`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Approval failed')
    } finally {
      setLoading(false)
    }
  }

  const updateCv = async () => {
    if (!cv) return

    setLoading(true)
    setError('')

    try {
      const response = await fetch('/api/cv/master', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(cv),
      })

      if (!response.ok) throw new Error(await response.text())

      const saved: MasterCv = await response.json()
      setSavedCv(saved)
      setCv(null)
      setMessage(`Master CV updated. Version ${saved.version}`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Update failed')
    } finally {
      setLoading(false)
    }
  }

  const deleteCv = async () => {
    if (!window.confirm('Delete your saved Master CV?')) return

    try {
      const response = await fetch('/api/cv/master', {
        method: 'DELETE',
      })

      if (!response.ok) throw new Error('Delete failed')

      setSavedCv(null)
      setCv(null)
      setMessage('Master CV deleted.')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Delete failed')
    }
  }

  return (
      <main className="app">
        <h1>Local CV Intelligence Agent</h1>
        <p>Master CV management</p>

        <section className="panel">
          <h2>Upload Master CV</h2>

          <input
              type="file"
              accept=".pdf,.docx"
              onChange={e => setFile(e.target.files?.[0] ?? null)}
          />

          <button disabled={!file || loading} onClick={uploadCv}>
            {loading ? 'Processing...' : 'Upload and Extract'}
          </button>
        </section>

        {cv && (
            <section className="panel">
              <h2>Review Extracted CV</h2>

              <textarea
                  className="extracted-text"
                  value={cv.extractedText}
                  onChange={e => setCv({
                    ...cv,
                    extractedText: e.target.value,
                    characterCount: e.target.value.length,
                  })}
              />

              <p>Characters: {cv.characterCount}</p>

              <button disabled={loading} onClick={approveCv}>
                Approve as New Master CV
              </button>

              {savedCv && (
                  <button disabled={loading} onClick={updateCv}>
                    Update Existing Master CV
                  </button>
              )}
            </section>
        )}

        {savedCv && (
            <section className="panel">
              <h2>Approved Master CV</h2>
              <p>File: {savedCv.fileName}</p>
              <p>Version: {savedCv.version}</p>
              <p>Approved: {new Date(savedCv.approvedAt).toLocaleString()}</p>

              <button onClick={() => setCv({
                fileName: savedCv.fileName,
                contentType: savedCv.contentType,
                extractedText: savedCv.extractedText,
                characterCount: savedCv.characterCount,
              })}>
                Edit Saved CV
              </button>

              <button onClick={deleteCv}>Delete Master CV</button>
            </section>
        )}

        {/* Job Description Management */}
        <section className="panel">
          <h2>Job Description Management</h2>
          <JobDescriptionManager />
        </section>

        {message && <p>{message}</p>}
        {error && <p className="error">{error}</p>}
      </main>
  )
}

export default App
