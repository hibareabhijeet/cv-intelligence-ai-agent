import { useEffect, useState } from 'react'
import './JobDescriptionManager.css'
import SkillGapValidator from './SkillGapValidator'

interface JobDescription {
    id: string
    roleTitle: string
    companyName: string
    description: string
    createdAt: string
    updatedAt: string
}

interface JdAnalysis {
    roleSummary: string
    requiredTechnicalSkills: string[]
    preferredTechnicalSkills: string[]
    responsibilities: string[]
    experienceRequirements: string[]
    cloudAndArchitectureExpectations: string[]
    qualifications: string[]
    keywords: string[]
}

const API = '/api/job-descriptions'

export default function JobDescriptionManager() {
    const [items, setItems] = useState<JobDescription[]>([])
    const [roleTitle, setRoleTitle] = useState('')
    const [companyName, setCompanyName] = useState('')
    const [description, setDescription] = useState('')
    const [editingId, setEditingId] = useState<string | null>(null)
    const [analysis, setAnalysis] = useState<JdAnalysis | null>(null)
    const [analysisId, setAnalysisId] = useState<string | null>(null)
    const [analyzingId, setAnalyzingId] = useState<string | null>(null)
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
                    body: JSON.stringify({ roleTitle, companyName, description })
                }
            )

            if (!response.ok) throw new Error('Unable to save job description')

            resetForm()
            setAnalysis(null)
            setAnalysisId(null)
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
            if (analysisId === id) {
                setAnalysis(null)
                setAnalysisId(null)
            }

            await loadItems()
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Something went wrong')
        }
    }

    async function analyzeItem(id: string) {
        setError('')
        setAnalyzingId(id)
        setAnalysis(null)
        setAnalysisId(null)

        try {
            const response = await fetch(`${API}/${id}/analyze`, {
                method: 'POST'
            })

            if (!response.ok) {
                throw new Error('AI analysis failed. Please try again.')
            }

            const result: JdAnalysis = await response.json()
            setAnalysis(result)
            setAnalysisId(id)
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Analysis failed')
        } finally {
            setAnalyzingId(null)
        }
    }

    function renderList(title: string, values: string[]) {
        return (
            <div>
                <h4>{title}</h4>
                {values?.length ? (
                    <ul>
                        {values.map((value, index) => (
                            <li key={`${title}-${index}`}>{value}</li>
                        ))}
                    </ul>
                ) : (
                    <p>Not specified in the job description.</p>
                )}
            </div>
        )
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
                    placeholder="Company name"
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

                    <p>
                        {item.description.slice(0, 250)}
                        {item.description.length > 250 ? '...' : ''}
                    </p>

                    <div className="jd-actions">
                        <button
                            onClick={() => analyzeItem(item.id)}
                            disabled={analyzingId !== null}
                        >
                            {analyzingId === item.id ? 'Analyzing...' : 'Analyze with AI'}
                        </button>

                        <button onClick={() => editItem(item)}>Edit</button>
                        <button onClick={() => deleteItem(item.id)}>Delete</button>
                    </div>

                    {/* NEW: Skill Gap Validation */}
                    <SkillGapValidator jdId={item.id} />

                    {analysisId === item.id && analysis && (
                        <div className="jd-analysis">
                            <h3>AI Analysis</h3>

                            <h4>Role Summary</h4>
                            <p>{analysis.roleSummary}</p>

                            {renderList('Required Technical Skills', analysis.requiredTechnicalSkills)}
                            {renderList('Preferred Technical Skills', analysis.preferredTechnicalSkills)}
                            {renderList('Responsibilities', analysis.responsibilities)}
                            {renderList('Experience Requirements', analysis.experienceRequirements)}
                            {renderList('Cloud & Architecture Expectations', analysis.cloudAndArchitectureExpectations)}
                            {renderList('Qualifications', analysis.qualifications)}
                            {renderList('ATS Keywords', analysis.keywords)}
                        </div>
                    )}
                </article>
            ))}
        </section>
    )
}