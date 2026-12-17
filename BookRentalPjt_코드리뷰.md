# BookRentalPjt 코드 리뷰 & 해설 (초보자용)

> 소스를 읽어서 분석한 문서입니다. 서버를 실행하거나 DB에 접속해 확인하지는 않았습니다.
> 프로젝트 파일은 수정하지 않았습니다.

## 목차
0. 한눈에 보기
1. 전체 구조
2. 서버가 켜질 때 일어나는 일 (설정 파일)
3. 데이터베이스와 DTO
4. 요청 하나가 처리되는 순서
5. 관리자 회원 기능
6. 도서 기능
7. 화면(JSP, JavaScript, CSS)
8. 코드 리뷰: 고쳐야 할 점
9. 공부 순서 추천

---

# 0. 한눈에 보기

**도서관 관리자용 웹사이트**입니다. 사용 기술은 다음과 같습니다.

| 기술 | 역할 |
|---|---|
| Java 11 | 프로그래밍 언어 |
| Spring MVC 5.2 (Legacy) | 웹 요청 처리 |
| JSP + JSTL | 화면 |
| Spring JdbcTemplate | SQL 실행 |
| MySQL + HikariCP | DB와 연결 풀 |
| BCrypt | 비밀번호 암호화 |
| JavaMail | 메일 발송 |
| commons-fileupload | 표지 이미지 업로드 |

구현 상태는 이렇습니다.

| 기능 | 상태 |
|---|---|
| 회원가입, 로그인, 로그아웃 | 완료 |
| 관리자 목록, 승인 | 완료 |
| 계정 수정 | 완료 |
| 비밀번호 찾기 | 동작하지만 **메일이 고정 주소로 감** |
| 도서 등록, 검색, 상세 | 완료 |
| 도서 수정 | 완료, 대출가능 선택값 표시에 버그 |
| 도서 삭제 | **미구현** (누르면 404) |
| 대출도서, 전체도서, 희망도서 | 메뉴만 있음 |
| 사용자(USER) 화면 | Spring 기본 "Hello world" 화면 |

---

# 1. 전체 구조

## 1-1. 식당에 비유하면

| 계층 | 비유 | 하는 일 | 파일 |
|---|---|---|---|
| View (JSP) | 메뉴판, 접시 | 화면 보여주기, 입력받기 | `*.jsp` |
| Controller | 홀 직원 | 요청을 받고 어떤 화면을 줄지 결정 | `*Controller.java` |
| Service | 주방장 | 업무 규칙 판단 (중복 확인, 암호화 등) | `*Service.java` |
| DAO | 창고 담당 | SQL 실행 | `*Dao.java` |
| DTO | 쟁반 | 데이터를 담아 계층 사이를 운반 | `*Dto.java` |
| DB | 창고 | 데이터 저장 | MySQL `db_library` |

```
브라우저
   │ 요청 (예: /library/admin/member/loginConfirm)
   ▼
[필터] 한글 인코딩(UTF-8)
   ▼
[DispatcherServlet]  ← 모든 요청의 정문
   ▼
[Controller] ──▶ [Service] ──▶ [DAO] ──▶ [MySQL]
   │     ◀── DTO ──   ◀── DTO ──   ◀──
   ▼
[JSP] ──▶ HTML ──▶ 브라우저
```

규칙은 하나입니다. **Controller → Service → DAO 순서로만 부릅니다.** Controller는 SQL을 모르고, DAO는 화면을 모릅니다.

## 1-2. 폴더 구조

```
BookRentalPjt
├─ pom.xml                         ← 사용할 라이브러리 목록
└─ src/main
   ├─ java/com/office/library
   │  ├─ HomeController.java       ← 사용자 홈 "/"
   │  ├─ admin
   │  │  ├─ AdminHomeController    ← 관리자 홈 "/admin"
   │  │  └─ member                 ← 관리자 회원 기능
   │  │     ├─ AdminMemberController
   │  │     ├─ IAdminMemberService (인터페이스)
   │  │     ├─ AdminMemberService  (구현)
   │  │     ├─ AdminMemberDao
   │  │     ├─ AdminMemberDto
   │  │     └─ temp/               ← 인터페이스 연습용 (기능과 무관)
   │  └─ book
   │     ├─ BookDto
   │     └─ admin
   │        ├─ BookController / BookService / BookDao
   │        └─ util/UploadFileService  ← 이미지 저장
   ├─ resources/log4j.xml          ← 로그 설정
   └─ webapp
      ├─ resources/css, img        ← 누구나 받아갈 수 있는 정적 파일
      └─ WEB-INF                   ← 브라우저가 직접 접근할 수 없는 곳
         ├─ web.xml
         ├─ spring/*.xml           ← 스프링 설정
         └─ views/**.jsp           ← 화면
```

