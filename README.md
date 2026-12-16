# Hospital HRMS AI Platform

An AI-powered HR platform for a hospital, built as a set of independent Spring Boot + Spring AI microservices. Employees chat with an HR assistant that can look up their own HR data and answer policy questions, recruiters get AI-assisted resume screening, and every service is protected by role-based access control.

This is an ongoing project. Three of the five planned services are built so far. See the status table and the roadmap.

## Table of contents
- Project status
- Architecture
- Tech stack
- Services
    - 1. Policy RAG service
    - 2. HR Assistant service
    - 3. Resume Screening service
- Design principles
- Getting started
- Example requests

## Project status

| # | Service | Status | What it does |
|---|---|---|---|
| 1 | **Policy RAG** | ![Built](https://img.shields.io/badge/Status-Built-success) | Answers questions from HR policy documents using retrieval-augmented generation. |
| 2 | **HR Assistant** | ![Built](https://img.shields.io/badge/Status-Built-success) | Authentication, employees, leave management, and an AI chat assistant with tools. |
| 3 | **Resume Screening** | ![In Progress](https://img.shields.io/badge/Status-In_Progress-orange) | Screens and ranks uploaded resumes against a job posting. |
| 4 | **Natural-Language HR Analytics** | ![Planned](https://img.shields.io/badge/Status-Planned-blue) | Ask HR questions in plain English, answered through safe read-only queries. |
| 5 | **AI Performance Review Assistant** | ![Planned](https://img.shields.io/badge/Status-Planned-blue) | Helps managers draft and summarise performance reviews. |
| – | **Discovery Server (Eureka)** | ![Built](https://img.shields.io/badge/Status-Built-success) | Service registry used by the services to find each other. |

## Architecture
![image](https://github.com/kumarchy/springai-hrms-microservices/blob/main/Screenshot%20From%202026-12-16%2011-16-23.png)

Each service owns its own data and can be deployed, scaled and changed on its own. The HR Assistant finds the Policy RAG service through Eureka and calls it over HTTP from inside an AI tool.

## Tech stack
| Category | Technologies |
|---|---|
| **Language & Framework** | Java 21, Spring Boot 4.1 |
| **AI & LLM** | Spring AI 2.0, Google Gemini (Spring AI Google GenAI), Tool Calling, Structured Output, Chat Memory |
| **Vector Database & Retrieval** | PostgreSQL, pgvector (HNSW Index, Cosine Distance) |
| **Document Processing** | Apache Tika, Spring AI TikaDocumentReader |
| **Security** | Spring Security, JWT, BCrypt, Role-Based Access Control (RBAC) |
| **ORM & Data Access** | Spring Data JPA, Hibernate |
| **Service Discovery** | Spring Cloud Netflix Eureka (Spring Cloud 2025.1.x) |
| **HTTP Communication** | Spring WebClient, Spring Cloud LoadBalancer |
| **Build & Deployment** | Maven, Docker |

## Services
### 1. Policy RAG service
A retrieval-augmented chatbot that answers questions only from the policy documents it has been given.
- Policy documents are split and embedded into pgvector, and the most relevant chunks are retrieved for each question.
- Streaming chat endpoint (POST /api/chat) with a per-conversation conversationId and JDBC-backed chat memory.
- A strict system prompt: answer only from the retrieved text, give short structured answers, cite the section, say "not found" instead of guessing, and refuse unrelated questions.
- Low temperature for consistent, document-grounded answers.
- Registered with Eureka so other services can call it by name (policy-rag-service).
- Optional internal API key header so only the platform's own services can call it.

### 2. HR Assistant service
The core of the platform: login, employee and leave management, and an AI assistant on top of them.
### Authentication and authorization
- JWT login with BCrypt-hashed passwords and three roles: EMPLOYEE, MANAGER, HR_ADMIN.
- Role-based URL groups: /api/auth/** (public), /api/employee/**, /api/manager/**, /api/admin/**.
- Disabled or terminated accounts are rejected at login and on every request, so old tokens stop working.
- First-login password change enforced with a mustChangePassword flag.
- Accounts are created by HR only. There is no public registration.

### Employee management
- HR creates an employee and the linked login in one transaction. The user and employee share the same ID.
- Self-referencing manager hierarchy, with loop detection when changing a manager.
- Employees see their own profile and manager. Managers see only their direct reports.
- HR admin search with filters (department, status, name, manager) and pagination.
- Deactivation disables the login and is blocked while the employee still has direct reports.
- Centralised exception handling with consistent JSON errors.

### Leave management
- Leave types, yearly balances (created automatically, adjustable by HR) and leave requests.
- Rules enforced in the service: no overlapping requests, enough balance (pending requests count too), end date not before start date, no requests that span two years, and only the employee's direct manager can decide.
- Managers approve or reject with comments. Balance is deducted on approval and returned when approved leave is cancelled.
- Optimistic locking on balances so two approvals cannot overwrite each other.

### AI assistant (Spring AI tool calling)
- Chat endpoint (POST /api/employee/chat) with streaming responses and per-user chat memory.
- Tools: today's date, my profile, my manager, my leave balance, my leave requests, my team (managers), find a team member (managers), pending leave for my team (managers), HR policy search, and a two-step leave application.
- The employee ID is never a tool parameter. It is taken from the validated JWT and passed through the tool context, so the model cannot be tricked into reading someone else's data. Services re-check access on every call.
- Leave applications need confirmation, enforced in code: the assistant prepares a draft, the user must reply "yes" in a new message, and only then is it submitted.
- Policy questions are forwarded to the Policy RAG service through Eureka, and answers keep their section references.
- Structured answers (Answer / Details / Next step) and refusals for questions outside HR scope.

### 3. Resume Screening service
AI-assisted screening that recommends candidates for a human to review. It never rejects anyone on its own.
- HR creates job postings with required skills, nice-to-have skills, minimum experience and an education requirement.
- Upload a PDF or DOCX resume. Text is extracted with Tika after file-type and size checks.
- Redaction before the AI sees anything: email, phone, links, personal-detail lines (date of birth, gender, marital status, nationality, religion and similar) and the candidate's name are removed. Only the redacted text is stored.
- Spring AI structured output returns a typed analysis: matched skills, experience, education fit, strengths, concerns and short evidence quotes.
- Scores are calculated in code, not by the model: skills coverage, experience (capped by the required years), education, and a weighted overall score. A missing required skill caps the recommendation. Skills the model claims but that do not appear in the resume text are flagged as unverifiedSkills.
- Ranked list per job, duplicate detection (same file or same email), re-screening, and deletion of a candidate's data.
- Human decision workflow: shortlist, hold or reject, with a mandatory note for rejections.
- Full audit trail: each screening run is stored with the prompt version and model name.
- Prompt-injection defence: the resume is treated as untrusted data, and "give me a high score" text is flagged, not followed.

## Design principles
- The AI never decides who someone is. Identity and role come from the JWT, not from the model or the chat text.
- Least privilege everywhere. Each tool and endpoint returns only what its role may see, and services re-check access.
- Human in the loop. Leave submissions need explicit confirmation, and hiring decisions are made by recruiters.
- Grounded answers. Policy answers come only from retrieved documents, with "not found" as a valid answer.
- Privacy by design. Personal details are removed before AI processing, chat histories are private per employee, and candidate data can be deleted.
- Explainable results. Fixed scoring rules, stored reasoning, and versioned prompts.

## Getting started
### Prerequisites
- Java 21 and Maven
- PostgreSQL with the pgvector extension (for example the pgvector/pgvector:pg17 Docker image)
- A Google Gemini API key
- Docker (optional, for the database and containers)

## Run order
**1. Database:**
```bash
docker run --name hrms-postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d pgvector/pgvector:pg17
```
Create one database per service (for example policy_rag, hr_assistant, resume_screening) and run CREATE EXTENSION IF NOT EXISTS vector; in the Policy RAG database.
**2. Eureka server** (default port 8761).
**3. Policy RAG service**, then ingest your policy documents.
**4. HR Assistant service**, then create the first HR admin.
**5. Resume Screening service.**

## Configuration
Secrets and environment-specific values are passed as environment variables, which override application.properties.
| Variable | Purpose |
|---|---|
| `SPRING_DATASOURCE_URL` | Database connection URL for each service |
| `SPRING_DATASOURCE_USERNAME` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | Database password |
| `SPRING_AI_GOOGLE_GENAI_API_KEY` | Google Gemini API key |
| `JWT_SECRET` | Signing key shared by services that validate JWT tokens |
| `EUREKA_USER` | Discovery server username |
| `EUREKA_PASSWORD` | Discovery server password |
| `POLICY_SERVICE_API_KEY` | Optional internal API key between HR Assistant and Policy RAG |

> **Note:** Never commit actual API keys, database passwords, or JWT secrets to GitHub. Configure them through environment variables.

## Docker
Each service is intended to run as its own container, configured through environment variables:
```bash
docker run -d --name hr-assistant --env-file app.env -p 8080:8080 <your-dockerhub-user>/hr-assistant:latest
```
The target deployment is AWS (EC2 or containers, with PostgreSQL on RDS and pgvector enabled). A Docker Compose file for the whole platform is planned.

### Example requests
**Log in**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"employee@example.com","password":"your-password"}'
```

**Chat with the HR assistant**
```bash
curl -X POST http://localhost:8080/api/employee/chat \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"message":"How many annual leave days do I have left?","conversationId":"chat-1"}'
```
Example questions: "Who is my manager?", "Apply for 2 days of annual leave next Monday", "What is the notice period for resignation?" (policy search), and, as a manager, "Show my team" or "Any pending leave requests?"

**Screen a resume**
```bash
curl -X POST http://localhost:8082/api/screening/jobs/<jobId>/applications \
  -H "Authorization: Bearer <hr-admin-token>" \
  -F "file=@resume.pdf" \
  -F "candidateName=Jane Doe" \
  -F "candidateEmail=jane@example.com"
```
Ports and paths above are examples. Use the ones from your own configuration.
