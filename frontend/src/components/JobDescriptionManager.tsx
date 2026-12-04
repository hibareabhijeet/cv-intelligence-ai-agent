import { useEffect, useState } from 'react'
import './JobDescriptionManager.css'

interface JobDescription {
    id: string
    roleTitle: string
    companyName: string
    description: string
    createdAt: string
    updatedAt: string
}

const API = '/api/job-descriptions'

export default function JobDescriptionManager() {
    const [items, setItems] = useState<JobDescription[]>([])
    const [roleTitle, setRoleTitle] = useState('')
    const [companyName, setCompanyName] = useState('')
    const [description, setDescription] = useState('')
    const [editingId, setEditingId] = useState<string | null>(null)
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')

    async function loadItems() {
        try {
            const response = await fetch(API)
            if (!response.ok) throw new Error('Unable to load job descriptions')
            setItems(await response.json())
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Something went wrong')
        }
    }

    useEffect(() => {
        void loadItems()
    }, [])

    function resetForm() {
        setRoleTitle('')
        setCompanyName('')
        setDescription('')
        setEditingId(null)
    }

    async function handleSubmit(e: React.FormEvent) {
        e.preventDefault()
        setError('')

        if (!roleTitle.trim() || !companyName.trim() || !description.trim()) {
            setError('Please complete all fields.')
            return
        }

        setLoading(true)

        try {
            const response = await fetch(
                editingId ? `${API}/${editingId}` : API,
                {
                    method: editingId ? 'PUT' : 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        roleTitle,
                        companyName,
                        description
                    })
                }
            )

            if (!response.ok) {
                throw new Error('Unable to save job description')
            }

            resetForm()
            await loadItems()
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Something went wrong')
        } finally {
            setLoading(false)
        }
    }

    function editItem(item: JobDescription) {
        setEditingId(item.id)
        setRoleTitle(item.roleTitle)
        setCompanyName(item.companyName)
        setDescription(item.description)
        window.scrollTo({ top: 0, behavior: 'smooth' })
    }

    async function deleteItem(id: string) {
        if (!window.confirm('Delete this job description?')) return

        try {
            const response = await fetch(`${API}/${id}`, { method: 'DELETE' })
            if (!response.ok) throw new Error('Unable to delete job description')

            if (editingId === id) resetForm()
            await loadItems()
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Something went wrong')
        }
    }

    return (
        <section className="jd-manager">
            <h2>Job Description Management</h2>

            <form onSubmit={handleSubmit} className="jd-form">
                <h3>{editingId ? 'Update Job Description' : 'Add Job Description'}</h3>

                <label>Role Title</label>
                <input
                    value={roleTitle}
                    onChange={e => setRoleTitle(e.target.value)}
                    maxLength={255}
                    placeholder="e.g. Senior Backend Engineer"
                    required
                />

                <label>Company Name</label>
                <input
                    value={companyName}
                    onChange={e => setCompanyName(e.target.value)}
                    maxLength={255}
                    placeholder="e.g. Spotify"
                    required
                />

                <label>Job Description</label>
                <textarea
                    value={description}
                    onChange={e => setDescription(e.target.value)}
                    maxLength={100000}
                    rows={12}
                    placeholder="Paste the complete job description here..."
                    required
                />

                <div className="jd-actions">
                    <button type="submit" disabled={loading}>
                        {loading ? 'Saving...' : editingId ? 'Update JD' : 'Save JD'}
                    </button>

                    {editingId && (
                        <button type="button" onClick={resetForm}>
                            Cancel
                        </button>
                    )}
                </div>
            </form>

            {error && <p className="error">{error}</p>}

            <h3>Saved Job Descriptions ({items.length})</h3>

            {items.length === 0 && <p>No job descriptions saved yet.</p>}

            {items.map(item => (
                <article className="jd-card" key={item.id}>
                    <h4>{item.roleTitle}</h4>
                    <p>{item.companyName}</p>
                    <small>
                        Created: {new Date(item.createdAt).toLocaleString()}
                    </small>

                    <p>{item.description.slice(0, 250)}
                        {item.description.length > 250 ? '...' : ''}
                    </p>

                    <div className="jd-actions">
                        <button onClick={() => editItem(item)}>Edit</button>
                        <button onClick={() => deleteItem(item.id)}>Delete</button>
                    </div>
                </article>
            ))}
        </section>
    )
}