import { useMemo, useState } from 'react'
import { AnimatePresence, motion } from 'framer-motion'
import { Check, Copy, Download } from 'lucide-react'
import QuestionCard, { copyText } from './QuestionCard.jsx'

function toMarkdown(data, items, showAnswers) {
  const lines = [`# ${data.jobRole}: ${data.topic} (${data.difficulty})`, '']
  for (const [title, type] of [
    ['Technical questions', 'TECHNICAL'],
    ['Behavioral questions', 'BEHAVIORAL'],
  ]) {
    const group = items.filter((q) => q.type === type)
    if (!group.length) continue
    lines.push(`## ${title}`, '')
    group.forEach((q, i) => {
      lines.push(`${i + 1}. ${q.question}`)
      if (showAnswers && q.sampleAnswer) lines.push('', `   *Sample answer:* ${q.sampleAnswer}`)
      lines.push('')
    })
  }
  return lines.join('\n')
}

function download(filename, text) {
  const url = URL.createObjectURL(new Blob([text], { type: 'text/markdown' }))
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  URL.revokeObjectURL(url)
}

export default function Results({ data, showAnswers }) {
  const items = useMemo(
    () => [
      ...(data.technicalQuestions ?? []).map((q, i) => ({ ...q, type: 'TECHNICAL', id: `t${i}`, number: i + 1 })),
      ...(data.behavioralQuestions ?? []).map((q, i) => ({ ...q, type: 'BEHAVIORAL', id: `b${i}`, number: i + 1 })),
    ],
    [data],
  )

  const [filter, setFilter] = useState('ALL')
  const [open, setOpen] = useState(() => new Set())
  const [copied, setCopied] = useState(false)

  const counts = {
    ALL: items.length,
    TECHNICAL: items.filter((q) => q.type === 'TECHNICAL').length,
    BEHAVIORAL: items.filter((q) => q.type === 'BEHAVIORAL').length,
  }
  const visible = filter === 'ALL' ? items : items.filter((q) => q.type === filter)
  const allOpen = open.size === items.length

  function toggle(id) {
    setOpen((prev) => {
      const next = new Set(prev)
      next.has(id) ? next.delete(id) : next.add(id)
      return next
    })
  }

  async function handleCopyAll() {
    if (await copyText(toMarkdown(data, visible, showAnswers))) {
      setCopied(true)
      setTimeout(() => setCopied(false), 1600)
    }
  }

  function handleDownload() {
    const slug = `${data.jobRole}-${data.topic}`.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '')
    download(`${slug || 'interview'}-questions.md`, toMarkdown(data, visible, showAnswers))
  }

  if (!items.length) {
    return (
      <div className="rounded-3xl border border-dashed border-line p-10 text-center text-muted">
        The AI returned no questions this time. Try generating again.
      </div>
    )
  }

  const actionClass =
    'inline-flex items-center gap-1.5 rounded-lg border border-line bg-surface px-3 py-1.5 text-sm font-medium transition-colors hover:border-ink/40'

  return (
    <section aria-label="Generated questions">
      <motion.header initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.3 }}>
        <h2 className="font-display text-3xl leading-tight sm:text-4xl">
          {data.jobRole} <span className="italic text-muted">on</span> {data.topic}
        </h2>
        <p className="mt-1 text-sm text-muted">
          {data.difficulty} difficulty · {counts.TECHNICAL} technical, {counts.BEHAVIORAL} behavioral
        </p>

        <div className="mt-5 flex flex-wrap items-center justify-between gap-3">
          <div role="tablist" aria-label="Filter questions" className="inline-flex rounded-xl bg-surface-2 p-1">
            {[
              ['ALL', 'All'],
              ['TECHNICAL', 'Technical'],
              ['BEHAVIORAL', 'Behavioral'],
            ].map(([key, label]) => (
              <button
                key={key}
                type="button"
                role="tab"
                aria-selected={filter === key}
                onClick={() => setFilter(key)}
                className={`relative rounded-lg px-3 py-1.5 text-sm ${
                  filter === key ? 'font-medium text-ink' : 'text-muted hover:text-ink'
                }`}
              >
                {filter === key && (
                  <motion.span
                    layoutId="filter-pill"
                    className="absolute inset-0 rounded-lg bg-surface shadow-sm"
                    transition={{ type: 'spring', stiffness: 500, damping: 38 }}
                  />
                )}
                <span className="relative">
                  {label} <span className="text-muted tabular-nums">{counts[key]}</span>
                </span>
              </button>
            ))}
          </div>

          <div className="flex flex-wrap gap-2">
            {showAnswers && (
              <button
                type="button"
                className={actionClass}
                onClick={() => setOpen(allOpen ? new Set() : new Set(items.map((q) => q.id)))}
              >
                {allOpen ? 'Hide all answers' : 'Show all answers'}
              </button>
            )}
            <button type="button" className={actionClass} onClick={handleCopyAll}>
              {copied ? <Check size={15} aria-hidden="true" /> : <Copy size={15} aria-hidden="true" />}
              {copied ? 'Copied' : 'Copy all'}
            </button>
            <button type="button" className={actionClass} onClick={handleDownload}>
              <Download size={15} aria-hidden="true" />
              Download
            </button>
          </div>
        </div>
      </motion.header>

      <ul className="mt-5 space-y-3">
        <AnimatePresence mode="popLayout" initial>
          {visible.map((item, index) => (
            <QuestionCard
              key={item.id}
              item={item}
              number={item.number}
              index={index}
              showAnswer={showAnswers}
              open={open.has(item.id)}
              onToggle={() => toggle(item.id)}
            />
          ))}
        </AnimatePresence>
      </ul>
    </section>
  )
}
