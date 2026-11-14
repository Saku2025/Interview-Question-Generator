import { useState } from 'react'
import { AnimatePresence, motion } from 'framer-motion'
import { Check, ChevronDown, Copy } from 'lucide-react'

export async function copyText(text) {
  try {
    await navigator.clipboard.writeText(text)
    return true
  } catch {
    return false
  }
}

export default function QuestionCard({ item, number, index, showAnswer, open, onToggle }) {
  const [copied, setCopied] = useState(false)
  const technical = item.type === 'TECHNICAL'
  const hasAnswer = showAnswer && Boolean(item.sampleAnswer)
  const answerId = `answer-${item.id}`

  async function handleCopy() {
    const text = hasAnswer ? `${item.question}\n\n${item.sampleAnswer}` : item.question
    if (await copyText(text)) {
      setCopied(true)
      setTimeout(() => setCopied(false), 1600)
    }
  }

  return (
    <motion.li
      layout="position"
      initial={{ opacity: 0, y: 14 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, scale: 0.98 }}
      transition={{ duration: 0.35, delay: Math.min(index * 0.05, 0.4), ease: [0.2, 0.7, 0.2, 1] }}
      className="group rounded-2xl border border-line bg-surface transition-shadow hover:shadow-[0_10px_30px_-18px_rgb(0_0_0/0.3)]"
    >
      <div className="flex gap-4 p-4 sm:p-5">
        <span
          className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-full font-display text-lg ${
            technical ? 'bg-accent-soft text-accent' : 'bg-warm-soft text-warm'
          }`}
          aria-hidden="true"
        >
          {number}
        </span>

        <div className="min-w-0 flex-1">
          <p className={`text-xs font-semibold uppercase tracking-wider ${technical ? 'text-accent' : 'text-warm'}`}>
            {technical ? 'Technical' : 'Behavioral'}
          </p>
          <p className="mt-1 text-[16px] leading-relaxed text-pretty">{item.question}</p>

          {hasAnswer && (
            <>
              <button
                type="button"
                onClick={onToggle}
                aria-expanded={open}
                aria-controls={answerId}
                className="mt-3 inline-flex items-center gap-1 rounded-md text-sm font-medium text-muted transition-colors hover:text-ink"
              >
                {open ? 'Hide sample answer' : 'Show sample answer'}
                <ChevronDown
                  size={16}
                  aria-hidden="true"
                  className={`transition-transform duration-200 ${open ? 'rotate-180' : ''}`}
                />
              </button>

              <AnimatePresence initial={false}>
                {open && (
                  <motion.div
                    id={answerId}
                    initial={{ height: 0, opacity: 0 }}
                    animate={{ height: 'auto', opacity: 1 }}
                    exit={{ height: 0, opacity: 0 }}
                    transition={{ duration: 0.25, ease: 'easeOut' }}
                    className="overflow-hidden"
                  >
                    <p className="mt-3 rounded-xl bg-surface-2 px-4 py-3 text-[15px] leading-relaxed text-pretty">
                      {item.sampleAnswer}
                    </p>
                  </motion.div>
                )}
              </AnimatePresence>
            </>
          )}
        </div>

        <button
          type="button"
          onClick={handleCopy}
          aria-label={copied ? 'Copied' : `Copy question ${number}`}
          title={copied ? 'Copied' : 'Copy'}
          className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-muted transition hover:bg-surface-2 hover:text-ink sm:opacity-0 sm:group-hover:opacity-100 sm:focus-visible:opacity-100"
        >
          {copied ? <Check size={16} aria-hidden="true" /> : <Copy size={16} aria-hidden="true" />}
        </button>
      </div>
    </motion.li>
  )
}
