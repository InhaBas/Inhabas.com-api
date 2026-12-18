# 행사 캘린더

두 조회 API는 로그인 없이 사용할 수 있다. DB 스키마를 직접 관리하는 경우 [테이블 생성 SQL](calendar.sql)을 적용한다. 행사 시각은 한국 현지 시각으로 저장한다.

| 요청 | 결과 |
| --- | --- |
| `GET /events` | 한국 시간 기준 이번 달 |
| `GET /events?month=2026-12` | 2026년 12월 전체 |
| `GET /events?requestDay=2026-12-18` | 해당 날짜가 속한 12월 전체 |
| `GET /events/42` | 행사 42의 일시, 장소, 안내 |

월과 날짜를 동시에 지정하거나 유효하지 않은 날짜를 보내면 400을 반환한다. 목록은 시작 시각, ID 오름차순이며 행사가 없으면 빈 배열을 반환한다. 없는 행사 ID를 조회하면 404를 반환한다.

## 행사 관리

총무(`SECRETARY`), 일반 회장단(`EXECUTIVES`), 부회장(`VICE_CHIEF`), 회장(`CHIEF`), 관리자(`ADMIN`)는 모든 행사를 관리할 수 있다. 요청 헤더에 `Authorization: Bearer <accessToken>`을 포함한다.

| 요청 | 성공 응답 |
| --- | --- |
| `POST /events` | 201, 생성된 행사 ID(숫자) |
| `PUT /events/42` | 204, 행사 전체 수정 |
| `DELETE /events/42` | 204, 행사 삭제 |

등록과 수정은 같은 JSON 본문을 사용한다. 행사명(공백 제외 필수, 최대 255자), 일시, 카테고리는 필수다. 장소(최대 255자)와 안내(최대 4000자)는 수정 시 생략하면 기존 값이 지워진다. 색상은 카테고리에 따라 자동 결정된다.

```json
{
  "name": "알고리즘 스터디",
  "startsAt": "2026-12-18T18:00:00",
  "location": "동아리방",
  "category": "STUDY",
  "description": "노트북을 지참해 주세요."
}
```

입력값이 잘못되면 400, 비로그인 또는 권한 부족은 403, 수정·삭제 대상이 없으면 404를 반환한다.

## 월별 응답 예시

```json
[
  {
    "id": 42,
    "name": "알고리즘 스터디",
    "startsAt": "2026-12-18T18:00:00",
    "location": "동아리방",
    "category": "STUDY",
    "color": "#2563EB"
  }
]
```

| 분류 | category | color |
| --- | --- | --- |
| 스터디 | STUDY | #2563EB |
| 파이썬 강의 | PYTHON_LECTURE | #15803D |
| 학술적 행사 | ACADEMIC | #7E22CE |
| 친목 행사 | SOCIAL | #C2410C |
| 알파/베타 테스터 | ALPHA_BETA_TESTER | #BE185D |
| 기타 | OTHER | #475569 |

## 상세 응답 예시

```json
{
  "startsAt": "2026-12-18T18:00:00",
  "location": "동아리방",
  "description": "노트북을 지참해 주세요."
}
```
