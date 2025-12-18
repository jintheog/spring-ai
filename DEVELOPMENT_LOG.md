# Spring AI 챗봇 개발 과정 기록

이 문서는 Spring AI를 사용하여 기본 챗봇을 구축하고, RAG(Retrieval-Augmented Generation) 기능을 추가하여 고도화하는 전체 개발 과정을 프롬프트 기반으로 기록한 것입니다.

---

## 1부: 기본 챗봇 기능 구현

### 1단계: 프로젝트 빌드 환경 설정

- **파일**: `build.gradle`
- **목표**: Spring Boot 프로젝트의 기본 설정을 올바르게 구성하고, Spring AI 및 OpenAI 연동에 필요한 핵심 의존성을 추가합니다.
- **수행 내용**:
    1.  Spring Boot 및 의존성 관리 플러그인 버전을 안정적인 버전으로 수정 (`3.3.0`, `1.1.5`).
    2.  Spring AI의 Bill of Materials (BOM)를 `dependencyManagement`에 추가하여 라이브러리 버전 관리를 중앙화.
    3.  `spring-boot-starter-web`, `spring-ai-openai-spring-boot-starter` 등 필수 의존성을 추가.
    4.  Spring AI의 마일스톤 버전을 가져올 수 있도록 `repositories`에 `https://repo.spring.io/milestone`를 추가.

### 2단계: API 키 설정

- **파일**: `src/main/resources/application.properties`
- **목표**: OpenAI 서비스에 인증하기 위한 API 키를 애플리케이션에 설정합니다.
- **수행 내용**:
    - `application.properties` 파일에 `spring.ai.openai.api-key` 속성을 추가하고, 값으로 실제 API 키를 넣을 자리(`YOUR_OPENAI_API_KEY`)를 마련했습니다.

### 3단계: 기본 Chat Controller 생성

- **파일**: `src/main/java/com/example/springaitest/ChatController.java`
- **목표**: 사용자의 요청을 받아 AI 모델과 상호작용하는 기본적인 API 엔드포인트를 구현합니다.
- **수행 내용**:
    - `@RestController`를 사용하여 웹 요청을 처리하는 `ChatController`를 생성.
    - Spring AI의 `ChatClient`를 주입받아, `/ai/chat` 경로로 들어온 GET 요청의 `message` 파라미터를 AI에 전달하고, 생성된 답변을 문자열로 반환하는 로직을 작성.

---

## 2부: RAG (Retrieval-Augmented Generation) 기능 통합

### 4단계: Vector Store 의존성 추가

- **파일**: `build.gradle`
- **목표**: 텍스트 데이터를 벡터화하여 저장하고 검색할 수 있는 Vector Store 환경을 구축합니다. 별도의 설치가 필요 없는 H2 인메모리 데이터베이스를 사용하기로 결정했습니다.
- **수행 내용**:
    - `spring-ai-jdbc-store`, `spring-boot-starter-jdbc`, `com.h2database:h2` 의존성을 추가하여 JDBC 기반의 Vector Store를 구성.

### 5단계: 지식 베이스(Knowledge Base) 문서 준비

- **파일**: `src/main/resources/documents/faq.txt`
- **목표**: RAG가 답변의 근거로 사용할 원천 데이터를 준비합니다.
- **수행 내용**:
    - `documents` 디렉터리를 생성하고, 챗봇이 답변할 수 있는 정보가 담긴 `faq.txt` 파일을 작성. 이 파일은 간단한 Q&A 형식으로 구성.

### 6단계: Vector Store 설정

- **파일**: `src/main/resources/application.properties`
- **목표**: 애플리케이션이 H2 데이터베이스를 Vector Store로 인식하고 사용할 수 있도록 연결 정보를 설정합니다.
- **수행 내용**:
    - H2 데이터베이스 파일 경로(`spring.datasource.url`), 사용자 정보, 그리고 Vector Store 테이블 이름 및 스키마 초기화 옵션을 추가.

### 7단계: 데이터 자동 주입(Ingestion) 로직 구현

- **파일**: `src/main/java/com/example/springaitest/DataInitializer.java`
- **목표**: 애플리케이션 시작 시, 준비된 지식 베이스(`faq.txt`)를 자동으로 읽어와 Vector Store에 저장하는 로직을 구현합니다.
- **수행 내용**:
    - `ApplicationRunner`를 구현한 `DataInitializer` 컴포넌트를 생성.
    - `run` 메서드 내에서 `FileSystemDocumentReader`로 문서를 읽고, `TokenTextSplitter`로 텍스트를 의미 있는 단위로 분할한 뒤, `VectorStore`의 `add` 메서드를 통해 데이터베이스에 저장.

### 8단계: RAG 프롬프트 템플릿 작성

- **파일**: `src/main/resources/prompts/rag-prompt.st`
- **목표**: AI가 Vector Store에서 검색된 컨텍스트를 기반으로 답변을 생성하도록 명확하게 지시하는 프롬프트를 설계합니다.
- **수행 내용**:
    - AI의 역할을 정의하고, 제공된 `{context}` 정보를 사용하여 `{question}`에 답변하도록 지시.
    - 정보가 없을 경우, 답변을 지어내지 말고 "모른다"고 답하도록 제한하는 규칙을 추가.

### 9단계: Chat Controller RAG 로직으로 업데이트

- **파일**: `src/main/java/com/example/springaitest/ChatController.java`
- **목표**: 기존의 기본 챗봇 로직을 RAG 파이프라인과 통합하여, 지식 베이스 기반의 답변이 가능하도록 컨트롤러를 수정합니다.
- **수행 내용**:
    - `VectorStore`를 컨트롤러에 주입.
    - `/ai/chat` 메서드에서 사용자 질문이 들어오면, `vectorStore.similaritySearch()`를 호출하여 관련 문서를 검색.
    - 검색된 문서 내용을 `context` 변수로 조합.
    - `PromptTemplate`에 `context`와 사용자 질문(`question`)을 담아 최종 프롬프트를 생성하고, 이를 `ChatClient`에 전달하여 답변을 생성.

---

## 3부: 프로젝트 문서화

### 10단계: README 파일 생성

- **파일**: `README.md`
- **목표**: 다른 사용자가 프로젝트를 쉽게 이해하고, 설정하며, 실행할 수 있도록 안내하는 문서를 작성합니다.
- **수행 내용**:
    - 프로젝트의 주요 기능, 사용된 기술 스택, API 키 설정 방법, 애플리케이션 실행 방법, `curl`을 이용한 테스트 예시 등을 포함한 종합적인 안내서를 작성.
