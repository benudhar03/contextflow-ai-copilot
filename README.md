# 🚀 ContextFlow AI Copilot

### 🧠 AI Developer Copilot + Resume Intelligence Platform
Built using **Spring WebFlux + RAG + OpenAI + MongoDB Vector Search**

---

## 📌 Overview

**ContextFlow AI Copilot** is a reactive, multi-domain AI platform designed to:

- 💻 Assist developers with code understanding, debugging, and API explanations
- 📄 Analyze and optimize resumes using ATS-based insights
- 📝 Generate professional, role-specific resumes
- 🎯 Guide students and professionals with AI-driven career roadmaps

Built with a **Reactive Architecture (Spring WebFlux)** and powered by **Retrieval-Augmented Generation (RAG)**.

---

## ⚡ Key Features

### 💻 Developer Copilot
- Explain code snippets and services
- Debug logs intelligently
- API understanding and summarization
- Context-aware responses using vector search

---

### 📄 Resume Analyzer
- ATS score generation
- Keyword gap analysis
- Resume improvement suggestions
- Bullet point enhancement

---

### 📝 Resume Builder
- Generate resumes from structured input
- Role-specific optimization (FAANG / Product-based)
- Action-driven, impact-based bullet points

---

### 🎯 Career Guidance (Student Focused)
- Personalized career roadmap
- Skill gap analysis
- Learning path recommendations

---

## 🏗️ Architecture

```text
Client (Streaming UI)
        ↓
Spring WebFlux Controller (Flux/Mono)
        ↓
AI Orchestrator Layer
        ↓
Parallel Execution:
   → Embedding (OpenAI)
   → Vector Search (MongoDB Atlas)
   → Cache (Redis)
        ↓
Context Aggregation (RAG)
        ↓
LLM Streaming Response
        ↓
Flux<String> → Real-time UI
```

## 🚀 Getting Started Project Structure

```
contextflow-ai-copilot/
│
├── api/                        # Controllers (WebFlux)
│   ├── AiController.java
│   ├── DevController.java
│   ├── ResumeController.java
│   └── CareerController.java
│
├── orchestrator/              # Query routing layer
│   └── QueryOrchestrator.java
│
├── domain/
│   ├── dev/                   # Developer Copilot
│   │   ├── DevService.java
│   │   ├── CodeParser.java
│   │   └── LogAnalyzer.java
│   │
│   ├── resume/                # Resume module
│   │   ├── ResumeService.java
│   │   ├── AtsAnalyzer.java
│   │   └── ResumeBuilder.java
│   │
│   └── career/                # Career guidance
│       ├── CareerService.java
│       ├── SkillGapAnalyzer.java
│       └── RoadmapGenerator.java
│
├── ai-core/                   # AI pipeline
│   ├── EmbeddingService.java
│   ├── LlmService.java
│   ├── PromptService.java
│   ├── ContextBuilder.java
│   └── RagPipeline.java
│
├── vector/                    # Vector search
│   └── VectorSearchService.java
│
├── cache/                     # Redis caching
│   └── RedisService.java
│
├── config/                    # Configurations
│   ├── OpenAIConfig.java
│   ├── MongoConfig.java
│   └── WebFluxConfig.java
│
├── model/
│   ├── request/
│   ├── response/
│   └── entity/
│
└── util/
    ├── CodeUtils.java
    ├── ResumeUtils.java
    └── CareerUtils.java
```

