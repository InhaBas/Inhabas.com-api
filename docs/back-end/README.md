# API 명세서

| 문서 | 내용 |
| --- | --- |
| [auth.md](auth.md) | 소셜 로그인, 토큰 재발급 |
| [sign-up.md](sign-up.md) | 회원가입, 회원가입 일정 |
| [member.md](member.md) | 회원 관리, 회장 연락처, 명예의 전당 |
| [my-info.md](my-info.md) | 내 정보, 이름 변경 요청, 내가 쓴 글, 탈퇴 |
| [board.md](board.md) | 공지사항, 자료실, 알파·베타 테스터, 댓글, 첨부파일, 메뉴 |
| [club.md](club.md) | 동아리 활동, 동아리 연혁 |
| [scholarship.md](scholarship.md) | 장학회 게시판, 장학회 연혁 |
| [budget.md](budget.md) | 예산 지원 신청, 회계 내역 |
| [policy.md](policy.md) | 약관·정책 |
| [calendar.md](calendar.md) | 행사 캘린더 |

API를 추가하거나 변경하면 해당 문서도 같은 PR에서 수정한다.

## 기본 규칙

- 기본 경로는 `/api`다. 문서의 `GET /events`는 실제로 `GET /api/events`다.
- 파일 업로드를 제외한 요청과 응답 본문은 JSON이다.
- 날짜와 시각은 `yyyy-MM-dd'T'HH:mm:ss` 형식이다. 예: `2026-12-18T18:00:00`
- 201 응답은 따로 적지 않으면 본문이 없고 `Location` 헤더로 새 리소스의 주소를 알려준다.
- 204 응답은 본문이 없다.

## 인증과 권한

로그인이 필요한 API는 `Authorization: Bearer <accessToken>` 헤더를 보낸다. 상위 역할은 화살표로 이어진 하위 역할의 권한을 모두 가진다.

```
ADMIN → CHIEF → VICE_CHIEF ─┬→ EXECUTIVES ─┬→ BASIC → DEACTIVATED → NOT_APPROVED → ANONYMOUS
                            └→ SECRETARY  ─┘

SIGNING_UP → ANONYMOUS
```

| 역할 | 의미 |
| --- | --- |
| ADMIN | 사이트 관리자 |
| CHIEF | 회장 |
| VICE_CHIEF | 부회장 |
| EXECUTIVES | 회장단 |
| SECRETARY | 총무 |
| BASIC | 활동 회원 |
| DEACTIVATED | 비활동 회원 |
| NOT_APPROVED | 가입 후 승인 대기 중인 회원 |
| SIGNING_UP | 소셜 로그인 후 가입 절차를 마치지 않은 회원 |
| ANONYMOUS | 비로그인 |

문서의 권한 표기는 다음과 같다.

- **공개**: 로그인 없이 사용할 수 있다.
- **로그인**: 역할과 관계없이 토큰이 필요하다.
- **역할 이름**: 해당 역할과 그 상위 역할이 사용할 수 있다. `EXECUTIVES`와 `SECRETARY`는 서로를 포함하지 않는다.
- **작성자**: 글이나 댓글을 쓴 본인이 사용할 수 있다.

## 페이지네이션

`페이지`로 표시한 목록 API는 `page`(0부터 시작, 기본값 0)와 `size`(기본값 10)를 쿼리 파라미터로 받는다.

```json
{
  "pageInfo": {
    "pageNumber": 0,
    "pageSize": 10,
    "totalPages": 3,
    "totalElements": 27
  },
  "data": []
}
```

공지사항과 알파·베타 테스터 게시판 목록에는 고정 글 목록인 `pinnedData`가 추가된다. 고정 글은 `data`에도 포함된다.

## 오류 응답

```json
{
  "status": 400,
  "code": "G003",
  "message": "입력값이 없거나, 타입이 유효하지 않습니다."
}
```

| 상태 | code | 의미 |
| --- | --- | --- |
| 400 | G003 | 입력값이 없거나 형식이 잘못됨 |
| 400 | S002 ~ S005 | 회원가입 일정 오류 ([sign-up.md](sign-up.md)) |
| 400 | S006 ~ S008 | 회원가입 정보 오류 ([sign-up.md](sign-up.md)) |
| 401 | A005 | 유효하지 않은 토큰 |
| 401 | A006 | 만료된 토큰 |
| 403 | M002 | 권한 없음. 로그인이 필요한 API를 토큰 없이 호출한 경우도 포함 |
| 403 | S001 | 회원가입 기간이 아님 |
| 404 | G004 | 데이터가 없음 |
| 413 | F003 | 파일 크기 초과 |

위 표에 없는 업무 규칙 오류는 500으로 응답하며 본문이 위 형식과 다를 수 있다. 각 문서에서 500으로 표시한 경우가 여기에 해당한다.

## 기타

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /prod/profiles` | 공개 | 200, 실행 중인 서버의 프로파일 이름(문자열) |

## 공통 값

| 이름 | 값 |
| --- | --- |
| MemberType | `UNDERGRADUATE`(학부생), `BACHELOR`(대학원생), `GRADUATED`(졸업생), `PROFESSOR`(교수), `OTHER`(기타) |
| RequestStatus | `PENDING`(승인 대기), `APPROVED`(승인), `REJECTED`(거절), `COMPLETED`(처리 완료) |

### 첨부파일 객체

응답의 `images`, `otherFiles`, `receipts`, `thumbnail`은 다음 형식을 사용한다. 확장자가 jpg, jpeg, png, gif, bmp, webp이면 이미지로 분류한다.

```json
{
  "id": "00000000-0000-0000-0000-000000000000",
  "name": "example.png",
  "url": "https://example.com/example.png",
  "size": 1024,
  "type": "image/png"
}
```