JSP를 `WEB-INF` 안에 두는 이유는 주소창으로 직접 열지 못하게 하고, 반드시 Controller를 거치게 하기 위해서입니다.

---

# 2. 서버가 켜질 때 일어나는 일

## 2-1. 순서

```
① Tomcat이 web.xml을 읽음
② ContextLoaderListener → Root 컨테이너 생성
     root / jdbc / security / mail / file -context.xml
③ DispatcherServlet → 자식 컨테이너 생성
     servlet-context.xml (Controller, Service, DAO 등록)
④ 객체끼리 연결(의존성 주입)
⑤ 요청을 받을 준비 완료
```

**Bean**은 스프링이 대신 만들어 보관하는 객체입니다. `new`를 직접 쓰지 않고 스프링에게서 받아 씁니다. **컨테이너**는 Bean을 담아두는 상자입니다. 자식 컨테이너는 부모의 Bean을 꺼내 쓸 수 있지만 반대는 안 됩니다. 그래서 DAO(자식)가 `jdbcTemplate`(부모)을 사용할 수 있습니다.

## 2-2. `pom.xml`

Maven이 라이브러리를 내려받는 목록입니다. `<dependency>` 하나가 라이브러리 하나입니다.

| dependency | 쓰는 곳 |
|---|---|
| `spring-context`, `spring-webmvc` | 스프링 기본, MVC |
| `spring-jdbc` | `JdbcTemplate` |
| `mysql-connector-j` | MySQL 접속 드라이버 |
| `HikariCP` | 커넥션 풀 |
| `spring-security-core` | `BCryptPasswordEncoder` |
| `spring-context-support`, `javax.mail` | 메일 |
| `commons-fileupload` | 파일 업로드 |
| `jstl` | JSP의 `<c:...>` 태그 |
| `servlet-api`, `jsp-api` | `provided` = Tomcat이 이미 갖고 있으니 배포본에서 제외 |
| `slf4j`, `log4j` | 로그 |

`<packaging>war</packaging>`는 Tomcat에 올리는 웹 압축 파일로 만든다는 뜻입니다.

## 2-3. `web.xml`

| 설정 | 의미 |
|---|---|
| `context-param` | Root 컨테이너가 읽을 XML 5개 |
| `ContextLoaderListener` | 서버 시작 때 Root 컨테이너를 만듦 |
| `appServlet` = `DispatcherServlet` | 모든 요청을 받는 정문 |
| `load-on-startup 1` | 첫 요청을 기다리지 않고 시작할 때 생성 |
| `url-pattern /` | 다른 서블릿이 안 가져가는 모든 주소 (`.jsp`는 제외) |
| `encodingFilter`, `/*` | 모든 요청/응답을 UTF-8로 → 한글 깨짐 방지 |

## 2-4. Spring 설정 파일

**`root-context.xml`**: 비어 있습니다.

**`jdbc-context.xml`**: DB 연결
- `dataSource`(HikariDataSource): DB 연결을 미리 여러 개 만들어 두고 빌려주는 **커넥션 풀**입니다. 접속할 때마다 새로 연결하면 느리기 때문입니다.
  - `jdbcUrl`: 내 PC(127.0.0.1)의 3306 포트, `db_library` DB
  - `maximumPoolSize 20`: 최대 20개
  - `minimumIdle 5`: 놀고 있는 연결을 최소 5개 유지
  - `connectionTimeout 30000`: 30초 안에 못 빌리면 에러
  - `idleTimeout`, `maxLifetime`: 오래 쉰 연결, 오래된 연결 교체
- `jdbcTemplate`: `dataSource`를 받아 SQL을 편하게 실행해 주는 객체. `ref="dataSource"`가 두 Bean을 연결합니다.

**`security-context.xml`**: `BCryptPasswordEncoder`를 등록합니다. 비밀번호를 **되돌릴 수 없는 문자열**로 바꿔 줍니다.

**`mail-context.xml`**: `mailSender`. Gmail SMTP(587 포트, STARTTLS)를 사용하며 계정과 앱 비밀번호가 적혀 있습니다.

**`file-context.xml`**: `multipartResolver`. 파일이 포함된 요청을 해석합니다. 최대 10,240,000바이트(약 10MB). **Bean 이름이 반드시 `multipartResolver`여야** 스프링이 인식합니다.

**`servlet-context.xml`**

| 설정 | 의미 |
|---|---|
| `annotation-driven` | `@GetMapping` 같은 어노테이션 사용 |
| `resources /resources/**` | CSS, 이미지는 Controller 없이 바로 전달 |
| `resources /libraryUploadImg/**` → `file:///c:/library/upload/` | 주소를 PC의 업로드 폴더에 연결 |
| `InternalResourceViewResolver` | `"admin/home"` → `/WEB-INF/views/admin/home.jsp` |
| `component-scan com.office.library` | `@Controller`, `@Service`, `@Repository`를 찾아 Bean 등록 |

