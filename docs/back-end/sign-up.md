# 회원가입

공통 규칙은 [README.md](README.md)를 참고한다.

## 가입 순서

1. 소셜 로그인을 하면 `SIGNING_UP` 역할의 토큰을 받는다.
2. `POST /signUp`으로 개인정보를 저장한다.
3. 필요하면 `POST /signUp/answers`로 답변을 임시 저장한다.
4. `PUT /signUp`으로 답변을 제출하고 가입을 마친다. 이후 승인을 기다린다.

교수는 `grade` 없이 2번을 요청하면 바로 가입이 끝난다.

## API

| 요청 | 권한 | 가입 기간에만 | 성공 응답 |
| --- | --- | --- | --- |
| `GET /signUp/check` | 로그인 | 아니요 | 200, 가입 완료 여부 |
| `GET /signUp/majorInfo` | 공개 | 아니요 | 200, 전공 목록 |
| `GET /signUp/questionnaires` | 공개 | 아니요 | 200, 가입 질문 목록 |
| `POST /signUp` | SIGNING_UP | 예 | 204, 개인정보 저장 |
| `GET /signUp` | SIGNING_UP | 예 | 200, 저장한 개인정보 |
| `POST /signUp/answers` | SIGNING_UP | 예 | 200, 답변 임시 저장 |
| `GET /signUp/answers` | SIGNING_UP | 예 | 200, 저장한 답변 |
| `PUT /signUp` | SIGNING_UP | 예 | 204, 가입 완료 |
| `GET /signUp/schedule` | 공개 | 아니요 | 200, 가입 일정 |
| `PUT /signUp/schedule` | VICE_CHIEF | 아니요 | 204, 가입 일정 수정 |

`SIGNING_UP` 전용 API는 이미 가입한 회원이 사용할 수 없다. 가입 기간이 아니면 403(S001)을 반환한다.

### 조회 응답

`GET /signUp/check`

```json
{ "check": false }
```

`GET /signUp/majorInfo`

```json
[{ "id": 1, "college": "소프트웨어융합대학", "major": "컴퓨터공학과" }]
```

`GET /signUp/questionnaires`

```json
[{ "id": 1, "question": "지원 동기를 작성해 주세요." }]
```

### 개인정보

`POST /signUp`의 요청과 `GET /signUp`의 응답은 같은 형식이다. 저장하지 않은 항목은 `null`로 조회된다.

```json
{
  "name": "홍길동",
  "major": "컴퓨터공학과",
  "phoneNumber": "010-0000-0000",
  "studentId": "12000000",
  "memberType": "UNDERGRADUATE",
  "grade": 1
}
```

| 필드 | 필수 | 조건 |
| --- | --- | --- |
| `name` | 예 | 최대 49자 |
| `major` | 예 | 최대 49자 |
| `phoneNumber` | 예 | `010-0000-0000` 형식 |
| `studentId` | 예 | 숫자만, 최대 29자 |
| `memberType` | 예 | MemberType |
| `grade` | 교수 외 필수 | 1~5 |

### 답변

`POST /signUp/answers`와 `PUT /signUp`의 요청, `GET /signUp/answers`의 응답은 같은 형식이다.

```json
[{ "questionId": 1, "content": "답변 내용" }]
```

- 모든 질문을 배열에 포함한다. 빠진 질문이 있으면 500을 반환한다.
- 답변은 1~1000자다. 임시 저장할 때 아직 쓰지 않은 답변은 `null`로 보낸다.
- `PUT /signUp`에는 모든 답변을 채워 보낸다.

### 일정

`GET /signUp/schedule`의 응답과 `PUT /signUp/schedule`의 요청은 같은 형식이다.

```json
{
  "generation": 1,
  "signupStartDate": "2026-03-01T00:00:00",
  "signupEndDate": "2026-03-10T00:00:00",
  "interviewStartDate": "2026-03-11T00:00:00",
  "interviewEndDate": "2026-03-12T00:00:00",
  "resultAnnounceDate": "2026-03-15T00:00:00"
}
```

면접 일정은 생략할 수 있지만 시작일과 종료일을 함께 지정해야 한다. 나머지는 필수다.

## 오류

| 상태 | code | 원인 |
| --- | --- | --- |
| 403 | S001 | 회원가입 기간이 아님 |
| 400 | S002 | 모집 마감일이 시작일보다 늦지 않음 |
| 400 | S003 | 면접 종료일이 시작일보다 늦지 않음 |
| 400 | S004 | 면접 시작일과 종료일 중 하나만 지정함 |
| 400 | S005 | 결과 발표일이 모집 마감일 또는 면접 종료일보다 늦지 않음 |
| 400 | S006 | 개인정보를 저장하지 않고 가입을 완료하려 함 |
| 400 | S007 | 답변을 작성하지 않고 가입을 완료하려 함 |
| 400 | S008 | 답변이 1~1000자가 아님 |
