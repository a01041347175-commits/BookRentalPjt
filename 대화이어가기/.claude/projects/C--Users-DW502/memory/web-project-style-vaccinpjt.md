---
name: web-project-style-vaccinpjt
description: "새 웹 프로젝트는 VaccinPjt(학습한 JSP/Servlet MVC) 스타일을 그대로 따르고, 배우지 않은 기술은 추가하지 않음"
metadata:
  node_type: memory
  type: feedback
  originSessionId: 3f7d2b2b-312f-4c08-b964-c72d80232257
  modified: 2026-11-28T11:52:02.397Z
---

사용자는 Eclipse + Tomcat11 + MySQL(DBeaver)로 JSP/Servlet 웹 프로젝트를 학습 중. 기준 프로젝트: C:\Users\CMuser\Desktop\pjh_web\web\pjt\VaccinPjt

**Why:** 사용자가 배운 범위가 VaccinPjt까지이므로, 배우지 않은 기술(Spring, MyBatis, 커넥션풀, Lombok, Maven, Ajax/fetch, try-with-resources 등)을 쓰지 말라고 요청함 (2026-11-28).

**How to apply:**
- 구조: com.office.DatabaseInfo(interface 상수) / com.office.<도메인>/ {X}Controller(@WebServlet("*.확장자"), switch(command), generateView), {X}Service(final Dao 생성자 주입, request 파라미터 처리, setAttribute), {X}Dao(implements DatabaseInfo, 1~8단계 JDBC 주석 패턴, finally close), {X}Dto(snake_case 필드=DB 컬럼, 기본/전체/insert용 생성자, getter/setter)
- 뷰: webapp/view/<도메인>/*.jsp, view/include/{title,header,nav,footer}.jsp, view/include/js/<도메인>.jsp(화살표 함수 유효성검사 후 form.submit()), res/css/include/*.css, res/css/<도메인>/<도메인>.css
- JSTL c:choose/c:if/c:forEach, EL, sessionScope 로그인 체크, POST 시 setCharacterEncoding("UTF-8")
- 패키지/파일/변수/클래스명을 VaccinPjt와 최대한 비슷하게. DB 쿼리는 사용자가 따로 제공.

두 번째 학습 프로젝트: C:\Users\CMuser\Desktop\pjh_web\web\pjt\diaryServicePjt (db_diary, *.mem / *.dir)
- 추가로 배운 것: 인터페이스 기반 설계(IMemberDao/IMemberService, MemberDaoForMySQL·MemberDaoForOracle, MemberServiceForDW + @Override), Dao 안에 DRIVER/URL 상수 직접 선언, camelCase 컬럼(memId, diaryWord), session.removeAttribute로 로그아웃, 세션값을 String.valueOf(session.getAttribute(..))로 꺼냄, 조인 결과를 하나의 Dto에 평탄화(DiaryDto에 mem* 필드), 스크립틀릿 for문 출력(<% %>, <%= %>), JS는 function 선언식, res/css/common.css, res/sql/db.sql, <article class="article_wrap">, basic_input_button
- dashboardPjt(2026-11-28 결정): 설계서 C:\Users\CMuser\Desktop\PJT 서류\dashboardPjt_doc.xlsx 의 기능 범위는 유지, 기술은 배운 범위로. 유지=8테이블, 단일·복합 unique, date/time, JSTL, DatabaseInfo. 대체=평문 비밀번호, CSRF/AuthUtil/PasswordUtil 없음, FK/CASCADE 없이 Dao에서 순서대로 delete, insert...select 대신 select 확인 후 insert, CSS Grid 대신 float, 로그아웃 GET 링크
- DashboardPjt 생성 위치: C:\Users\CMuser\Desktop\pjh_web\web\pjt\DashboardPjt (Eclipse 워크스페이스 = pjt 폴더, Tomcat 11 = pjh_web\web\download\apache-tomcat-11.0.27). PRG 대신 forward("/dashboard.dash")로 처리, 메시지는 request "message" 속성
- 어떤 스타일을 쓸지(VaccinPjt vs diary) 애매하면 사용자에게 확인

## DashboardPjt 학습 가이드 (노션용 md)
- 위치: `Desktop\PJT 서류\DashboardPjt_따라하기\` — 00~12(기본), `쉽게_따라하기\`(비유 포함 00~13), `팀으로_따라하기\`(3인 분담 00~10), `가장_쉽게_따라하기\`(비유 없이 왜/어떻게 동작 설명, 00~16)
- 코드 블록은 scratchpad의 GuideBuilder(<<FILE/METHOD/CASE>> 지시문)로 실제 프로젝트 코드에서 채움. 사용자는 초보자용 상세 설명을 선호.
- `가장_쉽게_따라하기v2\`(00~19, 2026-11-30): 사용자 피드백 반영 — 작업 단계에서 직접 칠 코드를 STEP마다 전부 보여주기, 완성본 한 번에 X → 개발자처럼 파일을 오가며(JSP→JS→Controller case→🔴 Ctrl+1→Service→Dao→↩️) 작성, 파일 안에서도 틀→끝줄→가운데 순서, DB 문서에 SQL 전부 노출, 문서 끝마다 "그 시점 정답" + 18 정답 모음 + 19 한눈에 보기. 사용자는 이 방식(실제 개발 순서 재현)을 원함.
- GuideBuilder v2 지시문 추가: LINES(줄 범위), UPTO(메서드를 표시글자 줄까지), PARTIAL(keep=/cases=/drop=/sub=/noctor=1 로 중간 단계 파일). 중간 단계 Java는 eclipse plugins의 jakarta.servlet-api_6.1.0.jar로 단계별 컴파일 검증함.
- `팀으로_따라하기v2\`(00~15, 2026-11-30): 팀 가이드도 v2 방식(STEP별 코드·파일 오가기·문서별 정답)으로 자체 완결. 공동 01~07(프로젝트·DB·공통·가입·로그인·06 팀 뼈대·정보수정/탈퇴) → 08 zip → 09 1번 메모 / 10 2번 일기 / 11 3번 할일+예약(STEP R*) → 12 합치기 → 13 규칙 → 14 팀 버전 정답(구역 주석 포함) → 15 한눈에. 스크립트: scratchpad guide/mkteam.sh, renum.pl, hdr.pl, secrep.pl, fixstep.pl, rep/*. 빌더에 `LINES!`/`METHOD!`(펜스 없이) 추가.
- 2026-11-30: 가이드 도구를 임시 폴더에서 `Desktop\PJT 서류\DashboardPjt_따라하기\_가이드도구\` 로 옮김(이제 여기가 원본). 핵심 정리 `PJT 서류\DashboardPjt_따라하기\CLAUDE.md`. 다른 PC 이전용 묶음 `Desktop\대화이어가기\`(대화기록·기억·도구·프로젝트 + 옮기는_방법.md).
- **Mini_Project (2026-11-30 시작, 팀 프로젝트)**: 대시보드 X → 기능별 페이지 + nextPage(forward) 방식(VaccinPjt·diaryServicePjt 스타일, _form/_confirm/_ok/_ng). 5서비스: member(MAIL·PHONE 선택, PW 4자↑, 재인증 후 수정·탈퇴), memo(목록·작성·상세·수정·삭제), todo(00-00-00 yy-MM-dd 날짜검색, 기본 오늘, 체크 빨간줄, 저장날짜 목록), oneLineDiary(diaryServicePjt 동일 diaryWord + 수정·삭제), hairshopReservation(헤어샵4·디자이너 3명씩 → 날짜 검색 → 시간 10~18시 페이지 → 나의 예약 목록 '예약 완료', 수정·삭제). DB db_mini_project 7테이블(tbl_todo 단일, str_to_date/date_format '%y-%m-%d', time_format '%H:%i'). 문서: `Desktop\PJT 서류\Mini_Project_Doc\` (Mini_Project_db.sql, Mini_Project_doc.xlsx 19시트 팀 표준 양식, _문서도구\XlsxMaker+mini_spec.txt 로 재생성). ID 체계 REQ-001~029, FUN-001~032, SCR-01~28, SQL-01~34, URL-01~39, TC-001~045.
- **MiniPjt 정답지 완성 (2026-11-30)**: `C:\Users\CMuser\Desktop\pjh_web\web\pjt\MiniPjt` (Eclipse 메타는 DashboardPjt 복사, Java17·Tomcat11·Web6.1, Import 필요). 팀 4명: member 공동, 나머지 1인 1서비스, **사용자는 todoList 담당**. 팀원 구현이 정답지와 달라도 동작하면 업데이트 받아 방향 수정할 예정. JSTL/EL, 서비스별 css·js 파일 분리(view/include/js/서비스.jsp, res/css/서비스/서비스.css)로 파일 주인 구분 쉬움. 검증: scratchpad 별도 Tomcat(8091)+임시 DB db_mini_check 로 curl E2E 66개 통과(Git Bash curl 한글은 직접 %인코딩 필요, mysql CLI 는 --default-character-set=utf8mb4). countReservation 에 reservationNo != ? 추가(문서 SQL-29·CHG-009 반영).
- **miniPjt_따라하기v1 (2026-12-01)**: `Desktop\PJT 서류\miniPjt_따라하기\miniPjt_따라하기v1\` 00~18 (v2 방식, 혼자 하기, 학습 프로젝트명 MiniStudy, 정답지 MiniPjt). 템플릿 `_가이드도구\tplM1`, 빌드 root = MiniPjt. 순서: 01~04 기초(MiniPjt 예시로 수정, 03 에 날짜함수 3-9 추가) · 05 코딩순서 · 06 프로젝트 · 07 DB · 08 공통 · 09 가입 · 10 로그인 · 11 메모 · 12 할일(사용자 담당, 가장 상세) · 13 일기 · 14 예약 · 15 수정탈퇴 · 16 점검 · 17 정답모음 · 18 한눈에. 서비스 문서는 default 가 목록이라 목록 화면부터(안 그러면 자기 자신 forward 무한반복).
- **miniPjt 팀으로_따라하기v1 (2026-12-01)**: `PJT 서류\miniPjt_따라하기\팀으로_따라하기v1\` 00~11. 실제 팀 4명·3일·**Git(GitHub main, 내 파일만 add)** 사용(사용자가 Git 쓰기로 함 → Git 설명 OK). 사용자 = 공동파일(DatabaseInfo·include·title/nav css·db.sql·web.xml·lib·index) + member + todoList, 팀원 A memo / B diary / C reservation. 팀 Eclipse 이름 MiniTeam. 1일차 member 기준 버전(signinedMemberId·message·/signin_form.mem·Controller 틀·nav 메뉴 4개 주소 고정) → 팀원 pull. 탈퇴는 3일차. 코드 STEP 은 miniPjt_따라하기v1 문서 참조. 템플릿 _가이드도구\tplMT1.
- **2026-12-01 대비책 (실제 상황 변경 아님, 사용자는 가능 여부만 물었음)**: 팀원 코드가 정답지와 달라질 경우를 대비해 미리 만든 것. 확정 = 사용자 todoList. → **todo 모듈** 재설계: `PJT 서류\miniPjt_따라하기\todo_모듈\` (TodoTeamInfo interface 에 SESSION_LOGIN_ID·SIGNIN_PAGE·SIGNIN_MESSAGE, 조각 todo_head/top/bottom.jsp 만 팀 include, todo_js 는 view/todo, todo.css 에 todo_text·todo_button·todo_message, todo.sql 분리, TodoDao implements 팀 DB interface). 연결 지점 6곳만 수정. 가이드 `팀으로_따라하기v2\` 00~08 (템플릿 _가이드도구\tplMT2, root=todo_모듈). 정답지 MiniPjt 자체는 안 바꿈 (todo_date_list.jsp 링크 문구 "작성 페이지로 돌아가기" 는 사용자가 수정함).
