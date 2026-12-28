# 동아리 활동과 연혁

공통 규칙은 [README.md](README.md)를 참고한다.

## 동아리 활동

`menuId`는 2다. 댓글은 [board.md](board.md#댓글)를 참고한다. 댓글 조회는 공개, 작성은 `DEACTIVATED` 이상이다.

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /club/activities` | 공개 | 200, 글 목록 `페이지` |
| `GET /club/activity/{boardId}` | 공개 | 200, 글 상세 |
| `POST /club/activity` | SECRETARY, EXECUTIVES | 201 |
| `POST /club/activity/{boardId}` | 작성자, VICE_CHIEF | 204, 글 전체 수정 |
| `DELETE /club/activity/{boardId}` | 작성자, VICE_CHIEF | 204 |

목록은 `search`로 작성자 이름, 제목, 내용을 검색한다. 없는 글을 조회하면 404를 반환한다.

목록의 `data` 항목

```json
{
  "id": 1,
  "title": "제목",
  "writerId": 1,
  "writerName": "홍길동",
  "dateCreated": "2026-12-18T18:00:00",
  "dateUpdated": "2026-12-18T18:00:00",
  "thumbnail": {
    "id": "00000000-0000-0000-0000-000000000000",
    "name": "example.png",
    "url": "https://example.com/example.png",
    "size": 1024,
    "type": "image/png"
  }
}
```

`thumbnail`은 첫 번째 이미지 첨부파일이다. 상세 응답에는 `thumbnail` 대신 `content`, `images`, `otherFiles`가 있다.

작성과 수정 요청

```json
{
  "title": "제목",
  "content": "내용",
  "files": ["00000000-0000-0000-0000-000000000000"]
}
```

모두 필수다. `title`은 최대 99자이고 `files`에는 [업로드한 파일](board.md#첨부파일)의 `id`를 하나 이상 넣는다.

## 동아리 연혁

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /club/histories` | 공개 | 200, 연혁 목록 |
| `GET /club/history/{clubHistoryId}` | 공개 | 200, 연혁 한 건 |
| `POST /club/history` | EXECUTIVES | 201 |
| `PUT /club/history/{clubHistoryId}` | EXECUTIVES | 204, 연혁 전체 수정 |
| `DELETE /club/history/{clubHistoryId}` | EXECUTIVES | 204 |

목록은 `dateHistory` 내림차순 배열이다.

```json
{
  "id": 1,
  "title": "제목",
  "content": "내용",
  "writerId": 1,
  "dateHistory": "2026-03-01T00:00:00"
}
```

작성과 수정 요청

```json
{
  "title": "제목",
  "content": "내용",
  "dateHistory": "2026-03-01T00:00:00"
}
```

모두 필수이며 `title`은 최대 99자다. 없는 연혁이면 404를 반환한다.