## 2-5. 객체가 연결되는 모습

```
AdminMemberController
   └ IAdminMemberService (실제 객체: AdminMemberService)
        ├ AdminMemberDao ── JdbcTemplate ── dataSource
        ├ PasswordEncoder (BCrypt)
        └ JavaMailSenderImpl

BookController
   ├ BookService ── BookDao ── JdbcTemplate
   └ UploadFileService
```

코드에서는 **생성자 주입**을 씁니다.

```java
final private IAdminMemberService adminMemberService;   // 한 번 정하면 못 바꿈

@Autowired                                              // 스프링아, 넣어 줘
public AdminMemberController(IAdminMemberService s) {
    this.adminMemberService = s;
}
```

`BookDao`는 `@Autowired`가 없지만 생성자가 하나뿐이라 자동으로 주입됩니다.

**`log4j.xml`**은 로그를 콘솔에 어떤 모양으로 찍을지 정합니다. `src/test/resources`의 것은 테스트용입니다. 이 프로젝트는 대부분 `System.out.println`으로 흐름을 찍고 있어서, 콘솔의 `[클래스명] 메서드명()`을 따라가면 실행 순서를 눈으로 확인할 수 있습니다.

---

# 3. 데이터베이스와 DTO

## 3-1. 테이블 생성 SQL 해설

```sql
create database db_library;   -- DB 만들기
use db_library;               -- 앞으로 이 DB 사용
```

### `tbl_admin_member` (관리자)

| 컬럼 | 타입/옵션 | 의미 |
|---|---|---|
| `a_m_no` | int auto_increment, PK | 번호 자동 증가, 행을 구분하는 기본키 |
| `a_m_approval` | default 0 | 0=승인 대기, 1=승인. **0이면 로그인 불가** |
| `a_m_id` | unique | 아이디, 중복 금지 |
| `a_m_pw` | varchar(100) | BCrypt 결과(60자)를 담으므로 길게 |
| `a_m_name` | | 이름 |
| `a_m_gender` | char(1) | 'M' 또는 'W' |
| `a_m_part`, `a_m_position` | | 부서, 직책 |
| `a_m_mail`, `a_m_phone` | | 메일, 연락처 |
| `a_m_reg_date` | default current_timestamp | 등록 시각 자동 |
| `a_m_mod_date` | on update current_timestamp | 수정 시각 자동 갱신 |

### `tbl_book` (도서)

| 컬럼 | 의미 |
|---|---|
| `b_no` | 도서 번호(PK) |
| `b_thumbnail` | 표지 **파일 이름**만 저장 (파일 자체는 폴더에) |
| `b_name`, `b_author`, `b_publisher` | 도서명(30자), 저자, 발행처 |
| `b_publish_year` | 발행연도 4자리 |
| `b_isbn` | 국제표준도서번호, `alter`로 unique 추가 |
| `b_call_number` | 청구기호 |
| `b_rental_able` | tinyint, 0 또는 1 |
| `b_reg_date`, `b_mod_date` | 등록/수정 시각 |

### 기타 쿼리
- `desc 테이블`: 구조 확인
- `like '안드로이드%'`: 안드로이드로 **시작**
- `like '%안드로이드'`: 안드로이드로 **끝**
- `like '%안드로이드%'`: **포함** (프로젝트 검색이 이 방식)
- `order by b_no DESC`: 최신 등록 먼저

⚠️ 스크립트에 `delete from tbl_admin_member where a_m_no < 9;`가 섞여 있습니다. DBeaver에서 **전체 실행**하면 1~8번 관리자가 삭제됩니다. 테스트용 문장은 주석 처리하거나 분리하세요.

## 3-2. DTO

`AdminMemberDto`, `BookDto`는 **테이블의 한 행을 담는 상자**입니다.

```
DB 컬럼 a_m_id  ↔  DTO 필드 a_m_id  ↔  <input name="a_m_id">  ↔  ${item.a_m_id}
```

**네 곳의 이름이 같아서** 자동으로 연결됩니다. 하나라도 오타가 나면 값이 비어 버립니다.

- `private` 필드: 밖에서 직접 못 건드림
- `getXxx()` / `setXxx()`: 값을 꺼내고 넣는 통로
- 기본 생성자 `AdminMemberDto()`: 스프링이 객체를 만들 때 필요
- 매개변수 있는 생성자들: 현재는 사용하지 않음

---

# 4. 요청 하나가 처리되는 순서

"로그인 버튼 클릭"을 예로 들면 이렇습니다.

