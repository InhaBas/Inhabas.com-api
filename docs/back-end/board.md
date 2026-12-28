# 게시판

공통 규칙은 [README.md](README.md)를 참고한다.

## 게시판 종류

| 게시판 | 경로 | menuId | 목록·상세 조회 | 작성 | 댓글 조회 | 댓글 작성 |
| --- | --- | --- | --- | --- | --- | --- |
| 공지사항 | `/board/notice` | 4 | DEACTIVATED | SECRETARY, EXECUTIVES | DEACTIVATED | DEACTIVATED |
| 자료실 | `/board/storage` | 8 | 공개 | BASIC | 공개 | DEACTIVATED |
| 알파 테스터 | `/project/alpha` | 16 | DEACTIVATED | BASIC | DEACTIVATED | DEACTIVATED |
| 베타 테스터 | `/project/beta` | 17 | DEACTIVATED | BASIC | DEACTIVATED | DEACTIVATED |

동아리 활동은 [club.md](club.md), 장학회 게시판은 [scholarship.md](scholarship.md)를 참고한다.

## 게시글

아래 `{board}`는 위 표의 경로다. 예: `GET /board/notice/1`

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET {board}` | 위 표의 조회 권한 | 200, 글 목록 `페이지` |
| `GET {board}/{boardId}` | 위 표의 조회 권한 | 200, 글 상세 |
| `POST {board}` | 위 표의 작성 권한 | 201 |
| `POST {board}/{boardId}` | 작성자, VICE_CHIEF | 204, 글 전체 수정 |
| `DELETE {board}/{boardId}` | 작성자, VICE_CHIEF | 204 |
| `GET /board/count` | 공개 | 200, 일반 게시판별 글 수 |
| `GET /project/count` | 공개 | 200, 프로젝트 게시판별 글 수 |

목록은 최신순이며 `search`로 제목과 내용을 검색한다. 없는 게시판 종류나 글을 조회하면 404를 반환한다.

목록의 `data`, `pinnedData` 항목

```json
{
  "id": 1,
  "title": "제목",
  "writerId": 1,
  "writerName": "홍길동",
  "datePinExpiration": null,
  "dateCreated": "2026-12-18T18:00:00",
  "dateUpdated": "2026-12-18T18:00:00",
  "isPinned": false
}
```

상세 응답에는 위 항목에 다음 필드가 추가된다.

| 필드 | 설명 |
| --- | --- |
| `content` | 글 내용 |
| `images` | 이미지 첨부파일 배열 |
| `otherFiles` | 이미지가 아닌 첨부파일 배열 |

작성과 수정 요청

```json
{
  "title": "제목",
  "content": "내용",
  "files": ["00000000-0000-0000-0000-000000000000"],
  "pinOption": 0
}
```

| 필드 | 필수 | 조건 |
| --- | --- | --- |
| `title` | 예 | 최대 99자 |
| `content` | 예 | 빈 문자열 불가 |
| `files` | 아니요 | [첨부파일 업로드](#첨부파일)로 받은 `id` 배열. 요청자가 업로드한 파일만 연결된다. |
| `pinOption` | 자료실 외 필수 | 0: 고정 안 함, 1: 14일 고정, 2: 계속 고정. 자료실에서는 무시한다. |

수정하면 첨부파일 목록도 `files`로 교체된다. 유지할 파일의 `id`도 함께 보낸다.

`GET /board/count`, `GET /project/count`

```json
[{ "menuId": 4, "priority": 1, "type": "NOTICE", "menuName": "공지사항", "count": 10 }]
```

## 댓글

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /board/{menuId}/{boardId}/comments` | 게시판의 댓글 조회 권한 | 200, 댓글 목록 |
| `POST /board/{menuId}/{boardId}/comment` | 게시판의 댓글 작성 권한 | 201, `Location`은 댓글 목록 주소 |
| `PUT /comment/{commentId}` | 작성자, VICE_CHIEF | 204 |
| `DELETE /comment/{commentId}` | 작성자, VICE_CHIEF | 204 |

알파·베타 테스터, 동아리 활동, 장학회 게시판의 댓글도 `/board/{menuId}/...` 경로를 사용한다.

목록은 작성순이며 답글은 `childrenComment`에 들어 있다.

```json
[
  {
    "id": 1,
    "writer": {
      "id": 1,
      "name": "홍길동",
      "major": "컴퓨터공학과",
      "picture": "https://example.com/profile.png"
    },
    "content": "댓글 내용",
    "isDeleted": false,
    "childrenComment": [],
    "dateUpdated": "2026-12-18T18:00:00"
  }
]
```

삭제한 댓글은 목록에 남고 `isDeleted`가 `true`, `content`가 `삭제된 댓글입니다.`로 바뀐다.

작성 요청

```json
{ "content": "댓글 내용", "parentCommentId": 1 }
```

`parentCommentId`를 생략하면 일반 댓글이 된다. 수정 요청은 `content`만 보낸다. `content`는 필수이며 최대 499자다.

## 첨부파일

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `POST /file/upload/{menuId}` | 해당 메뉴의 글 작성 권한 | 200, [첨부파일 객체](README.md#첨부파일-객체) |

`multipart/form-data`로 `file` 하나를 보낸다. 받은 `id`를 글 작성이나 수정 요청의 `files`에 넣는다.

- 사용할 수 있는 확장자: xlsx, xls, gif, jpeg, jpg, png, bmp, svg, webp, ico, doc, docx, ppt, pptx, hwp, txt, pdf, zip, csv
- 다른 확장자는 500, 크기를 초과한 파일은 413(F003)을 반환한다.
- 업로드한 파일은 `url`을 아는 누구나 열 수 있다.

## 메뉴

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /menu/{menuId}` | 공개 | 200, 메뉴 정보 |

```json
{
  "menuId": 4,
  "priority": 1,
  "name": "공지사항",
  "type": "NOTICE",
  "description": "공지사항 게시판"
}
```

없는 메뉴면 404를 반환한다.
