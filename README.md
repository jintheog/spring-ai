# Spring AI 챗봇 예제

이 프로젝트는 Spring Boot와 Spring AI를 사용하여 간단한 AI 챗봇을 구축하는 방법을 보여주는 예제입니다. 기본적인 챗봇 기능에서 시작하여, RAG(Retrieval-Augmented Generation) 기술을 적용하여 로컬 파일 시스템의 정보를 기반으로 답변하는 챗봇으로 확장하는 과정을 포함합니다.

## 주요 기능

- **기본 챗봇**: OpenAI의 언어 모델을 사용하여 사용자의 질문에 응답합니다.
- **RAG (Retrieval-Augmented Generation)**:
    - 프로젝트 내의 텍스트 파일(`src/main/resources/documents/faq.txt`)을 지식 베이스로 사용합니다.
    - H2 인메모리 데이터베이스를 Vector Store로 활용하여, 애플리케이션 시작 시 자동으로 문서 내용을 임베딩하고 저장합니다.
    - 사용자 질문 시, 지식 베이스에서 가장 관련성 높은 정보를 검색하여 이를 기반으로 정확하고 신뢰도 있는 답변을 생성합니다.

## 기술 스택

- **언어**: Java 21
- **프레임워크**: Spring Boot 3.3.0
- **핵심 라이브러리**:
    - `spring-ai-openai-spring-boot-starter`: Spring AI와 OpenAI 연동
    - `spring-ai-jdbc-store`: JDBC를 이용한 Vector Store 구현
    - `spring-boot-starter-web`: RESTful API 엔드포인트
    - `spring-boot-starter-jdbc`: JDBC 데이터베이스 연동
- **AI 모델**: OpenAI (설정 필요)
- **Vector Store**: H2 인메모리 데이터베이스
- **빌드 도구**: Gradle

## 설정 방법

1.  **OpenAI API 키 설정**:
    - `src/main/resources/application.properties` 파일을 엽니다.
    - 아래 라인에서 `YOUR_OPENAI_API_KEY` 부분을 자신의 실제 OpenAI API 키로 교체합니다.
      ```properties
      spring.ai.openai.api-key=YOUR_OPENAI_API_KEY
      ```

## 실행 방법

1.  **프로젝트 빌드 및 실행**:
    - 터미널에서 아래 명령어를 실행하여 애플리케이션을 빌드하고 실행합니다.
      ```bash
      ./gradlew clean bootRun
      ```
    - 애플리케이션이 시작되면, 내장된 H2 데이터베이스에 Vector Store 테이블이 생성되고 `faq.txt` 파일의 내용이 자동으로 임베딩되어 저장됩니다.

## 테스트 방법

애플리케이션이 실행된 후, 웹 브라우저나 `curl` 명령어를 사용하여 API 엔드포인트를 테스트할 수 있습니다.

- **기본 농담 요청 (RAG 적용 전 초기 기능)**:
  ```bash
  curl "http://localhost:8080/ai/chat"
  ```

- **RAG 기반 질문**:
  `faq.txt` 파일의 내용을 기반으로 질문합니다.
  ```bash
  # RAG에 대해 질문하기
  curl "http://localhost:8080/ai/chat?message=RAG가%20무엇의%20약자인가요?"

  # 이 챗봇의 Vector Store에 대해 질문하기
  curl "http://localhost:8080/ai/chat?message=이%20챗봇은%20어떤%20Vector%20Store를%20사용하고%20있어?"
  ```

- **지식 베이스에 없는 내용 질문**:
  AI가 프롬프트 지시에 따라 모르는 내용은 지어내지 않는지 확인할 수 있습니다.
  ```bash
  curl "http://localhost:8080/ai/chat?message=2030년%20월드컵은%20어디서%20열리나요?"
  ```
