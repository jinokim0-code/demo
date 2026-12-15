<div align="center">

# 자바웹프로그래밍(2) 공부 노트

**Spring Boot로 포트폴리오 사이트를 한 주씩 키워 가는 기록**

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F?logo=springboot&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?logo=thymeleaf&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?logo=mysql&logoColor=white)

<img src="docs/images/main.png" width="800" alt="포트폴리오 메인 화면">

</div>

## 목차

| 주차 | 내용 | 노트 |
|:---:|---|:---:|
| 2 | 개발환경 설정, 첫 화면 띄우기 | [보기](#week2) |
| 3 | 포트폴리오 화면 꾸미기 | [보기](#week3) |
| 4 | 데이터베이스 연동 | [보기](#week4) |
| 5 | 로그인, 로그아웃, 암호화 | [보기](#week5) |
| 6 | 권한 관리와 관리자 페이지 | [보기](#week6) |
| 7 | REST API와 JSON | [보기](#week7) |
| 9 | 게시판 CRUD와 본인 확인 | [보기](#week9) |
| 10 | 페이징, 검색, 댓글 | [보기](#week10) |
| 11 | 파일 업로드, 신청 바구니, 트랜잭션 | [보기](#week11) |
| 12 | WebSocket 실시간 알림 | [보기](#week12) |
| 13 | 동시성 제어와 선착순 신청 | [보기](#week13) |

(8주차는 중간고사)

<br>

<a id="week2"></a>

## 2주차. 개발환경 설정하고 첫 화면 띄우기

> **한 줄 요약:** 주소 하나 = 컨트롤러 메서드 하나 + 화면 하나.

### 핵심 개념

- **스프링 → 스프링 부트:** 스프링(2004)은 XML 설정이 복잡해 진입 장벽이 높았음. 부트(2014)는 **자동 설정, 내장 서버, 자동 재시작** 제공.
- **SSR:** 서버가 HTML을 완성해서 보냄. 이 수업의 기본 방식 (Thymeleaf).
- **MVC:** 데이터(Model), 화면(View), 요청 처리(Controller)를 나누는 구조.
- **eGov:** 스프링 기반 전자정부 프레임워크. 국내 공공기관 웹 프로젝트에서 많이 요구.

### 요청이 화면이 되기까지

```mermaid
sequenceDiagram
    autonumber
    participant B as 브라우저
    participant C as DemoController
    participant V as hello.html
    B->>C: GET /hello
    C->>C: model에 data 담기
    C->>V: "hello" 반환 (화면 이름)
    V-->>B: ${data}를 채운 HTML 응답
```

```java
@GetMapping("/hello")                       // /hello 로 GET 요청이 오면 실행
public String hello(Model model) {          // model = 화면에 넘길 데이터 바구니
    model.addAttribute("data", "반갑습니다."); // ("이름", 값)
    return "hello";                         // templates/hello.html
}
```

```html
<p th:text="${data}"></p>   <!-- data 라는 이름으로 담은 값이 여기 출력 -->
```

### 폴더 구분

| 폴더 | 넣는 것 | 주소로 바로 열림 |
|---|---|:---:|
| `templates/` | 데이터를 채워서 보여줄 화면 | X |
| `static/` | CSS, JS, 이미지 | O |

### 헷갈렸던 것

- `/hello.html`로 링크를 걸면 404. `templates` 파일은 컨트롤러 주소(`/hello`)로 열기.
- DB 설정 전에 JPA 의존성이 있으면 실행 안 됨. `pom.xml`에서 잠깐 주석 처리.

### 실행 화면

<p align="center">
<img src="docs/images/w2-hello.png" width="80%" alt="`/hello` 실행 화면"><br>
<sub>`/hello` 실행 화면</sub>
</p>

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| 의존성 | 필요한 라이브러리를 `pom.xml`에 적으면 Maven이 받아 줌 |
| JVM | 자바 코드가 실제로 실행되는 곳 |
| LTS | 오래 지원하는 버전 (자바 25) |
| `@Controller` | 요청을 받아 화면 이름을 돌려주는 클래스 |
| `@GetMapping` | GET 주소와 메서드 연결 |

### 연습문제

✓ `/hello2` 만들기 (속성 `data1` ~ `data5` 출력)

<br>

<a id="week3"></a>

## 3주차. 포트폴리오 화면 꾸미기

> **한 줄 요약:** 부트스트랩 템플릿을 내 포트폴리오로 바꾸기.

### 핵심 개념

- **웹 호스팅:** 서버 일부를 빌려 쓰는 것. 저렴한 일반형(카페24, 윅스 등)과 맞춤형(VPS, 클라우드).
- **웹 사이트 종류:** 랜딩(한 장), 회사 소개, 맞춤형(쇼핑몰, 예약).
- **맞춤형 서비스에 스프링 부트:** VPS나 클라우드 환경 필요. 개발 전에 비용부터 계산.
- **Bootstrap:** 미리 만든 CSS 클래스와 컴포넌트. **행(row)과 열(col)** 로 배치하고 화면 크기에 맞춰 자동 정렬(반응형).

<div align="center">
<img src="docs/images/skills.png" width="700" alt="기술 카드 영역">
</div>

### 화면이 열리는 두 가지 길

```text
resources
├── templates/index.html         주소 "/"  (타임리프가 화면 생성)
├── public/detailed_web.html     주소 "/detailed_web.html"  (파일 그대로)
└── static/css, js, images       꾸미는 파일
```

### 경로 고치기

```html
<link href="css/bootstrap.min.css">         <!-- 전: 상대 경로 -->
<link th:href="@{/css/bootstrap.min.css}">  <!-- 후: 타임리프 -->
```

VS Code 정규식 바꾸기로 한 번에 처리 가능.

```text
찾기 : (href|src)="(css|js|images)(/[^"]*)"
바꾸기 : th:$1="@{/$2$3}"
```

### 바꾼 것

- 메뉴 한글화 (홈페이지, 소개, 기술, 프로젝트, 연락처), 글씨 키움
- 프로필 사진 교체 (`static/images/profile.png`)
- 기술 카드: 웹, AI, 클라우드, 리눅스

### 새 탭 링크 속성

| 속성 | 하는 일 |
|---|---|
| `target="_blank"` | 새 탭에서 열기 |
| `rel="noopener"` | 새 탭이 원래 페이지를 조작 못 하게 막기 |
| `rel="noreferrer"` | 어디서 왔는지 안 알려주기 |

### 헷갈렸던 것

- 새로 고른 아이콘이 안 보임. 템플릿의 옛날 아이콘 파일에 없던 것. 최신 CDN 주소로 해결.

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| 원페이지 | 한 화면에서 스크롤로 이동하는 구성 |
| 그리드 | 가로를 12칸으로 나눠 배치 |
| 거터 | 열 사이 간격 |
| `@{...}` | 타임리프의 URL 표현. 컨텍스트 경로 자동 반영 |
| `public/`, `static/` | 파일 그대로 서비스하는 폴더 |

### 연습문제

✓ 기술 영역 4가지 정하고 아이콘 바꾸기<br>
✓ 분야별 상세 페이지 만들기<br>
✓ Lighthouse 성능 분석 (PC / 모바일 비교)

<br>

<a id="week4"></a>

## 4주차. 데이터베이스 연동

> **한 줄 요약:** 화면에 직접 적던 데이터를 MySQL에 저장하고 꺼내 보여주기.

### 핵심 개념

- **RDB:** 표(행, 열)로 저장. MySQL은 오라클이 관리하는 오픈소스 DB. 게시판, 블로그에서 많이 씀.
- **JPA:** 자바 객체와 테이블을 연결(ORM). SQL 대신 **메서드로 DB 제어**.
- **왜 JPA?** 개발자마다 다르던 DB 코드를 표준화. 구현체는 **Hibernate**.
- **영속성 컨텍스트:** 가져온 객체를 JPA가 보관하며 관리하는 공간.

### 누가 누구를 부르나

```mermaid
classDiagram
    direction LR
    DemoController --> TestService : 호출
    TestService --> TestRepository : 호출
    TestRepository --> TestDB : 조회
    class DemoController {
        getAllTestDBs()
    }
    class TestService {
        findAll()
    }
    class TestRepository {
        <<interface>>
        findByName(name)
    }
    class TestDB {
        Long id
        String name
        Integer age
        String gender
    }
```

### 계층별 역할

| 계층 | 하는 일 | 코드 |
|---|---|---|
| Entity | 테이블과 1:1로 대응하는 클래스 | `TestDB` |
| Repository | DB 읽고 쓰기 | `TestRepository` |
| Service | 업무 로직 | `TestService` |
| Controller | 요청 받아 화면 연결 | `DemoController` |

```java
public interface TestRepository extends JpaRepository<TestDB, Long> {
    TestDB findByName(String name);  // 메서드 이름만으로 SQL 생성
}
```

### 파라미터 정리

| 코드 | 파라미터 | 뜻 |
|---|---|---|
| `JpaRepository<TestDB, Long>` | `TestDB` | 어떤 테이블(엔티티)인지 |
| | `Long` | 기본키 타입 |
| `findByName(String name)` | `name` | `WHERE name = ?`에 들어갈 값 |
| `@Column(nullable = true)` | `nullable` | 빈 값 허용 여부 |

### 스스로 물어보기

<details>
<summary>SQL을 안 썼는데 왜 조회가 될까?</summary>

<code>save</code>, <code>findAll</code>, <code>findById</code>는 <code>JpaRepository</code>를 상속하면 이미 들어 있음.
</details>

<details>
<summary><code>ddl-auto=update</code>는 뭘 해줄까?</summary>

엔티티를 보고 없는 테이블, 컬럼을 만들어 줌. 운영 서버에서는 끄는 게 원칙.
</details>

### 실행 화면

<p align="center">
<img src="docs/images/w4-testdb.png" width="80%" alt="`/testdb`: DB의 행을 표로 출력"><br>
<sub>`/testdb`: DB의 행을 표로 출력</sub>
</p>

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| ORM | 객체(클래스)와 테이블 매핑 |
| `@Entity` | 테이블과 대응하는 클래스 |
| `@Id`, `@GeneratedValue` | 기본키, 번호 자동 증가 |
| 커넥터(드라이버) | 자바와 MySQL을 이어주는 라이브러리. JPA에는 미포함 |
| 의존성 주입(DI) | 필요한 객체를 직접 만들지 않고 스프링이 넣어줌 |

### 연습문제

✓ `age`, `gender` 컬럼 추가 후 `testdb.html`에 출력

<br>

<a id="week5"></a>

## 5주차. 로그인, 로그아웃, 암호화

> **한 줄 요약:** 로그인 검사는 Spring Security 담당, 내가 만들 것은 **회원 찾아주기**.

### 핵심 개념

- **OWASP Top 10:** 대표 보안 위험 10가지. 오늘은 A01(접근 제어 실패), A07(인증 실패).
- **필터 체인:** 요청이 컨트롤러에 닿기 전에 여러 보안 필터가 차례로 검사. 시큐리티는 **기본이 전부 잠금**.
- **암호화와 해시:** 암호화는 복호화 가능, 해시는 되돌릴 수 없음. 비밀번호는 **느린 해시 + 솔트**(BCrypt). MD5, SHA-1은 대입 공격에 취약.
- **로그인 유지 방식:** 세션(서버가 기억, 오늘 방식), 토큰(JWT, 서버 저장 X), 소셜 로그인(OAuth2), 패스키.

### 로그인 상태 변화

```mermaid
stateDiagram-v2
    state "로그인 안 함" as Out
    state "비밀번호 확인 중" as Check
    state "로그인 됨" as In
    [*] --> Out
    Out --> Check : POST /login
    Check --> Out : 불일치
    Check --> In : 일치
    In --> [*] : 로그아웃
```

`loadUserByUsername()`으로 회원을 찾고, `BCrypt matches()`로 비밀번호 비교.

### 핵심 코드

```java
member.setPassword(passwordEncoder.encode(form.getPassword())); // 암호화해서 저장

.rememberMe(remember -> remember
        .key("portfolio-remember-key")          // 쿠키 위변조 방지용 비밀키
        .tokenValiditySeconds(60 * 60 * 24 * 7)) // 7일 (초 단위)
```

### 파라미터 정리

| 코드 | 파라미터 | 뜻 |
|---|---|---|
| `encode(rawPassword)` | `rawPassword` | 사용자가 입력한 원래 비밀번호 |
| `matches(raw, encoded)` | `raw`, `encoded` | 입력값과 DB의 암호화 값 비교 |
| `loadUserByUsername(username)` | `username` | 로그인 폼의 아이디 |

### 스스로 물어보기

<details>
<summary>암호화한 문자열끼리 비교하면 왜 안 될까?</summary>

BCrypt는 매번 랜덤 솔트를 써서 결과가 달라짐. <code>matches()</code>로 확인.
</details>

<details>
<summary>CSRF 토큰은 왜 필요할까?</summary>

다른 사이트가 내 로그인 상태를 이용해 요청을 보내는 것 막기. <code>th:action</code>을 쓰면 자동으로 들어감.
</details>

### 헷갈렸던 것

| 증상 | 원인 |
|---|---|
| 가입, 로그인 때 403 | 폼에 `action=`을 써서 CSRF 토큰 빠짐 |
| 로그인이 계속 실패 | `implements UserDetailsService` 빠짐 |
| DB 비밀번호가 GitHub에 올라갈 수 있음 | `application-secret.properties`로 분리, `.gitignore`에 추가 |

### 실행 화면

| 로그인 화면 | 내 정보 (DB 정보와 시큐리티 권한) |
|---|---|
| <img src="docs/images/w5-login.png" alt="로그인 화면"> | <img src="docs/images/w5-mypage.png" alt="내 정보 (DB 정보와 시큐리티 권한)"> |

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| 인증 | 누구인지 확인 |
| 솔트 | 해시 전에 섞는 무작위 값 |
| 세션 | 로그인 상태를 서버에 저장, 브라우저는 번호(`JSESSIONID`)만 보관 |
| CSRF | 로그인된 상태를 악용해 몰래 요청 보내기 |
| `UserDetailsService` | 아이디로 회원을 찾아주는 인터페이스 |

### 연습문제

✓ 로그인 상태 유지 (7일)<br>
✓ 비밀번호 확인이 다르면 가입 막기

<br>

<a id="week6"></a>

## 6주차. 권한 관리와 관리자 페이지

> **한 줄 요약:** `USER`, `MANAGER`, `ADMIN`으로 나누고 들어갈 수 있는 곳 제한.

### 핵심 개념

- **자주 나는 사고:** `/admin` 주소 노출, 번호만 바꿔 남의 정보 조회(IDOR), 요청 조작으로 권한 상승. 공통 원인은 **권한 검사 누락**.
- **권한 관리 방식:** RBAC(역할 기준, 오늘 방식), ABAC(부서, 시간, 위치 같은 속성 기준).
- **최소 권한 원칙:** 필요한 만큼만 권한 부여. 해킹당해도 피해 최소화.
- **화면 숨김은 보안이 아님:** `sec:authorize`는 메뉴를 감출 뿐.

### 접근 가능 주소

| 주소 | 비로그인 | USER | MANAGER | ADMIN |
|---|:---:|:---:|:---:|:---:|
| `/` | O | O | O | O |
| `/mypage` | X | O | O | O |
| `/testdb` | X | X | O | O |
| `/admin/**` | X | X | X | O |

### 이중 확인

```mermaid
flowchart TD
    R([관리자 기능 요청]) --> A{URL 규칙<br>통과?}
    A -->|로그인 안 함| L[로그인 화면]
    A -->|권한 없음| X[403]
    A -->|통과| M{"@PreAuthorize<br>통과?"}
    M -->|아니오| X
    M -->|예| OK([기능 실행])
    style X fill:#ffe3e3,stroke:#c92a2a
    style OK fill:#e6fcf5,stroke:#099268
```

```java
.requestMatchers("/testdb").hasAnyRole("ADMIN", "MANAGER") // 1차: 주소에서 막기

@PreAuthorize("hasRole('ADMIN')")                          // 2차: 메서드에서 막기
public Member changeRole(Long id, String role) { ... }
```

### 파라미터 정리

| 코드 | 파라미터 | 뜻 |
|---|---|---|
| `requestMatchers("/admin/**")` | 주소 패턴 | `**`는 하위 주소 전부 |
| `hasRole("ADMIN")` | `"ADMIN"` | `ROLE_`은 자동으로 붙음 |
| `changeRole(Long id, String role)` | `id`, `role` | 대상 회원 번호, 새 권한 |

### 스스로 물어보기

<details>
<summary>메뉴를 숨기면 끝 아닐까?</summary>

주소를 직접 치면 열림. 서버에서 막아야 함.
</details>

<details>
<summary><code>/mypage?id=3</code>이 아니라 <code>/mypage</code>인 이유?</summary>

번호를 주소로 받으면 남의 번호를 넣어 볼 수 있음. 로그인한 사람 정보로 찾기.
</details>

### 헷갈렸던 것

- `hasRole("ROLE_ADMIN")`은 에러. `hasRole("ADMIN")`으로 쓰기.
- DB에서 권한을 바꿔도 그대로. 다시 로그인해야 반영.

### 실행 화면

| 관리자: 회원 관리 | USER가 접근하면 403 |
|---|---|
| <img src="docs/images/w6-admin-members.png" alt="관리자: 회원 관리"> | <img src="docs/images/w6-403.png" alt="USER가 접근하면 403"> |

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| 인가 | 이 기능을 써도 되는지 확인 |
| IDOR | 주소의 번호를 바꿔 남의 데이터에 접근 |
| `@PreAuthorize` | 메서드 실행 전 권한 검사 (`@EnableMethodSecurity` 필요) |
| `Principal` | 파라미터에 적으면 로그인한 사용자를 넣어줌 |

### 연습문제

✓ 관리자 본인의 권한 변경, 삭제 막기<br>
✓ `MANAGER` 권한 추가<br>
✓ USER에게 회원목록 메뉴 숨기기

<br>

<a id="week7"></a>

## 7주차. REST API와 JSON

> **한 줄 요약:** 화면(HTML) 대신 **데이터(JSON)** 만 주고받기. Postman으로 테스트.

### 핵심 개념

- **API:** 프로그램끼리 데이터를 주고받는 약속. 웹, 앱, AI 챗봇이 **서버 하나**를 함께 쓸 수 있음.
- **SSR과 CSR:** SSR은 서버가 HTML 완성, CSR은 서버가 JSON만 주고 화면(React, Vue)은 앱이 출력.
- **REST:** 주소는 **무엇을**, 메서드는 **어떻게**. GET 조회, POST 생성, PATCH 수정, DELETE 삭제.
- **JSON:** `{ }`는 객체, `[ ]`는 배열. 거의 모든 언어에서 지원.

### 화면과 데이터를 따로 받기

`/admin/members-api`는 빈 HTML만 받고, 데이터는 JavaScript `fetch`로 따로 받아 표 그리기.

### API 목록

| 메서드 | 주소 | 하는 일 | 성공 |
|---|---|---|:---:|
| GET | `/api/admin/members?keyword=` | 목록, 검색 | 200 |
| GET | `/api/admin/members/{id}` | 한 명 조회 | 200 |
| POST | `/api/admin/members` | 등록 | 201 |
| PATCH | `/api/admin/members/{id}/role` | 권한 변경 | 200 |
| DELETE | `/api/admin/members/{id}` | 삭제 | 204 |

### 상태 코드

```mermaid
timeline
    section 성공
        200 : 조회, 수정
        201 : 등록
        204 : 삭제
    section 내 요청이 잘못
        400 : 값이 이상함
        401 : 로그인 안 함
        403 : 권한 없음
        404 : 대상 없음
    section 서버가 잘못
        500 : 서버 오류
```

### 핵심 코드

```java
public record MemberResponse(Long id, String username, String name, String role) { } // password 없음
```

엔티티를 그대로 반환하면 비밀번호까지 JSON에 담김. 내보낼 값만 DTO에 담기.

### 파라미터 정리

| 어노테이션 | 값이 오는 곳 | 예 |
|---|---|---|
| `@PathVariable Long id` | 주소 중간 | `/members/3`의 `3` |
| `@RequestParam(required = false) String keyword` | `?` 뒤 | 없어도 됨 |
| `@RequestBody MemberForm form` | 요청 본문(JSON) | `{"username": "..."}` |

### 스스로 물어보기

<details>
<summary>401과 403은 뭐가 다를까?</summary>

401은 "누구세요?", 403은 "누군지는 아는데 권한이 없어요".
</details>

<details>
<summary><code>required</code>를 걸었는데 서버에서 또 검사하는 이유?</summary>

HTML 검사는 Postman에는 없음.
</details>

### 헷갈렸던 것

- API인데 로그인 화면이 돌아옴. `/api/`로 시작하는 주소는 302 대신 401을 주도록 설정.

### 실행 화면

<p align="center">
<img src="docs/images/w7-members-api.png" width="80%" alt="API 버전 관리 화면 (오른쪽에 요청과 응답)"><br>
<sub>API 버전 관리 화면 (오른쪽에 요청과 응답)</sub>
</p>

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| `@RestController` | 객체를 반환하면 JSON으로 자동 변환 |
| `@Controller` | 화면 이름 반환 |
| `record` | 값만 담는 짧은 클래스 |
| `ResponseEntity` | 상태 코드와 본문을 함께 반환 |
| Postman | 화면 없이 API를 호출해 보는 도구 |

### 연습문제

✓ 아이디, 이름으로 회원 검색 API<br>
✓ `@RestControllerAdvice`로 오류 처리 모으기

<br>

<a id="week9"></a>

## 9주차. 게시판 CRUD와 본인 확인

> **한 줄 요약:** 글쓰기, 읽기, 수정, 삭제를 만들고, 수정·삭제는 **글쓴이만** 가능하게 막기.

### 핵심 개념

- **게시판에 꼭 필요한 것:** 작성자, 본인 글만 수정(권한), 없는 글을 열면 안내(404).
- **세 가지 확인:** 로그인(누구세요?) → 역할(관리자인가?) → **주인(이 글을 쓴 사람인가?)**
- **무단 수정:** 주소의 번호만 바꿔 접근. OWASP A01과 같은 유형.

### 테이블 관계

```mermaid
erDiagram
    MEMBER ||--o{ POSTS : "글을 씀"
    MEMBER {
        bigint id PK
        varchar username
        varchar name
        varchar role
    }
    POSTS {
        bigint id PK
        varchar title
        text content
        bigint member_id FK
        int view_count
        datetime created_at
        datetime updated_at
    }
```

회원 1명 : 글 여러 개. 그래서 **글 쪽에** `@ManyToOne`.

```java
@ManyToOne(fetch = FetchType.LAZY)               // 여러 글(Many) → 회원 한 명(One)
@JoinColumn(name = "member_id", nullable = false) // DB에 생기는 외래 키 컬럼 이름
private Member author;                            // 아이디 문자열이 아니라 객체로 연결
```

### CRUD 정리

| 기능 | 화면 주소 | JPA | SQL | 로그인 |
|---|---|---|---|:---:|
| 쓰기 | `POST /board/write` | `save()` | INSERT | 필요 |
| 목록 | `GET /board` | `findAll()` | SELECT | X |
| 상세 | `GET /board/{id}` | `findById()` | SELECT | X |
| 수정 | `POST /board/{id}/edit` | `save()` | UPDATE | 글쓴이 |
| 삭제 | `POST /board/{id}/delete` | `delete()` | DELETE | 글쓴이, 관리자 |

HTML 폼은 GET, POST만 가능. 그래서 PATCH, DELETE 대신 주소 끝에 `/edit`, `/delete` 붙임.

### 핵심 코드: 본인 확인

```java
private void checkWriter(Post post) {
    String loginUsername = SecurityContextHolder.getContext()
            .getAuthentication().getName();                  // 지금 로그인한 아이디
    if (!post.getAuthor().getUsername().equals(loginUsername)) {
        throw new AccessDeniedException("본인이 쓴 글만 수정·삭제할 수 있습니다."); // → 403
    }
}
```

버튼 숨기기는 화면일 뿐. 주소로 직접 요청할 수 있으니 **서버에서 한 번 더 확인**.

### 파라미터 정리

| 코드 | 파라미터 | 뜻 |
|---|---|---|
| `write(PostForm form, String username)` | `form` | 화면에서 온 제목, 내용 |
| | `username` | 로그인한 아이디. 폼이 아니라 서버가 넣음 |
| `detail(@PathVariable Long id, Model model)` | `id` | `/board/3`의 `3` |
| `Sort.by(Sort.Direction.DESC, "id")` | `DESC`, `"id"` | 번호 큰 순 = 최신 글이 위 |
| `@Column(nullable = false, length = 100)` | `nullable`, `length` | 빈 값 금지, 100자까지 |

### 스스로 물어보기

<details>
<summary>작성자는 왜 폼에서 안 받을까?</summary>

폼 값은 바꿔서 보낼 수 있음. 받으면 남의 이름으로 글쓰기가 가능해짐.
</details>

<details>
<summary><code>save()</code> 하나로 INSERT와 UPDATE가 어떻게 구분될까?</summary>

`id`가 없으면 새 글이라 INSERT, 있으면 UPDATE.
</details>

<details>
<summary>삭제를 링크(GET)로 만들면 왜 위험할까?</summary>

주소를 여는 것만으로 삭제됨. POST 폼은 CSRF 토큰까지 확인.
</details>

<details>
<summary><code>FetchType.LAZY</code>는 뭐가 게으른 걸까?</summary>

글을 읽을 때 작성자는 바로 안 가져오고, `getAuthor().getName()`처럼 실제로 쓸 때 조회.
</details>

### 실행 화면

| 게시판 목록 | 내가 쓴 글에만 수정, 삭제 버튼 |
|---|---|
| <img src="docs/images/w9-board-list.png" alt="게시판 목록"> | <img src="docs/images/w9-detail-mine.png" alt="내가 쓴 글에만 수정, 삭제 버튼"> |

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| CRUD | 만들기, 읽기, 고치기, 지우기 |
| 외래 키(FK) | "이 회원 번호는 진짜 있어야 함"이라는 DB의 약속 |
| DTO | 화면과 주고받는 값만 담는 상자 |
| 변경 감지 | 트랜잭션 안에서는 값만 바꿔도 UPDATE가 나감 |
| 인증 / 인가 / 소유 확인 | 누구인지 / 써도 되는지 / 내 것인지 |
| `@PathVariable` | 주소 안의 번호를 파라미터로 받기 |

### 연습문제

✓ 조회수<br>
✓ 내가 쓴 글 모아 보기

**내가 쓴 글**은 메서드 이름만으로 SQL이 만들어짐.

| 이름 조각 | 뜻 |
|---|---|
| `findBy` | 찾기 |
| `Author_Username` | 작성자의 아이디로 |
| `OrderByIdDesc` | 최신 글부터 |

(10주차에서 여기에 페이지 나누기를 추가)

**조회수**는 처음엔 값을 읽어서 +1 후 저장. 점검하면서 8명이 동시에 열었더니 1만 올라감. DB에서 바로 더하도록 변경.

```java
@Modifying
@Query("UPDATE Post p SET p.viewCount = p.viewCount + 1 WHERE p.id = :id")
void increaseViewCount(@Param("id") Long id);   // :id 자리에 글 번호가 들어감
```

<br>

<a id="week10"></a>

## 10주차. 페이징, 검색, 댓글

> **한 줄 요약:** 글을 10개씩 나누고, 검색하고, 댓글 달기.

### 핵심 개념

- **나눠 보여주는 3가지:** 페이지 번호(원하는 위치로 바로 이동, 오늘 방식), 더보기 버튼, 무한 스크롤.
- **SQL 2번:** 페이지 하나에 목록 조회 1번 + 전체 개수 1번.
- **PRG 패턴:** POST 처리 → Redirect → GET. 새로고침해도 중복 저장 안 됨.
- **삭제 방법 3가지:** 막기, 함께 삭제(cascade), 삭제 표시. 무엇을 지우느냐에 따라 선택.
- **SQL 인젝션:** 검색어를 SQL에 이어 붙이면 위험. `:keyword` 바인딩은 값으로만 처리.

### 페이지 나누기

```mermaid
block-beta
    columns 3
    a["page=0"] b["page=1"] c["page=2"]
    d["23번 ~ 14번 글"] e["13번 ~ 4번 글"] f["3번 ~ 1번 글"]
```

글이 23개면 10개씩 3페이지. 페이지 번호는 **0부터**, 정렬은 최신 글부터. 검색어가 있으면 `search()`(제목 + 내용)나 `searchByWriter()`(작성자 이름)로 거른 뒤 나눔.

### 핵심 코드

```java
@Query("SELECT p FROM Post p WHERE p.title LIKE %:keyword% OR p.content LIKE %:keyword%")
Page<Post> search(@Param("keyword") String keyword, Pageable pageable);

PageRequest.of(Math.max(page, 0), 10, Sort.by(Sort.Direction.DESC, "id"));
```

```java
@OneToMany(mappedBy = "post", cascade = CascadeType.REMOVE) // 글을 지우면 댓글도 삭제
private List<Comment> comments = new ArrayList<>();
```

```properties
# 연결된 데이터를 글마다 조회하지 않고 IN (...)으로 묶어서 조회 (최대 100개)
spring.jpa.properties.hibernate.default_batch_fetch_size=100
```

### 파라미터 정리

| 코드 | 파라미터 | 뜻 |
|---|---|---|
| `PageRequest.of(page, size, sort)` | `page` | 몇 번째 페이지 (**0부터**) |
| | `size` | 한 페이지에 몇 개 |
| | `sort` | 정렬 기준 |
| `@Param("keyword")` | `"keyword"` | 쿼리의 `:keyword`와 연결 |
| `mappedBy = "post"` | `"post"` | 외래 키를 관리하는 `Comment`의 필드 |

### 스스로 물어보기

<details>
<summary>JPQL의 <code>Post</code>는 테이블 이름일까?</summary>

아님. 엔티티 이름. <code>posts</code>라고 쓰면 서버가 안 켜짐.
</details>

<details>
<summary>N+1 문제가 뭘까?</summary>

목록을 1번 조회한 뒤, 글마다 작성자와 댓글을 또 조회하는 것. 글 10개 목록에서 SQL이 22번 나감. 아래 설정으로 묶어서 가져오니 4번.
</details>

<details>
<summary>글을 쓴 회원을 삭제하면?</summary>

외래 키 때문에 DB가 거부. 서비스에서 먼저 확인하고 안내 메시지 보여주기.
</details>

### 실행 화면

| 검색 결과 2페이지 | 댓글 |
|---|---|
| <img src="docs/images/w10-search.png" alt="검색 결과 2페이지"> | <img src="docs/images/w10-comments.png" alt="댓글"> |

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| `Page` | 목록 + 전체 페이지 수, 전체 개수 |
| `OFFSET` | 앞의 몇 건을 건너뛰기. 뒤 페이지일수록 느림 |
| JPQL | 테이블 대신 엔티티 이름으로 쓰는 쿼리 |
| cascade | 부모를 지울 때 자식도 함께 |
| 연관관계의 주인 | 외래 키를 가진 쪽 (댓글) |

### 연습문제

✓ 내가 쓴 글 페이징<br>
✓ 작성자로 검색

<br>

<a id="week11"></a>

## 11주차. 파일 업로드, 신청 바구니, 트랜잭션

> **한 줄 요약:** 여러 개를 신청할 때 **전부 성공하거나 전부 취소**.

### 핵심 개념

- **트랜잭션:** 여러 작업을 한 묶음으로. 계좌 이체(출금 + 입금)가 대표 예.
- **ACID:** 원자성(전부 아니면 전무), 일관성(규칙 유지), 격리성(서로 끼어들지 않음), 지속성(커밋하면 남음).
- **프록시:** 스프링이 서비스 앞에 대리 객체를 세워 시작, 커밋, 롤백을 대신 처리.
- **바구니 보관:** 로그인 전에는 브라우저나 세션, 로그인 후에는 DB에 두면 기기가 달라도 유지. 오늘은 세션.
- **확정할 때 다시 확인:** 담는 사이에 자리가 찰 수 있음.

### 신청 확정 흐름

```mermaid
sequenceDiagram
    autonumber
    participant U as 사용자
    participant C as CartController
    participant S as EnrollmentService
    participant D as MySQL
    U->>C: POST /cart/confirm
    C->>S: confirm(아이디, 글 번호들)
    Note over S,D: 트랜잭션 시작
    loop 담은 글마다
        S->>D: 검사 후 신청 저장, 인원 +1
    end
    alt 모두 성공
        S->>D: commit
        C-->>U: 신청 확정
    else 하나라도 실패
        S->>D: rollback
        C-->>U: 실패 이유 (바구니 유지)
    end
```

### 핵심 코드

```java
@Transactional                       // 중간에 예외가 나면 앞의 저장까지 취소
public int confirm(String username, Collection<Long> postIds) { ... }
```

바구니는 DB가 아니라 **세션**에 글 번호만 저장. `Set`이라 같은 글은 한 번만 담김.

### 업로드 파일 검사

| 검사 | 막는 것 |
|---|---|
| 확장자 허용 목록 (`jpg`, `png`, `gif`, `webp`) | 실행 파일 업로드 |
| 파일 앞부분(시그니처) 확인 | 이름만 `.png`인 가짜 |
| 서버가 UUID로 새 이름 생성 | 덮어쓰기, `../` 경로 조작 |
| `uploads/` 폴더에 저장 | `static` 노출 |

### 파라미터 정리

| 코드 | 파라미터 | 뜻 |
|---|---|---|
| `confirm(username, postIds)` | `postIds` | 바구니에 담긴 글 번호들 |
| `MultipartFile poster` | `poster` | 업로드한 파일 |
| `max-file-size=5MB` | 크기 | 파일 하나의 최대 크기 |

### 스스로 물어보기

<details>
<summary>파일도 롤백될까?</summary>

안 됨. 롤백은 DB만. 그래서 글 삭제 때 파일은 DB 삭제가 확정된 뒤에 지움.
</details>

<details>
<summary>신청자가 있는 모집글은 왜 같이 안 지울까?</summary>

신청한 사람 모르게 내역이 사라지면 안 됨. 댓글은 같이 삭제, 신청은 삭제 막기.
</details>

### 실행 화면

| 포스터가 있는 모집글 | 신청 바구니 |
|---|---|
| <img src="docs/images/w11-recruit.png" alt="포스터가 있는 모집글"> | <img src="docs/images/w11-cart.png" alt="신청 바구니"> |

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| `multipart/form-data` | 파일을 보내는 폼 형식 |
| `MultipartFile` | 업로드한 파일을 받는 객체 |
| 커밋 / 롤백 | 모두 확정 / 모두 없던 일 |
| 변경 감지 | 트랜잭션 안에서 값만 바꿔도 UPDATE |
| 413 | 업로드 크기 초과 |

### 연습문제

✓ 신청 취소 (본인만, 인원 -1)<br>
✓ 신청자 있는 글, 회원 삭제 막기 + 포스터 파일 삭제

<br>

<a id="week12"></a>

## 12주차. WebSocket 실시간 알림

> **한 줄 요약:** 새로고침 없이 남은 자리와 알림이 바뀜. **커밋된 뒤에** 보내기.

### 핵심 개념

- **서버가 먼저 알려주는 4가지:** 폴링(3초마다 묻기, 헛걸음 많음), 롱 폴링(답이 생길 때까지 대기), SSE(서버 → 브라우저 한쪽), **WebSocket(양쪽)**.
- **연결 과정:** 처음 한 번은 HTTP로 `Upgrade: websocket` 요청 → `101 Switching Protocols` → 연결 유지.
- **STOMP:** WebSocket은 통로일 뿐이라, 그 위에 "어디로 보내고 누가 받는지" 약속을 얹음.
- **브로커:** 지금은 서버 안의 `SimpleBroker`. 서버가 여러 대면 RabbitMQ 같은 외부 브로커 필요.
- **알림의 두 얼굴:** 실시간 전송은 접속 중일 때만 도착. 실무에서는 **저장 + 실시간**.

### 커밋 뒤에 보내는 흐름

```mermaid
flowchart LR
    A([신청 확정]) --> B["저장<br>publishEvent()"]
    B --> C{commit<br>성공?}
    C -->|성공| N[RealtimeNotifier]
    C -->|rollback| X[아무것도 안 보냄]
    N --> T["/topic/seats<br>모두에게 남은 자리"]
    N --> U["/user/queue/notifications<br>글쓴이에게 알림"]
```

### 핵심 코드

```java
@TransactionalEventListener   // 기본값 AFTER_COMMIT
public void sendNotification(Notification notification) {
    messagingTemplate.convertAndSendToUser(
            notification.to(), "/queue/notifications", notification);
}
```

### 보내는 주소

| 주소 | 받는 사람 | 내용 |
|---|---|---|
| `/topic/seats` | 구독한 모두 | 남은 자리 |
| `/user/queue/notifications` | 그 사람만 | 신청, 취소, 댓글 알림 |

### 파라미터 정리

| 코드 | 파라미터 | 뜻 |
|---|---|---|
| `convertAndSendToUser(user, destination, payload)` | `user` | 받는 사람의 **로그인 아이디** |
| | `destination` | 구독 주소 |
| | `payload` | 보낼 객체 (JSON으로 변환) |
| `registry.addEndpoint("/ws")` | `"/ws"` | WebSocket 연결 주소 |

### 스스로 물어보기

<details>
<summary>HTTP로는 왜 안 될까?</summary>

HTTP는 브라우저가 물어봐야 대답. WebSocket은 서버가 먼저 보낼 수 있음.
</details>

<details>
<summary>서비스에서 바로 보내면 뭐가 문제일까?</summary>

롤백돼도 메시지는 이미 나감. 화면만 자리가 줄어든 것처럼 보임.
</details>

<details>
<summary>댓글 알림이 안 온다면?</summary>

<code>@Transactional</code>이 없으면 이 리스너는 실행되지 않음.
</details>

### 실행 화면

<p align="center">
<img src="docs/images/w12-realtime.png" width="80%" alt="다른 사람이 신청하면 새로고침 없이 자리와 알림이 바뀜"><br>
<sub>다른 사람이 신청하면 새로고침 없이 자리와 알림이 바뀜</sub>
</p>

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| Upgrade | HTTP 연결을 WebSocket으로 바꾸는 요청 |
| `/topic` | 구독한 모두에게 (방송) |
| `/user/queue` | 특정 사용자에게 (개인) |
| 이벤트 | "이런 일이 있었다"만 알리고 처리는 다른 곳에서 |
| `AFTER_COMMIT` | 커밋 성공 후 실행 (기본값) |

### 연습문제

✓ 신청 취소도 실시간 반영<br>
✓ 내 글에 댓글이 달리면 알림

<br>

<a id="week13"></a>

## 13주차. 동시성 제어와 선착순 신청

> **한 줄 요약:** 정원은 **잠금**으로, 중복 신청은 **UNIQUE 제약**으로 막기.

### 핵심 개념

- **선착순의 문제:** 정해진 시각에 요청이 몰림. 혼자 누르면 정상, 동시에 누르면 고장이라 **테스트에서 잘 안 보임**.
- **원인:** 읽기 → 검사 → 저장 사이에 다른 요청이 끼어듦.
- **격리 수준:** MySQL 기본은 `REPEATABLE READ`. 한 트랜잭션 안에서는 같은 것을 읽으면 같은 값.
- **두 겹 방어:** 코드의 중복 검사는 친절한 안내, DB의 UNIQUE는 **마지막 방어선**.
- **`synchronized`로는 부족:** 서버가 여러 대면 소용없음. DB 잠금과 제약은 DB를 같이 쓰면 유효.

### 잠금이 있으면 줄을 섬

```mermaid
gantt
    dateFormat s
    axisFormat %S
    section 사용자 A
    잠금 잡고 검사   :a1, 0, 3s
    저장, commit     :a2, after a1, 3s
    section 사용자 B
    대기             :crit, b1, 1, 5s
    잠금 잡고 검사   :b2, after a2, 3s
    정원 마감 (409)  :milestone, after b2, 0s
```

남은 자리 1개. B는 A가 commit할 때까지 대기하고, 그 뒤에 읽으면 남은 자리 0. (가로 숫자는 실제 시간이 아니라 순서)

### 핵심 코드

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)        // SELECT ... FOR UPDATE
@Query("SELECT p FROM Post p WHERE p.id = :id")
Optional<Post> findByIdForUpdate(@Param("id") Long id);

Set<Long> ordered = new TreeSet<>(postIds);  // 번호 순서대로 잠가서 교착 상태 방지

@UniqueConstraint(columnNames = { "member_id", "post_id" }) // 같은 신청은 한 줄만
```

### 동시 신청 테스트 결과 (30명)

| 상황 | 성공 | 거절(409) | 500 |
|---|:---:|:---:|:---:|
| 정원 1명 | 1 | 29 | 0 |
| 정원 5명 | 5 | 25 | 0 |
| 한 사람이 5번 | 1 | 4 | 0 |
| 글 두 개를 서로 반대 순서로 | 30 | 0 | 0 |

### 파라미터 정리

| 코드 | 파라미터 | 뜻 |
|---|---|---|
| `@Lock(PESSIMISTIC_WRITE)` | 잠금 종류 | 읽을 때 잠금, 다른 트랜잭션은 대기 |
| `POST /api/enrollments?postIds=3,4` | `postIds` | 신청할 글 번호 (여러 개 가능) |
| `columnNames` | `member_id`, `post_id` | 두 값의 조합이 중복 불가 |

### 스스로 물어보기

<details>
<summary>"마감인지 검사"했는데 왜 정원이 넘었을까?</summary>

동시에 읽으면 둘 다 "남은 자리 1"을 봄. 검사와 저장 사이에 틈이 있음.
</details>

<details>
<summary>잠갔는데 왜 중복 신청이 가능했을까?</summary>

잠근 글만 최신 값. 신청 내역 검사는 처음 읽은 시점의 값(스냅숏)을 봄.
</details>

<details>
<summary>낙관적 잠금은 왜 안 썼을까?</summary>

충돌이 나면 실패 처리. 선착순처럼 몰리는 곳은 기다리게 하는 비관적 잠금이 맞음.
</details>

### 실행 화면

<p align="center">
<img src="docs/images/w13-rush.png" width="80%" alt="30명이 동시에 신청: 정원만큼만 성공(200), 나머지는 409"><br>
<sub>30명이 동시에 신청: 정원만큼만 성공(200), 나머지는 409</sub>
</p>

### 핵심 용어

| 용어 | 뜻 |
|---|---|
| 경쟁 상태 | 누가 먼저 끝나느냐에 따라 결과가 달라짐 |
| 교착 상태 | 서로 상대의 잠금을 기다리며 멈춤 |
| 비관적 잠금 | 충돌할 거라 보고 미리 잠금 |
| 갱신 분실 | 둘 다 0을 읽고 1로 저장해 한 번이 사라짐 |
| 낙관적 잠금 | `@Version`으로 충돌을 나중에 감지 |
| UNIQUE 제약 | 같은 값 조합을 DB가 거절. 중복 데이터가 남아 있으면 추가 실패 |

### 연습문제

✓ 여러 글을 같은 순서로 잠가 교착 상태 없애기