```
1. login_form.jsp의 button 클릭 → onclick="loginForm()"
2. login_form_js.jsp의 함수가 빈칸 검사 → form.submit()
3. POST /library/admin/member/loginConfirm
4. encodingFilter → DispatcherServlet
5. AdminMemberController.loginConfirm() 선택
     스프링이 AdminMemberDto를 만들고 setA_m_id(), setA_m_pw() 호출
6. AdminMemberService.loginConfirm()
7. AdminMemberDao.selectAdminByAMId()  → SELECT 실행
8. Service가 BCrypt로 비밀번호 비교 → 아이디 또는 null 반환
9. Controller가 세션에 저장, "admin/member/login_ok" 반환
10. ViewResolver → /WEB-INF/views/admin/member/login_ok.jsp
11. JSP가 HTML로 변환되어 브라우저에 표시
```

꼭 알아야 할 어노테이션

| 어노테이션 | 뜻 |
|---|---|
| `@Controller` / `@Service` / `@Repository` | 역할 표시 + Bean 등록 |
| `@RequestMapping("/admin/member")` | 클래스의 공통 주소 |
| `@GetMapping` | 조회, 화면 열기 (주소창, 링크) |
| `@PostMapping` | 데이터 전송 (폼 제출) |
| `@RequestParam("a_m_no")` | 주소의 `?a_m_no=3` 값을 받음 |

`Model`은 화면에 넘길 데이터 가방이고, `ModelAndView`는 데이터 가방에 화면 이름까지 담은 것입니다. `redirect:`는 "이 주소로 다시 요청해라"라는 뜻입니다.

**세션**은 서버가 사용자별로 갖는 저장 공간입니다. 이 프로젝트는 `signInedAdminMemberID`라는 이름으로 아이디를 저장하고, 이 값이 있으면 로그인 상태로 봅니다. 이름은 글자 하나까지 똑같이 써야 값을 꺼낼 수 있습니다.

---

# 5. 관리자 회원 기능

## 5-0. 주소 전체 목록

| 주소 (`/admin/member` 뒤) | 방식 | 화면 |
|---|---|---|
| `/createAccountForm` | GET | create_account_form |
| `/createAccountConfirm` | POST | create_account_ok / ng |
| `/loginForm` | GET | login_form |
| `/loginConfirm` | POST | login_ok / ng |
| `/logoutConfirm` | GET | redirect:/admin |
| `/listupAdmin` | GET | listup_admins |
| `/setAdminApproval?a_m_no=` | GET | redirect: 목록 |
| `/modifyAccountForm` | GET | modify_account_form |
| `/modifyAccountConfirm` | POST | modify_account_ok / ng |
| `/findPasswordForm` | GET | find_password_form |
| `/findPasswordConfirm` | POST | find_password_ok / ng |

`~Form`은 입력 화면을 여는 것, `~Confirm`은 입력을 처리하는 것이라는 명명 규칙입니다.

## 5-1. Controller / Service / DAO의 공통 요소

```java
final private String CLASS_NAME = "[AdminMemberController] ";
System.out.println(CLASS_NAME.concat("createAccountForm()"));
```
`concat`은 문자열 이어 붙이기입니다. 어디가 실행 중인지 콘솔에 표시합니다.

```java
String nextPage = "admin/member/create_account_form";
return nextPage;     // 이 문자열이 JSP 경로가 됨
```

`IAdminMemberService`는 **"이런 메서드가 있어야 한다"는 약속(인터페이스)** 7개를 적어 둔 것이고, `AdminMemberService`가 `implements`로 실제 내용을 만듭니다. Controller는 약속에만 의존하므로 구현을 바꿔도 Controller를 고치지 않아도 됩니다.

## 5-2. 회원가입

```
create_account_form.jsp → create_account_form_js (빈칸, 비밀번호 일치 검사)
 → Controller.createAccountConfirm(dto)
 → Service: ① isAdminMember(id) 중복 확인
            ② passwordEncoder.encode(pw) 암호화
            ③ insertAdminAccount(dto)
 → ok / ng
```

Service의 결과 코드

```java
ADMIN_ACCOUNT_ALREADY_EXIST  =  0   // 중복
ADMIN_ACCOUNT_CREATE_SUCCESS =  1   // 성공
ADMIN_ACCOUNT_CREATE_FAIL    = -1   // 실패
```
Controller의 `if (result <= 0)`은 중복과 실패를 모두 ng 화면으로 보냅니다. 숫자에 이름을 붙인 `static final` 상수입니다.

**DAO `isAdminMember`**
```java
String sql = "select count(*) from tbl_admin_member where a_m_id = ?";
int result = 1;                       // 에러 나면 "이미 있음"으로 간주 (안전 쪽)
result = jdbcTemplate.queryForObject(sql, Integer.class, a_m_id);
return result > 0 ? true : false;     // result > 0 만 써도 같음
```
`?`는 값이 들어갈 자리입니다. 값을 문자열로 이어 붙이지 않아서 **SQL 인젝션을 막습니다.**

