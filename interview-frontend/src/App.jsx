import { useCallback, useEffect, useRef, useState } from 'react'
import { MotionConfig } from 'framer-motion'
import { generateQuestions } from './api.js'
import QuestionForm from './components/QuestionForm.jsx'
import Results from './components/Results.jsx'
import { EmptyState, ErrorState, LoadingState } from './components/Placeholders.jsx'

const DEFAULT_FORM = {
  jobRole: '',
  topic: '',
  difficulty: 'Medium',
  temperature: 0.7,
  includeSampleAnswers: true,
}

export default function App() {
  const [form, setForm] = useState(DEFAULT_FORM)
  const [state, setState] = useState({ status: 'idle' })
  const lastRequest = useRef(null)
  const abortRef = useRef(null)
  const resultsRef = useRef(null)

  const generate = useCallback(async (values) => {
    const request = { ...values, jobRole: values.jobRole.trim(), topic: values.topic.trim() }
    lastRequest.current = request

    abortRef.current?.abort()
    const controller = new AbortController()
    abortRef.current = controller

    setState({ status: 'loading' })
    // On narrow screens the results sit below the form, so bring them into view.
    if (window.matchMedia('(max-width: 1023px)').matches) {
      resultsRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' })
    }

    try {
      const data = await generateQuestions(request, controller.signal)
      setState({ status: 'success', data, showAnswers: request.includeSampleAnswers })
    } catch (err) {
      if (err.name === 'AbortError') return
      setState({ status: 'error', message: err.message, retryAfter: err.retryAfter })
    }
  }, [])

  useEffect(() => () => abortRef.current?.abort(), [])

  function pickExample(example) {
    const next = { ...form, ...example }
    setForm(next)
    generate(next)
  }

  return (
    <MotionConfig reducedMotion="user">
      <div className="mx-auto max-w-6xl px-4 pb-20 sm:px-6 lg:px-8">
        <header className="pt-10 pb-8 sm:pt-16 sm:pb-12">
          <p className="inline-flex items-center gap-2 text-sm font-medium text-muted">
            <span className="flex h-6 w-6 items-center justify-center rounded-md bg-accent font-display text-base text-accent-ink">
              Q
            </span>
            Interview Question Generator
          </p>
          <h1 className="mt-4 max-w-3xl font-display text-5xl leading-[1.05] tracking-tight text-balance sm:text-6xl">
            Interview questions, <span className="italic text-accent">tailored</span> to the role.
          </h1>
          <p className="mt-4 max-w-xl text-lg text-muted text-pretty">
            Choose a role, a topic and a difficulty to get five technical and three behavioral questions, each
            with a short sample answer.
          </p>
        </header>

        <main className="grid gap-8 lg:grid-cols-[380px_minmax(0,1fr)] lg:gap-10">
          <div className="lg:sticky lg:top-6 lg:self-start">
            <QuestionForm form={form} onChange={setForm} onSubmit={generate} loading={state.status === 'loading'} />
          </div>

          <div ref={resultsRef} className="min-w-0 scroll-mt-6">
            {state.status === 'idle' && <EmptyState onPick={pickExample} />}
            {state.status === 'loading' && <LoadingState />}
            {state.status === 'error' && (
              <ErrorState
                message={state.message}
                retryAfter={state.retryAfter}
                onRetry={() => generate(lastRequest.current)}
              />
            )}
            {state.status === 'success' && (
              <Results key={state.data.generatedAt} data={state.data} showAnswers={state.showAnswers} />
            )}
          </div>
        </main>
      </div>
    </MotionConfig>
  )
}
