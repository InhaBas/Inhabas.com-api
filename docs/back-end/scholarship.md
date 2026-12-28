# 장학회

공통 규칙은 [README.md](README.md)를 참고한다.

## 게시판

| 게시판 | boardType | menuId | 댓글 조회 | 댓글 작성 |
| --- | --- | --- | --- | --- |
| 장학회 | `scholarship` | 22 | ADMIN | ADMIN |
| 후원 내용 | `sponsor` | 20 | 공개 | BASIC |
| 사용 내역 | `usage` | 21 | 공개 | BASIC |

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /scholarship/{boardType}` | 공개 | 200, 글 목록 `페이지` |
| `GET /scholarship/{boardType}/{boardId}` | 공개 | 200, 글 상세 |
| `POST /scholarship/{boardType}` | SECRETARY, EXECUTIVES | 201 |
| `POST /scholarship/{boardType}/{boardId}` | 작성자, VICE_CHIEF | 204, 글 전체 수정 |
| `DELETE /scholarship/{boardType}/{boardId}` | 작성자, VICE_CHIEF | 204 |

목록은 최신순이며 `search`로 제목과 내용을 검색한다. 없는 `boardType`이나 글을 조회하면 404를 반환한다. 댓글은 [board.md](board.md#댓글)를 참고한다.

목록의 `data` 항목

```json
{
  "id": 1,
  "title": "제목",
  "writerId": 1,
  "writerName": "홍길동",
  "dateCreated": "2026-12-18T18:00:00",
  "dateUpdated": "2026-12-18T18:00:00"
}
```

상세 응답에는 `content`, `dateHistory`, `images`, `otherFiles`가 추가된다.

작성과 수정 요청

```json
{
  "title": "제목",
  "content": "내용",
  "dateHistory": "2026-03-01T00:00:00",
  "files": ["00000000-0000-0000-0000-000000000000"]
}
```

`files`를 제외하고 모두 필수다. `title`은 최대 99자이고 `dateHistory`는 과거 시각이어야 한다. `files`에는 [업로드한 파일](board.md#첨부파일)의 `id`를 넣는다.

## 연혁

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /scholarship/histories` | 공개 | 200, 연도별 연혁 |
| `POST /scholarship/history` | SECRETARY | 201 |
| `PUT /scholarship/history/{scholarshipHistoryId}` | SECRETARY | 204, 연혁 전체 수정 |
| `DELETE /scholarship/history/{scholarshipHistoryId}` | SECRETARY | 204 |

조회 응답

```json
[
  {
    "year": 2026,
    "data": [{ "id": 1, "title": "제목", "dateHistory": "2026-03-01T00:00:00" }]
  }
]
```

작성과 수정 요청

```json
{ "title": "제목", "dateHistory": "2026-03-01T00:00:00" }
```

모두 필수다. `title`은 최대 99자이고 `dateHistory`는 과거 시각이어야 한다. 없는 연혁이면 404를 반환한다.
