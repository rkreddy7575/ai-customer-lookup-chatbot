# AI Customer Lookup Chatbot

A Proof of Concept AI-integrated chatbot that allows users to look up customer information from a database using natural language. Powered by Groq (Llama 3.1 8B) with LangChain4j for function calling.

## Prerequisites

- **Java 21** — [Download from Adoptium](https://adoptium.net/)
- **Maven 3.9+** — [Download from Apache Maven](https://maven.apache.org/download.cgi)
- **Node.js 18+** and **npm** — [Download from nodejs.org](https://nodejs.org/)
- **Angular CLI** — Install globally: `npm install -g @angular/cli`
- **Groq API Key** — Sign up free at [console.groq.com](https://console.groq.com) and create an API key

## Setup

### 1. Get a Groq API Key

1. Sign up at [console.groq.com](https://console.groq.com) (free, no credit card required)
2. Create an API key from the dashboard
3. Set it as an environment variable:

```bash
export GROQ_API_KEY=your-api-key-here
```

On Windows (PowerShell):
```powershell
$env:GROQ_API_KEY="your-api-key-here"
```

### 2. Build and Run (Production — Single JAR)

```bash
mvn clean install -Pfrontend
mvn spring-boot:run
```

Access the application at `http://localhost:8080`.

### 3. Build and Run (Development — Separate Servers)

**Backend:**
```bash
mvn spring-boot:run
```

**Frontend (in a separate terminal):**
```bash
cd frontend
npm install
npm start
```

The frontend starts on `http://localhost:4200` and proxies `/api` requests to the backend at `http://localhost:8080`.

### 4. Access the Application

- **Production (single server):** `http://localhost:8080`
- **Development (frontend dev server):** `http://localhost:4200`
- **API endpoint:** `POST http://localhost:8080/api/chat`
- **Health check:** `GET http://localhost:8080/api/health`
- **H2 Console (debugging):** `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:customerdb`
  - Username: `sa`
  - Password: *(empty)*

## Deployment (Free)

### Deploy to Render.com

1. Push your code to a GitHub repository
2. Sign up at [render.com](https://render.com) (free tier)
3. Create a new Web Service, connect your repo
4. Set environment variables: `GROQ_API_KEY`
5. Build command: `mvn clean install -Pfrontend`
6. Start command: `java -jar target/ai-customer-lookup-chatbot-0.0.1-SNAPSHOT.jar`

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Backend | Spring Boot 3.4, Java 21 |
| LLM | Groq (Llama 3.1 8B) via LangChain4j |
| Database | H2 (in-memory) |
| ORM | Spring Data JPA |
| Frontend | Angular + Angular Material |
