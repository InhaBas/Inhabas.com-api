# 회원 관리

공통 규칙은 [README.md](README.md)를 참고한다.

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /members/unapproved` | SECRETARY, EXECUTIVES | 200, 승인 대기 회원 `페이지` |
| `PUT /members/unapproved` | SECRETARY, EXECUTIVES | 204, 가입 승인 또는 거절 |
| `GET /members/{memberId}/application` | SECRETARY, EXECUTIVES | 200, 가입 지원서 |
| `GET /members/notGraduated` | SECRETARY, EXECUTIVES | 200, 졸업생을 제외한 회원 `페이지` |
| `GET /members/graduated` | SECRETARY, EXECUTIVES | 200, 졸업생 `페이지` |
| `GET /members/notGraduated/all` | SECRETARY, EXECUTIVES | 200, 졸업생을 포함한 전체 회원 `페이지` |
| `PUT /members/approved/role` | SECRETARY | 204, 역할 변경 |
| `PUT /members/approved/type` | VICE_CHIEF | 204, 회원 유형 변경 |
| `GET /members/executive` | 공개 | 200, 운영진 목록 |
| `GET /members/hof` | DEACTIVATED | 200, 명예의 전당 |
| `GET /member/chief` | 공개 | 200, 회장 연락처 |

`페이지` API는 `search`를 받는다. 숫자면 학번, 그 외에는 이름으로 검색한다. 승인 대기 회원은 목록에 나오는 `NOT_APPROVED` 회원을 뜻하며, 나머지 회원 목록에는 `DEACTIVATED` 이상만 나온다.

## 조회 응답

`GET /members/unapproved`의 `data` 항목

```json
{
  "name": "홍길동",
  "memberId": 1,
  "studentId": "12000000",
  "phoneNumber": "010-0000-0000",
  "email": "user@example.com",
  "type": "UNDERGRADUATE",
  "grade": 1,
  "major": "컴퓨터공학과"
}
```

`GET /members/notGraduated`, `GET /members/graduated`의 `data` 항목

```json
{
  "name": "홍길동",
  "memberId": 1,
  "studentId": "12000000",
  "phoneNumber": "010-0000-0000",
  "memberType": "UNDERGRADUATE",
  "role": "BASIC",
  "generation": 1,
  "major": "컴퓨터공학과"
}
```

위 두 응답의 `phoneNumber`는 요청자의 역할이 `SECRETARY`, `VICE_CHIEF`, `CHIEF`가 아니면 가려진다.

`GET /members/notGraduated/all`의 `data` 항목

```json
{
  "id": 1,
  "name": "홍길동",
  "studentId": "12000000",
  "memberType": "UNDERGRADUATE",
  "generation": 1,
  "major": "컴퓨터공학과"
}
```

`GET /members/{memberId}/application`

```json
{
  "memberId": 1,
  "studentId": "12000000",
  "name": "홍길동",
  "grade": 1,
  "major": "컴퓨터공학과",
  "email": "user@example.com",
  "phoneNumber": "010-0000-0000",
  "dateJoined": "2026-03-01T00:00:00",
  "answers": [
    { "questionId": 1, "question": "지원 동기를 작성해 주세요.", "answer": "답변 내용" }
  ]
}
```

`GET /members/executive`는 `SECRETARY` 이상인 회원을 배열로 반환한다.

```json
[
  {
    "name": "홍길동",
    "memberId": 1,
    "studentId": "12000000",
    "role": "CHIEF",
    "generation": 1,
    "major": "컴퓨터공학과",
    "picture": "https://example.com/profile.png"
  }
]
```

`GET /members/hof`

```json
[
  {
    "name": "홍길동",
    "memberId": 1,
    "studentId": "12000000",
    "generation": 1,
    "major": "컴퓨터공학과",
    "picture": "https://example.com/profile.png",
    "intro": "자기소개",
    "email": "user@example.com",
    "phoneNumber": "010-0000-0000"
  }
]
```

`GET /member/chief`

```json
{ "name": "홍길동", "phoneNumber": "010-0000-0000", "email": "user@example.com" }
```

## 가입 승인과 거절

`PUT /members/unapproved`

```json
{ "memberIdList": [1, 2], "state": "pass" }
```

- `state`는 `pass`(승인) 또는 `fail`(거절)이다.
- 승인하면 `BASIC` 역할이 된다. 거절하면 회원 정보와 답변이 삭제된다.
- 처리 결과를 메일로 발송한다.
- 승인 대기 상태가 아닌 회원이 섞여 있으면 400을 반환한다.

## 역할 변경

`PUT /members/approved/role`

```json
{ "memberIdList": [1, 2], "role": "BASIC" }
```

- `CHIEF`, `VICE_CHIEF`는 `DEACTIVATED` 이상의 모든 역할을 지정할 수 있다.
- 그 외 요청자는 `BASIC`과 `DEACTIVATED` 회원을 두 역할 사이에서만 변경할 수 있다.
- 범위를 벗어나면 400을 반환한다.

## 회원 유형 변경

`PUT /members/approved/type`

```json
{ "memberIdList": [1, 2], "type": "GRADUATED" }
```

`type`은 MemberType이다. `DEACTIVATED` 이상이 아닌 회원이 섞여 있으면 400을 반환한다.
