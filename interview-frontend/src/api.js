// In production set VITE_API_URL to the backend's address (e.g. https://my-api.onrender.com).
// Locally it is empty and the Vite dev server proxies /api to port 8080.
const API_URL = (import.meta.env.VITE_API_URL ?? '').replace(/\/$/, '')

export class ApiError extends Error {
  constructor(message, { status, retryAfter } = {}) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.retryAfter = retryAfter
  }
}

/**
 * POST /api/questions/generate
 * Resolves with { technicalQuestions, behavioralQuestions, jobRole, topic, difficulty, generatedAt }.
 */
export async function generateQuestions(payload, signal) {
  let res
  try {
    res = await fetch(`${API_URL}/api/questions/generate`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
      signal,
    })
  } catch (err) {
    if (err.name === 'AbortError') throw err
    throw new ApiError("Can't reach the server. Check that the backend is running on port 8080.")
  }

  const body = await res.json().catch(() => null)

  if (res.status === 429) {
    throw new ApiError(body?.message ?? 'The AI quota is used up for now.', {
      status: 429,
      retryAfter: Number(body?.retryAfter) || 60,
    })
  }

  if (res.status === 503 && body?.message) {
    throw new ApiError(body.message, { status: 503 })
  }

  if (!res.ok || !body) {
    throw new ApiError(
      "The questions couldn't be generated. Check that the backend is running, then try again.",
      { status: res.status },
    )
  }

  return body
}