**DAO `insertAdminAccount`**: SQL 문자열을 조금씩 이어 붙이면서 `args` 목록에 값을 같은 순서로 담습니다. 아이디가 `super admin`이면 `a_m_approval = 1`을 추가해서 **최고 관리자는 바로 승인**됩니다. 그때는 `?`가 9개, 아니면 8개입니다. `jdbcTemplate.update()`는 insert/update/delete에 쓰며 **영향받은 행 수**를 돌려줍니다.

## 5-3. 로그인 / 로그아웃

**DAO `selectAdminByAMId`**
```java
"select * from tbl_admin_member where a_m_id = ? AND a_m_approval > 0"
```
승인되지 않은 계정은 조회 자체가 안 됩니다.

`RowMapper`의 `mapRow()`는 **결과 한 행마다 한 번씩 호출**되어, `ResultSet`의 값을 DTO로 옮깁니다. `new RowMapper<...>() {...}`는 이름 없는 클래스를 그 자리에서 만드는 **익명 클래스** 문법입니다.

```java
return adminMemberDtos.size() > 0 ? adminMemberDtos.get(0) : null;
// 결과가 있으면 첫 번째, 없으면 null
```

**Service**
```java
selectedDto != null
  && passwordEncoder.matches(입력한 평문, DB의 암호문)
```
BCrypt는 같은 비밀번호도 매번 다른 암호문이 나오므로, `equals`가 아니라 **`matches`** 로 비교해야 합니다. `&&`는 앞이 거짓이면 뒤를 실행하지 않아 null 에러도 막습니다.

**Controller**
```java
session.setAttribute("signInedAdminMemberID", a_m_id);
session.setMaxInactiveInterval(60 * 30);   // 30분 동안 활동 없으면 만료
```
로그아웃은 `session.invalidate()`로 세션을 통째로 버립니다.

## 5-4. 관리자 목록과 승인

`listupAdmin()`은 로그인 확인 → `selectAdmins()`(전체 조회) → `ModelAndView`에 담아 반환합니다. 주석 처리된 위쪽 코드는 같은 기능의 `Model` 버전입니다.

화면에서는
```jsp
<c:forEach var="item" items="${adminMemberDtos}">   <%-- 목록 반복 --%>
  ${item.a_m_id}                                     <%-- getA_m_id() 호출 --%>
<c:choose><c:when test="${item.a_m_approval eq 0}">  <%-- if / else if --%>
<c:url ... var="approval_url"><c:param name="a_m_no" .../></c:url>
```
승인처리 링크 클릭 → `setAdminApproval?a_m_no=3` → `update ... set a_m_approval = 1` → 목록으로 redirect(새로고침 효과).

## 5-5. 계정 수정

1. `modifyAccountForm`: 세션의 아이디로 `selectAdminMemberByAMId` 조회(승인 조건 없음) → `model.addAttribute("signInedAdminMemberDto", ...)`로 화면에 전달
2. JSP가 `value="${...}"`로 기존 값을 채움
   - 아이디는 `readonly disabled` → 전송되지 않음
   - `a_m_no`는 `hidden`으로 전송 → 어느 행을 고칠지 식별
3. `modifyAccountConfirm`: 비밀번호를 다시 암호화 → `updateMemberByAMNo` → 수정된 행 수가 0 이하면 ng

`String.valueOf(object)`는 `Object`를 문자열로 바꿉니다.

## 5-6. 비밀번호 찾기

```
아이디+이름+메일 일치 확인 (selectAdminMIdAndMNameAndMMail)
 → createNewPassword() : 0-9, a-z 중 8글자
 → updatePassword() : 암호화해서 저장
 → sendNewPasswordByMail()
```
- `SecureRandom`: 예측이 어려운 난수 생성기
- `index % 2 == 0`이면 대문자로 (숫자는 변화 없음)
- `MimeMessagePreparator.prepare()`: 받는 사람, 제목, 본문을 채우면 `send()`가 발송

---

# 6. 도서 기능

## 6-0. 주소 목록 (`/book/admin` 뒤)

| 주소 | 방식 | 화면 |
|---|---|---|
| `/registerBookForm` | GET | register_book_form |
| `/registerBookConfirm` | POST | register_book_ok / ng |
| `/searchBookConfrim` | GET | search_book |
| `/bookDetail?b_no=` | GET | book_detail |
| `/modifyBookForm?b_no=` | GET | modify_book_form |
| `/modifyrBookConfirm` | POST | modify_book_ok / ng |
| `/deleteBookConfirm?b_no=` | GET | delete_book_ok (**파일 없음**) |

## 6-1. 도서 등록

