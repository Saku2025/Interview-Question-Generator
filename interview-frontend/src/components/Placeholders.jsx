import { useEffect, useState } from 'react'
import { motion } from 'framer-motion'
import { CircleAlert, RotateCcw } from 'lucide-react'

const EXAMPLES = [
  { jobRole: 'Frontend Developer', topic: 'React', difficulty: 'Medium' },
  { jobRole: 'Backend Engineer', topic: 'System Design', difficulty: 'Hard' },
  { jobRole: 'Data Scientist', topic: 'SQL', difficulty: 'Easy' },
]

export function EmptyState({ onPick }) {
  return (
    <div className="rounded-3xl border border-dashed border-line px-6 py-12 text-center sm:py-16">
      {/* A small stack of blank cards hinting at what will appear here. */}
      <div className="relative mx-auto h-24 w-56" aria-hidden="true">
        <div className="absolute inset-x-6 top-0 h-16 rotate-[-5deg] rounded-xl border border-line bg-surface" />
        <div className="absolute inset-x-3 top-3 h-16 rotate-[3deg] rounded-xl border border-line bg-surface" />
        <div className="absolute inset-x-0 top-6 flex h-16 items-center gap-3 rounded-xl border border-line bg-surface px-4 shadow-sm">
          <span className="flex h-8 w-8 items-center justify-center rounded-full bg-accent-soft font-display text-accent">
            1
          </span>
          <span className="flex-1 space-y-2">
            <span className="block h-2 rounded bg-surface-2" />
            <span className="block h-2 w-2/3 rounded bg-surface-2" />
          </span>
        </div>
      </div>

      <h2 className="mt-8 font-display text-3xl">Your questions will appear here</h2>
      <p className="mx-auto mt-2 max-w-sm text-[15px] text-muted">
        Fill in the form, or start with one of these.
      </p>

      <div className="mt-6 flex flex-wrap justify-center gap-2">
        {EXAMPLES.map((example) => (
          <button
            key={example.jobRole}
            type="button"
            onClick={() => onPick(example)}
            className="rounded-full border border-line bg-surface px-4 py-2 text-sm transition-colors hover:border-accent hover:text-accent"
          >
            {example.jobRole} · {example.topic} · {example.difficulty}
          </button>
        ))}
      </div>
    </div>
  )
}

export function LoadingState() {
  return (
    <div role="status" aria-live="polite">
      <p className="font-display text-3xl sm:text-4xl">Writing your questions…</p>
      <p className="mt-1 text-sm text-muted">This usually takes a few seconds.</p>
      <ul className="mt-6 space-y-3" aria-hidden="true">
        {[0, 1, 2, 3, 4].map((i) => (
          <motion.li
            key={i}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: i * 0.07 }}
            className="flex gap-4 rounded-2xl border border-line bg-surface p-5"
          >
            <span className="h-9 w-9 shrink-0 animate-pulse rounded-full bg-surface-2" />
            <span className="flex-1 space-y-2.5 py-1">
              <span className="block h-2.5 w-20 animate-pulse rounded bg-surface-2" />
              <span className="block h-3 animate-pulse rounded bg-surface-2" />
              <span className="block h-3 w-3/5 animate-pulse rounded bg-surface-2" />
            </span>
          </motion.li>
        ))}
      </ul>
    </div>
  )
}

export function ErrorState({ message, retryAfter, onRetry }) {
  const [seconds, setSeconds] = useState(retryAfter ?? 0)

  useEffect(() => {
    if (seconds <= 0) return
    const timer = setTimeout(() => setSeconds((s) => s - 1), 1000)
    return () => clearTimeout(timer)
  }, [seconds])

  const waiting = seconds > 0

  return (
    <motion.div
      role="alert"
      initial={{ opacity: 0, y: 8 }}
      animate={{ opacity: 1, y: 0 }}
      className="rounded-3xl border border-danger/30 bg-danger-soft p-6 sm:p-8"
    >
      <div className="flex gap-3">
        <CircleAlert className="mt-0.5 shrink-0 text-danger" size={20} aria-hidden="true" />
        <div>
          <h2 className="font-semibold">{retryAfter ? 'Too many requests' : "Couldn't generate questions"}</h2>
          <p className="mt-1 text-[15px] text-ink/80">{message}</p>
          <button
            type="button"
            onClick={onRetry}
            disabled={waiting}
            className="mt-4 inline-flex items-center gap-2 rounded-lg bg-ink px-4 py-2 text-sm font-medium text-bg transition hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-50"
          >
            <RotateCcw size={15} aria-hidden="true" />
            {waiting ? `Try again in ${seconds}s` : 'Try again'}
          </button>
        </div>
      </div>
    </motion.div>
  )
}
