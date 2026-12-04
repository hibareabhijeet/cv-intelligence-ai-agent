
import { useState } from 'react'
import './App.css'

interface AiTestResponse {
  response: string
  model: string
}

function App() {
  const [prompt, setPrompt] = useState(
      'Explain Java 21 virtual threads in 5 bullet points.'
  )
  const [response, setResponse] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const testAi = async () => {
    setLoading(true)
    setError('')
    setResponse('')

    try {
      const result = await fetch('/api/ai/test', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ prompt }),
      })

      if (!result.ok) {
        throw new Error(`Backend returned HTTP ${result.status}`)
      }

      const data: AiTestResponse = await result.json()

      setResponse(data.response)
    } catch (err) {
      setError(
          err instanceof Error ? err.message : 'Something went wrong'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
      <main className="app">
        <header>
          <h1>Local CV Intelligence Agent</h1>
          <p>AI-powered CV analysis running locally on your machine</p>
        </header>

        <section className="panel">
          <h2>Test Local AI</h2>

          <label htmlFor="prompt">Enter your prompt</label>

          <textarea
              id="prompt"
              value={prompt}
              onChange={(event) => setPrompt(event.target.value)}
              rows={5}
              placeholder="Ask your local AI model something..."
          />

          <button
              onClick={testAi}
              disabled={loading || !prompt.trim()}
          >
            {loading ? 'Thinking...' : 'Ask Local AI'}
          </button>

          {error && (
              <div className="error">
                <strong>Error:</strong> {error}
              </div>
          )}

          {response && (
              <div className="response">
                <h3>AI Response</h3>
                <p>{response}</p>
                <small>Model: Qwen 3 8B (Ollama)</small>
              </div>
          )}
        </section>

        <footer>
          Local processing · Spring Boot · Spring AI · Ollama
        </footer>
      </main>
  )
}

export default App