```
폼(enctype="multipart/form-data") → JS 검사
 → Controller: 파일이 있으면 UploadFileService.upload() → dto.setB_thumbnail(파일명)
 → BookService: inISBN() 중복 확인 → insertNewBook()
```
`enctype="multipart/form-data"`가 있어야 파일이 전송되고, `@RequestParam("file") MultipartFile file`이 `<input type="file" name="file">`을 받습니다.

**`UploadFileService.upload()`**
```java
String fileOriName = file.getOriginalFilename();           // abc.jpg
fileOriName.substring(fileOriName.lastIndexOf("."), ...)   // .jpg
UUID.randomUUID().toString().replaceAll("-", "")           // 겹치지 않는 임의 이름
file.transferTo(saveFile);                                 // c:\library\upload\ 에 저장
```
같은 이름의 파일이 덮어써지지 않도록 이름을 바꾸고, 그 이름을 DB에 저장합니다.

**`insertNewBook`**은 회원가입과 같은 방식으로, 표지가 있으면 `?` 8개, 없으면 7개입니다. 숫자는 `Integer.toString()`으로 문자열 목록에 담습니다.

## 6-2. 검색

상단 nav의 검색창(`search_book_form`) → `?b_name=자바` → `bookDto.getB_name()` → DAO:

```java
RowMapper<BookDto> rowMapper = BeanPropertyRowMapper.newInstance(BookDto.class);
jdbcTemplate.query(sql, rowMapper, "%" + b_name + "%");
```
`BeanPropertyRowMapper`는 **컬럼명과 필드명이 같으면 자동으로 옮겨 줍니다.** 회원 DAO의 긴 `mapRow` 코드를 두 줄로 줄인 것입니다. 주석 처리된 코드는 이전의 수동 방식입니다. 결과가 없으면 `null`을 돌려주고 화면은 빈 표가 됩니다.

## 6-3. 상세

`bookDetail?b_no=3` → `selectBookByBNo` → `book_detail.jsp`
- 표지: `<img src="/libraryUploadImg/파일명">` → 2-4의 리소스 매핑을 거쳐 `c:\library\upload\`에서 읽음
- 대출 표시: 0=대출중, 1=대출가능, 그 외=대출불가
- `book_detail_js.jsp`의 `deleteBook()`: `confirm` 창에서 확인하면 삭제 주소로 이동

## 6-4. 수정

`modifyBookForm`(로그인 확인) → 기존 값 채운 폼 → `modifyrBookConfirm` → `updateBook()`.
새 파일을 고르지 않으면 `b_thumbnail`이 `null`이라 SQL에서 빠지고 **기존 표지가 유지**됩니다. `where b_no = ?`의 `b_no`는 hidden 값입니다.

결과 상수: `BOOK_MODIFY_SUCCESS = 1`, `BOOK_MODIFY_FAIL = 0`.

---

# 7. 화면(JSP, JS, CSS)

## 7-1. 조립 방식

대부분의 화면은 같은 틀에 가운데만 다릅니다.

```
<head>  title.jsp (common.css + <title>)
        화면별 CSS
        화면별 JS (필요할 때)
<body>  header.jsp
        nav.jsp (+ nav_js.jsp)
        <section> ← 화면마다 다른 내용
        footer.jsp
