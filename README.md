# <img src="src/main/resources/static/images/visitor/darori-envelope-logo.svg" width="32" alt=""> From. 다로리

다로리 마을의 소식과 주민 제보를 모아 AI로 뉴스레터를 만들고, 구독자에게 이메일로 전하는 웹 서비스입니다.

## 📌 Overview

- **주민 제보와 소식 등록** — 주민이 웹에서 직접 제보하고, 운영자가 검토·승인한 제보를 소식으로 등록합니다. 운영자는 소식 초안을 직접 작성할 수도 있습니다.
- **AI 뉴스레터 제작** — LLM이 소식 초안들을 바탕으로 사전 설정된 프롬프트에 맞춰 뉴스레터를 작성합니다.
- **발행 예약과 이메일 발송** — 운영자가 뉴스레터를 검토하고 발행을 예약하면, 예약 시각에 구독자에게 이메일을 발송합니다.

## 🚀 Deployment

- **Service URL**: https://from-darori.com
- **Swagger API Docs**:

## 🛠 Tech Stack

| 구분 | 기술 |
| --- | --- |
| Frontend | HTML5, CSS3, JavaScript |
| Backend | Java 17, Spring Boot, PostgreSQL 18 |
| Infra | Docker, Docker Compose, Nginx, AWS EC2, AWS SSM |
| CI/CD | GitHub Actions |
| External Services | Amazon S3, Amazon SES, OpenAI API (GPT-5.4) |

## 🏗 Architecture

<!-- 시스템 아키텍처 이미지를 추가한 뒤 여기에 삽입합니다. -->

## 🔄 Newsletter Workflow

```mermaid
flowchart TD
    A[주민이 웹에서 제보 제출] --> B[운영자가 제보 검토 및 승인]
    B --> C[승인된 제보를 소식으로 등록]
    C --> E[소식 초안 모음]
    D[운영자가 소식 초안 직접 작성] --> E
    E -. 첨부 이미지 저장 .-> S[Amazon S3]
    E --> F[사전 설정된 프롬프트로 AI 뉴스레터 제작]
    F --> G[운영자가 뉴스레터 검토 및 발행 예약]
    G --> H[예약 시각에 Amazon SES로 구독자에게 이메일 발송]
```
