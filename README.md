# <img src="src/main/resources/static/images/visitor/darori-envelope-logo.svg" width="32" alt=""> From. 다로리
<img width="2362" height="1120" alt="screencapture-from-darori-2026-12-01-00_01_05 복사본" src="https://github.com/user-attachments/assets/6ad05a08-1daf-4424-a9f8-8cb72bdc4a6f" />

## 📌 Overview
다로리 마을의 소식과 주민들의 이야기를 담아, AI 뉴스레터로 마을과 사람을 잇는 웹 서비스입니다.

- **소식 초안 수집** — 승인된 주민 제보를 바탕으로 운영자가 소식 초안을 작성하거나, 직접 마을 소식을 입력합니다.
- **LLM 기반 뉴스레터 제작** — 간단한 문장으로 작성된 소식 초안들을 사전 설정된 프롬프트에 따라 뉴스레터로 구성합니다.
- **예약 발송** — 운영자가 뉴스레터 발행을 예약하면, 지정한 시각에 구독자에게 이메일을 발송합니다.

## 🚀 Deployment

- **Service URL**: https://from-darori.com
- **Swagger API Docs**: https://from-darori.com/swagger-ui/index.html
- **OpenAPI JSON**: https://from-darori.com/v3/api-docs

## 🛠 Tech Stack

| 구분 | 기술 |
| --- | --- |
| Frontend | HTML5, CSS3, JavaScript |
| Backend | Java 17, Spring Boot |
| Database | PostgreSQL 18 |
| Infrastructure | AWS EC2, Docker, Docker Compose, Nginx |
| CI/CD | GitHub Actions, AWS SSM (Run Command) |
| External Services | Amazon S3, Amazon SES, OpenAI API (GPT-5.4) |

## 🏗 Architecture
<img width="2800" height="1710" alt="darori-system-architecture" src="https://github.com/user-attachments/assets/58228265-304d-4c99-baad-fc1a24974d5d" />

## 🔄 Newsletter Workflow

```mermaid
flowchart TD
    A[주민 제보] --> B[운영자 검토·승인]
    B --> C[소식 초안 등록]
    D[운영자 직접 작성] --> C
    C -. 첨부 이미지 저장 .-> S[Amazon S3]
    C --> E[LLM 기반 뉴스레터 생성]
    E --> F[운영자 검토·수정]
    F --> G[발행 예약]
    G --> H[예약 시각에 Amazon SES로 발송]
    H --> I[구독자 이메일 수신]
```