```
`<jsp:include page="../../include/header.jsp"/>`의 `../`는 상위 폴더입니다.

- `<%@ page ... %>`: 인코딩 등 JSP 설정
- `<%@ taglib prefix="c" ... %>`: JSTL 사용 선언
- `<% ... %>`: 스크립틀릿(JSP 안의 Java)
- `${...}`: EL, 값 출력
- `<c:url value='/...'/>`: 앞에 `/library`를 자동으로 붙여 줌

## 7-2. 파일별 설명

| 파일 | 역할 |
|---|---|
| `views/home.jsp` | 사용자 홈. 서버 시간 출력 (`HomeController`가 `serverTime` 전달) |
| `include/title.jsp` | 공통 CSS, 제목 |
| `include/header.jsp` | USER HOME, ADMIN HOME, 사이트 제목 |
| `include/footer.jsp` | 저작권 문구 |
| `admin/home.jsp` | 관리자 홈 (`AdminHomeController`, `""`와 `"/"` 모두 처리) |
| `admin/include/nav.jsp` | 로그인 여부에 따라 메뉴 변경, 검색창. `super admin`만 "관리자목록" 표시 |
| `admin/include/nav_js.jsp` | 검색어 빈칸 검사 (화살표 함수) |
| `admin/include/*_form_js.jsp` | 각 폼의 빈칸 검사 후 `form.submit()` |
| `admin/include/book_detail_js.jsp` | 삭제 확인창 |
| `admin/member/*.jsp` | 회원 화면. `_form`=입력, `_ok`=성공, `_ng`=실패 |
| `admin/book/*.jsp` | 도서 화면 |

JS 검사 함수의 공통 형태:
```js
let form = document.login_form;        // name="login_form"인 폼
if (form.a_m_id.value === '') {        // 비었으면
    alert('INPUT ADMIN ID!!');
    form.a_m_id.focus();               // 커서 이동
} else { form.submit(); }              // 통과하면 전송
```
그래서 버튼이 `type="submit"`이 아니라 `type="button"`입니다.

## 7-3. CSS

| 파일 | 대상 |
|---|---|
| `common/common.css` | 여백 초기화, 입력창·버튼 공통 모양 |
| `include/header.css`, `footer.css` | 머리글, 바닥글 |
| `admin/include/nav.css` | 메뉴, 검색창 |
| `admin/*.css` | 화면 이름과 1:1 대응 |

`width: 1200px; margin: 0 auto`는 가운데 정렬, `float: right`는 메뉴를 오른쪽부터 나열, `overflow: hidden`은 float로 무너지는 높이를 잡아 주는 용도입니다. float 때문에 **HTML에 먼저 쓴 메뉴(로그아웃)가 가장 오른쪽**에 보입니다.

## 7-4. 기능과 무관한 파일

- `temp/IStudent, Student, MainClass`: 인터페이스 타입으로 객체를 받는 연습
- `resources/css/admin/include/listup_admins.css`: 화면에서 쓰지 않는 파일 (`#section _wrap` 오타도 있음)
- `resources/img/bts.jpg`, `bts.jpt`: 코드에서 참조를 확인하지 않은 이미지, `.jpt`는 확장자 오타로 보임
- `root-context.xml`: 내용 없음

---

# 8. 코드 리뷰: 고쳐야 할 점

## 🔴 심각 (먼저 고치세요)

### 8-1. 로그인 없이 남의 비밀번호를 바꿀 수 있음
`modifyAccountConfirm`에 세션 확인이 없고, 수정 대상 `a_m_no`를 화면의 hidden 값으로 믿습니다. `a_m_no=1`을 담아 POST하면 최고 관리자 계정이 바뀝니다.

```java
@PostMapping("/modifyAccountConfirm")
public String modifyAccountConfirm(AdminMemberDto adminMemberDto, HttpSession session) {
    Object obj = session.getAttribute("signInedAdminMemberID");
    if (obj == null) {
        return "redirect:/admin/member/loginForm";
    }
    AdminMemberDto me = adminMemberService.modifyAccountForm(String.valueOf(obj));
    adminMemberDto.setA_m_no(me.getA_m_no());   // 번호는 서버가 결정
    // 이하 기존 코드
}
```

### 8-2. 권한 확인이 빠진 곳

| 기능 | 현재 | 필요 |
|---|---|---|
| `listupAdmin`, `setAdminApproval` | 로그인만 확인 → **일반 관리자도 주소로 접근, 승인 가능** | `super admin`인지 확인 |
| `registerBookForm`, `registerBookConfirm` | 확인 없음 | 로그인 확인 |
| `modifyrBookConfirm` | 확인 없음 | 로그인 확인 |

메뉴를 숨기는 것은 보안이 아닙니다.

```java
if (!"super admin".equals(session.getAttribute("signInedAdminMemberID"))) {
    return "redirect:/admin";
}
```
(`listupAdmin`은 `ModelAndView`를 반환하므로 `setViewName`으로 같은 처리를 합니다.)

또 `super admin`은 **먼저 가입한 사람이 차지**합니다. 처음 배포할 때 바로 만들어 두세요.

### 8-3. 새 비밀번호가 고정 주소로 발송됨
```java
mimeMessageHelper.setTo("pyspjh92@hanmail.net");
//  mimeMessageHelper.setTo(toMailAddr);
```
테스트용이라면 되돌려야 합니다. 지금은 사용자가 새 비밀번호를 받지 못해 로그인할 수 없게 됩니다.
```java
mimeMessageHelper.setTo(toMailAddr);
```
함께 고칠 점:
- 새 비밀번호를 콘솔에 출력하는 `System.out.println`을 삭제
- DB를 바꾼 **뒤에** 메일이 실패하면 에러 화면이 뜨고 비밀번호만 바뀐 상태가 됨 → `send()`를 `try-catch`로 감싸 실패를 알리기

### 8-4. 설정 파일의 비밀번호
`mail-context.xml`의 Gmail 앱 비밀번호와 `jdbc-context.xml`의 `root` 비밀번호가 그대로 적혀 있습니다. GitHub 등에 올리기 전에 반드시 제외하세요. 이미 올린 적이 있다면 앱 비밀번호를 폐기하고 새로 발급받으세요.

## 🟠 버그

### 8-5. 도서 수정 화면에서 대출가능 값이 선택되지 않음
`modify_book_form.jsp`가 없는 변수 `b_rental_able`을 보고, 두 옵션 모두 `'0'`과 비교합니다.
```jsp
<option value="0" <c:if test="${bookDto.b_rental_able eq 0}">selected</c:if>>UNABLE</option>
<option value="1" <c:if test="${bookDto.b_rental_able eq 1}">selected</c:if>>ABLE</option>
```
참고로 값 0의 표시가 등록 화면은 `UNABLE`, 목록/상세는 `대출중`입니다. 의미를 하나로 정하세요.

### 8-6. 도서 삭제 미구현
`deleteBookConfirm`은 삭제하지 않고, 반환하는 `delete_book_ok.jsp`도 없어 404가 납니다. `BookDao.deleteBook()`(`delete from tbl_book where b_no = ?`), Service 메서드, ok/ng 화면이 필요합니다.

### 8-7. 업로드 코드의 `mkdirs()`
```java
if (!saveFile.exists()) saveFile.mkdirs();   // 파일 이름의 "폴더"를 만듦
```
스프링의 `transferTo`가 빈 폴더를 지우고 저장해 주어 우연히 동작합니다. 올바른 코드:
```java
File dir = new File(uploadDir);
if (!dir.exists()) dir.mkdirs();
```
또 확장자 없는 파일을 올리면 `substring(-1)` 에러가 납니다. `jpg, png`만 허용하는 검사를 넣으세요. 지금은 `.html`도 올릴 수 있어 위험합니다. 10MB를 넘기면 에러 화면이 나옵니다.

### 8-8. 계정 수정의 비밀번호 칸
첫 칸에 `value="******"`가 들어 있습니다. 확인 칸에 `******`를 입력하면 **비밀번호가 실제로 `******`로 바뀝니다.** `value`를 지우세요.

## 🟡 보안 · 품질

| 항목 | 설명 | 개선 |
|---|---|---|
| XSS | `${item.a_m_name}` 등이 그대로 출력됨. 가입 때 `<script>`를 넣으면 최고 관리자 화면에서 실행 | `<c:out value="${item.a_m_name}"/>` |
| GET으로 데이터 변경 | 승인, 삭제가 링크 방식 | POST 사용 |
| 서버 검증 없음 | JS를 끄면 빈 값 전송 가능 | Service에서도 검사 |
| 메일 입력칸 | 비밀번호 찾기의 메일이 `type="text"` | `type="email"` |
| 긴 도서명 | `b_name varchar(30)` 초과 시 등록 실패 | 길이 늘리기 |
| 예외 처리 | `inISBN`만 `try-catch` 없음, 나머지는 출력만 함 | 방식 통일, logger 사용 |
| 검색 결과 없음 | 빈 표만 보임 | `<c:if test="${empty bookDtos}">` 안내 |

## 🟢 정리하면 좋은 것
- 오타: `Confrim` → `Confirm`, `modifyrBook` → `modifyBook`, `EXIT` → `EXIST`, `BOOCK` → `BOOK` (주소 오타는 Controller와 JSP를 **함께** 바꿔야 함)
- `AdminMemberDao`의 반복되는 `mapRow` 4개 → `BookDao`처럼 `BeanPropertyRowMapper` 사용
- `registerBookConfirm`의 로그 문구가 `registerBookForm()`으로 되어 있음
- 사용하지 않는 파일과 주석 코드 삭제
- 회원 쪽처럼 도서 쪽도 인터페이스를 둘지 방식 통일

## 👍 잘한 점
- Controller / Service / DAO 역할 분리가 깔끔합니다.
- 비밀번호를 BCrypt로 암호화합니다.
- 모든 SQL에 `?`를 써서 SQL 인젝션에 안전합니다.
- 생성자 주입과 `final`을 사용합니다.
- 결과 값을 상수로 이름 붙였습니다.
- 공통 화면을 include로 분리했고 이름 규칙(`Form`/`Confirm`, `ok`/`ng`)이 일관됩니다.
- 업로드 파일명을 UUID로 바꿔 충돌을 막았습니다.

---

# 9. 공부 순서 추천

1. `web.xml` → `servlet-context.xml` : 요청이 어디로 가는지
2. 로그인 흐름 하나만 끝까지 따라가기 (4장)
3. 회원가입 (insert) → 목록 (select) → 수정 (update)
4. 도서 등록 (파일 업로드)
5. 연습 과제로 **도서 삭제 직접 구현** → 8장의 심각 항목 수정

실행 주소(Eclipse 설정의 context-root가 `library`): `http://localhost:8080/library/admin`
(포트는 Tomcat 설정에 따라 다를 수 있습니다.)

처음 사용할 때: `super admin` 가입 → 로그인 → 다른 관리자 가입 → 관리자목록에서 승인.
