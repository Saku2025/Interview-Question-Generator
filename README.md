# Interview Question Generator

A full-stack web app that generates interview questions with AI. Enter a job role, a topic and a difficulty, and get five technical and three behavioral questions, each with a short sample answer.

![Architecture diagram](PHOTO-2025-12-14-21-06-10.jpg)

## Features

- Questions tailored to a job role, topic and difficulty (Easy, Medium, Hard)
- Adjustable creativity (the model's temperature)
- Technical and behavioral questions with expandable sample answers
- Filter by question type, copy questions, or download them as Markdown
- Every generated question is saved to PostgreSQL
- Light and dark theme, responsive layout

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React 19, Vite, Tailwind CSS 4, Framer Motion, Lucide icons |
| Backend | Java 17, Spring Boot 3.2 (Web, Validation, Data JPA), Maven |
| Database | PostgreSQL (Docker locally, or a hosted database such as Neon) |
| AI | Google Gemini API |

## How it works

1. The React app sends `POST /api/questions/generate` with the role, topic, difficulty and temperature.
2. The Spring Boot backend validates the request and builds a prompt that asks Gemini for strict JSON.
3. The backend parses Gemini's answer, saves each question to the `questions` table, and returns them.
4. The frontend shows the questions as cards.

If a Gemini model is overloaded, the backend falls back to the next model in its list.

## Project structure

```
Interview-Question-Generator/
├── interview-backend/                  Spring Boot REST API
│   ├── src/main/java/com/interview/
│   │   ├── controller/                 REST endpoints
│   │   ├── service/                    Gemini call, parsing, saving
│   │   ├── entity/, repository/        Question table and database access
│   │   ├── dto/                        Request and response shapes
│   │   ├── exception/                  Error handling
│   │   └── config/                     CORS, HTTP client, DATABASE_URL support
│   ├── src/main/resources/application.properties
│   └── Dockerfile
└── interview-frontend/                 React + Vite app
    └── src/
        ├── App.jsx, api.js
        └── components/                 Form, results, question cards
```

## Run it locally

### Prerequisites

- Java 17 or newer
- Node.js 20 or newer
- A PostgreSQL database (the Docker command below, or a hosted one)
- A Gemini API key from [Google AI Studio](https://aistudio.google.com/apikey)

### 1. Database

Start PostgreSQL in Docker with the values the backend uses by default:

```bash
docker run -d --name interview-postgres \
  -e POSTGRES_PASSWORD=1234 -e POSTGRES_DB=interview_db \
  -p 5432:5432 postgres:16
```

To use a hosted database instead, create a `.env.local` file in the project root:

```
DATABASE_URL=postgresql://user:password@host/database?sslmode=require
```

### 2. Backend

Create `interview-backend/secrets.properties` with your Gemini key. This file is git-ignored.

```
gemini.api.key=YOUR_GEMINI_API_KEY
```

Then start the API:

```bash
cd interview-backend
./mvnw spring-boot:run
```

The backend runs at http://localhost:8080. Check it at http://localhost:8080/api/questions/health.

### 3. Frontend

```bash
cd interview-frontend
npm install
npm run dev
```

Open http://localhost:5173. In development, the Vite server forwards `/api` requests to the backend on port 8080.

## Configuration

The backend reads these environment variables. All have local defaults except the Gemini key.

| Variable | Purpose | Default |
|---|---|---|
| `GEMINI_API_KEY` | Gemini API key | read from `secrets.properties` |
| `DATABASE_URL` | Full connection string, `postgresql://user:password@host/db`. Takes priority over the `DB_*` variables. | not set |
| `DB_HOST`, `DB_PORT`, `DB_NAME` | Database location | `localhost`, `5432`, `interview_db` |
| `DB_USERNAME`, `DB_PASSWORD` | Database login | `postgres`, `1234` |
| `DB_SSLMODE` | PostgreSQL SSL mode | `prefer` |
| `CORS_ALLOWED_ORIGINS` | Comma-separated frontend addresses allowed to call the API | `http://localhost:5173`, `:5174`, `:3000` |
| `PORT` | Port the backend listens on | `8080` |

The frontend reads one build-time variable:

| Variable | Purpose |
|---|---|
| `VITE_API_URL` | Address of the backend in production, for example `https://your-backend.onrender.com`. Leave it unset for local development. |

## API

### `POST /api/questions/generate`

Request:

```json
{
  "jobRole": "Backend Engineer",
  "topic": "Java",
  "difficulty": "Medium",
  "temperature": 0.7,
  "includeSampleAnswers": true
}
```

`jobRole`, `topic` and `difficulty` are required. `temperature` is between 0 and 1 and defaults to 0.7.

Response:

```json
{
  "technicalQuestions": [
    { "question": "…", "sampleAnswer": "…", "type": "TECHNICAL" }
  ],
  "behavioralQuestions": [
    { "question": "…", "sampleAnswer": "…", "type": "BEHAVIORAL" }
  ],
  "jobRole": "Backend Engineer",
  "topic": "Java",
  "difficulty": "Medium",
  "generatedAt": 1763112345678
}
```

Errors are returned as `{ "message": "…" }`:

| Status | Meaning |
|---|---|
| 429 | Gemini quota exceeded. The body also has `retryAfter` in seconds. |
| 503 | Gemini is overloaded on every fallback model. Try again shortly. |
| 500 | Any other failure. |

### `GET /api/questions/health`

Returns `{ "status": "Interview Question Generator API is running" }`.

## Deployment

The project is set up to deploy as three pieces:

- **Database:** any hosted PostgreSQL, such as Neon. Copy its connection string.
- **Backend:** a Docker web service built from `interview-backend/Dockerfile` (for example on Render). Set `DATABASE_URL`, `GEMINI_API_KEY` and `CORS_ALLOWED_ORIGINS` (the frontend's address).
- **Frontend:** a static site built from `interview-frontend` with `npm install && npm run build`, publishing the `dist` folder. Set `VITE_API_URL` to the backend's address.

## Security

Never commit API keys or database passwords. Keep them in `secrets.properties`, `.env.local`, or your host's environment variables; all of these files are git-ignored.
