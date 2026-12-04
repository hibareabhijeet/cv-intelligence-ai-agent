import { useState } from 'react'

interface Question {
    requirement: string
    category: string
    cvStatus: 'PARTIAL' | 'MISSING'
    cvEvidence: string
    question: string
}

interface Answer {
    requirement: string
    experienceStatus: string
    experienceDetails: string
}

interface Session {
    jdId: string
    questions: Question[]
    answers: Answer[]
    updatedAt: string
}

export default function SkillGapValidator({ jdId }: { jdId: string }) {
    const [session, setSession] = useState<Session | null>(null)
    const [answers, setAnswers] = useState<Record<string, Answer>>({})
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    const base = `/api/job-descriptions/${jdId}/skill-validation`

    async function generateQuestions() {
        setLoading(true)
        setError('')
        setSuccess('')

        try {
            const response = await fetch(`${base}/generate`, { method: 'POST' })
            if (!response.ok) throw new Error(await response.text())

            const data: Session = await response.json()
            setSession(data)

            const initial: Record<string, Answer> = {}
            data.questions.forEach(q => {
                initial[q.requirement] = {
                    requirement: q.requirement,
                    experienceStatus: '',
                    experienceDetails: ''
                }
            })

            setAnswers(initial)
        } catch (e) {
            setError(e instanceof Error ? e.message : 'Unable to generate questions')
        } finally {
            setLoading(false)
        }
    }

    function updateAnswer(
        requirement: string,
        field: keyof Answer,
        value: string
    ) {
        setAnswers(previous => ({
            ...previous,
            [requirement]: {
                ...previous[requirement],
                [field]: value
            }
        }))
    }

    async function saveAnswers() {
        if (!session) return

        const values = Object.values(answers)

        if (values.some(a => !a.experienceStatus)) {
            setError('Please answer every question.')
            return
        }

        if (values.some(
            a => a.experienceStatus !== 'NO_EXPERIENCE' &&
                !a.experienceDetails.trim()
        )) {
            setError('Please provide details for experience you confirm.')
            return
        }

        setLoading(true)
        setError('')
        setSuccess('')

        try {
            const response = await fetch(`${base}/answers`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(values)
            })

            if (!response.ok) throw new Error(await response.text())

            const updated: Session = await response.json()
            setSession(updated)
            setSuccess('Your answers have been saved successfully.')
        } catch (e) {
            setError(e instanceof Error ? e.message : 'Unable to save answers')
        } finally {
            setLoading(false)
        }
    }

    return (
        <section className="skill-validator">
            <h3>Interactive Skill Gap Validation</h3>

            <p>
                Review requirements not clearly supported by your Master CV.
                Confirm your actual experience before it can be considered for tailoring.
            </p>

            <button onClick={generateQuestions} disabled={loading}>
                {loading ? 'Analyzing...' : 'Identify Skill Gaps'}
            </button>

            {error && <p className="error">{error}</p>}
            {success && <p>{success}</p>}

            {session && (
                <div>
                    {session.questions.length === 0 ? (
                        <p>No missing or unclear requirements were identified.</p>
                    ) : (
                        <>
                            <h4>Questions ({session.questions.length})</h4>

                            {session.questions.map(q => {
                                const answer = answers[q.requirement]

                                return (
                                    <article className="validation-card" key={q.requirement}>
                                        <h4>{q.requirement}</h4>
                                        <small>
                                            {q.category.replaceAll('_', ' ')} · CV status: {q.cvStatus}
                                        </small>

                                        {q.cvEvidence && (
                                            <blockquote>CV evidence: "{q.cvEvidence}"</blockquote>
                                        )}

                                        <p>{q.question}</p>

                                        <label>Do you have this experience?</label>
                                        <select
                                            value={answer?.experienceStatus ?? ''}
                                            onChange={e => updateAnswer(
                                                q.requirement, 'experienceStatus', e.target.value
                                            )}
                                        >
                                            <option value="">Select an answer</option>
                                            <option value="HAVE_EXPERIENCE">Yes, I have experience</option>
                                            <option value="LIMITED_EXPERIENCE">I have limited or related experience</option>
                                            <option value="NO_EXPERIENCE">No, I don't have this experience</option>
                                        </select>

                                        {answer?.experienceStatus &&
                                            answer.experienceStatus !== 'NO_EXPERIENCE' && (
                                                <>
                                                    <label>Describe your actual experience</label>
                                                    <textarea
                                                        rows={3}
                                                        maxLength={3000}
                                                        value={answer.experienceDetails}
                                                        onChange={e => updateAnswer(
                                                            q.requirement, 'experienceDetails', e.target.value
                                                        )}
                                                        placeholder="Mention the project, technology and what you actually did."
                                                    />
                                                </>
                                            )}
                                    </article>
                                )
                            })}

                            <button onClick={saveAnswers} disabled={loading}>
                                {loading ? 'Saving...' : 'Save My Answers'}
                            </button>
                        </>
                    )}
                </div>
            )}
        </section>
    )
}