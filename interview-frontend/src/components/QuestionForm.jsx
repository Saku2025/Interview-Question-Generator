import { useState } from 'react'
import { motion } from 'framer-motion'
import { Sparkles } from 'lucide-react'

const ROLES = ['Frontend Developer', 'Backend Engineer', 'Data Scientist', 'DevOps Engineer']
const TOPICS = ['React', 'Java', 'System Design', 'SQL', 'Python']
const DIFFICULTIES = ['Easy', 'Medium', 'Hard']

function creativityLabel(t) {
  if (t <= 0.3) return 'Focused'
  if (t <= 0.7) return 'Balanced'
  return 'Creative'
}

function Chips({ options, onPick, label }) {
  return (
    <div className="mt-2 flex flex-wrap gap-1.5" aria-label={label}>
      {options.map((option) => (
        <button
          key={option}
          type="button"
          onClick={() => onPick(option)}
          className="rounded-full border border-line px-2.5 py-1 text-xs text-muted transition-colors hover:border-accent hover:text-accent"
        >
          {option}
        </button>
      ))}
    </div>
  )
}

function TextField({ id, label, value, onChange, placeholder, error }) {
  return (
    <div>
      <label htmlFor={id} className="block text-sm font-medium">
        {label}
      </label>
      <input
        id={id}
        type="text"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder}
        maxLength={80}
        autoComplete="off"
        aria-invalid={error ? 'true' : undefined}
        aria-describedby={error ? `${id}-error` : undefined}
        className={`mt-1.5 w-full rounded-xl border bg-bg px-3.5 py-2.5 text-[15px] placeholder:text-muted/70 transition-colors focus:border-accent focus:outline-none focus:ring-3 focus:ring-accent-soft ${
          error ? 'border-danger' : 'border-line'
        }`}
      />
      {error && (
        <p id={`${id}-error`} className="mt-1.5 text-xs text-danger">
          {error}
        </p>
      )}
    </div>
  )
}

export default function QuestionForm({ form, onChange, onSubmit, loading }) {
  const [touched, setTouched] = useState(false)
  const set = (key) => (value) => onChange({ ...form, [key]: value })

  const errors = {
    jobRole: form.jobRole.trim() ? null : 'Enter a job role.',
    topic: form.topic.trim() ? null : 'Enter a topic.',
  }

  function handleSubmit(e) {
    e.preventDefault()
    setTouched(true)
    if (errors.jobRole || errors.topic) return
    onSubmit(form)
  }

  return (
    <form
      onSubmit={handleSubmit}
      noValidate
      className="space-y-6 rounded-3xl border border-line bg-surface p-5 shadow-[0_1px_2px_rgb(0_0_0/0.04),0_12px_32px_-16px_rgb(0_0_0/0.18)] sm:p-6"
    >
      <div>
        <TextField
          id="jobRole"
          label="Job role"
          value={form.jobRole}
          onChange={set('jobRole')}
          placeholder="e.g. Backend Engineer"
          error={touched ? errors.jobRole : null}
        />
        <Chips options={ROLES} onPick={set('jobRole')} label="Suggested roles" />
      </div>

      <div>
        <TextField
          id="topic"
          label="Topic"
          value={form.topic}
          onChange={set('topic')}
          placeholder="e.g. Java concurrency"
          error={touched ? errors.topic : null}
        />
        <Chips options={TOPICS} onPick={set('topic')} label="Suggested topics" />
      </div>

      <fieldset>
        <legend className="text-sm font-medium">Difficulty</legend>
        <div className="mt-1.5 grid grid-cols-3 rounded-xl bg-surface-2 p-1">
          {DIFFICULTIES.map((level) => {
            const active = form.difficulty === level
            return (
              <label key={level} className="relative cursor-pointer">
                <input
                  type="radio"
                  name="difficulty"
                  value={level}
                  checked={active}
                  onChange={() => set('difficulty')(level)}
                  className="peer sr-only"
                />
                {active && (
                  <motion.span
                    layoutId="difficulty-pill"
                    className="absolute inset-0 rounded-lg bg-surface shadow-sm"
                    transition={{ type: 'spring', stiffness: 500, damping: 38 }}
                  />
                )}
                <span
                  className={`relative block rounded-lg py-2 text-center text-sm peer-focus-visible:outline-2 peer-focus-visible:outline-accent ${
                    active ? 'font-medium text-ink' : 'text-muted'
                  }`}
                >
                  {level}
                </span>
              </label>
            )
          })}
        </div>
      </fieldset>

      <div>
        <div className="flex items-baseline justify-between">
          <label htmlFor="temperature" className="text-sm font-medium">
            Creativity
          </label>
          <span className="text-sm text-muted tabular-nums">
            {creativityLabel(form.temperature)} · {form.temperature.toFixed(1)}
          </span>
        </div>
        <input
          id="temperature"
          type="range"
          min="0"
          max="1"
          step="0.1"
          value={form.temperature}
          onChange={(e) => set('temperature')(Number(e.target.value))}
          className="mt-3 w-full cursor-pointer"
        />
        <div className="mt-1 flex justify-between text-xs text-muted">
          <span>Standard questions</span>
          <span>More unusual ones</span>
        </div>
      </div>

      <label className="flex cursor-pointer items-center justify-between gap-4">
        <span>
          <span className="block text-sm font-medium">Sample answers</span>
          <span className="block text-xs text-muted">A short model answer under each question</span>
        </span>
        <input
          type="checkbox"
          role="switch"
          checked={form.includeSampleAnswers}
          onChange={(e) => set('includeSampleAnswers')(e.target.checked)}
          className="peer sr-only"
        />
        <span
          aria-hidden="true"
          className="relative h-6 w-11 shrink-0 rounded-full bg-line transition-colors peer-checked:bg-accent peer-focus-visible:outline-2 peer-focus-visible:outline-offset-2 peer-focus-visible:outline-accent after:absolute after:left-0.5 after:top-0.5 after:h-5 after:w-5 after:rounded-full after:bg-white after:shadow after:transition-transform peer-checked:after:translate-x-5"
        />
      </label>

      <button
        type="submit"
        disabled={loading}
        className="flex w-full items-center justify-center gap-2 rounded-xl bg-accent px-4 py-3 text-[15px] font-semibold text-accent-ink transition hover:brightness-110 active:scale-[0.99] disabled:cursor-progress disabled:opacity-70"
      >
        {loading ? (
          <>
            <span className="spinner" aria-hidden="true" />
            Generating…
          </>
        ) : (
          <>
            <Sparkles size={17} aria-hidden="true" />
            Generate questions
          </>
        )}
      </button>
    </form>
  )
}
