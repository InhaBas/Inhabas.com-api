# 내 정보

공통 규칙은 [README.md](README.md)를 참고한다.

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /myInfo` | 로그인 | 200, 내 정보 |
| `DELETE /myInfo` | 로그인 | 204, 회원 탈퇴 |
| `PUT /myInfo/detail` | 로그인 | 204, 학과·학년·전화번호·유형 수정 |
| `PUT /myInfo/intro` | 로그인 | 204, 자기소개 수정 |
| `POST /myInfo/picture` | 로그인 | 204, 프로필 사진 수정 |
| `PUT /myInfo/name` | 로그인 | 204, 이름 변경 요청 |
| `GET /myInfo/myRequests` | 로그인 | 200, 내가 보낸 이름 변경 요청 `페이지` |
| `GET /myInfo/requests` | VICE_CHIEF | 200, 전체 이름 변경 요청 `페이지` |
| `PUT /myInfo/request` | VICE_CHIEF | 204, 이름 변경 요청 처리 |
| `GET /myInfo/boards` | 로그인 | 200, 내가 쓴 게시글 `페이지` |
| `GET /myInfo/comments` | 로그인 | 200, 내가 쓴 댓글 `페이지` |
| `GET /myInfo/supports` | 로그인 | 200, 내 예산 지원 신청 `페이지` |

## 조회와 수정

`GET /myInfo`

```json
{
  "name": "홍길동",
  "studentId": "12000000",
  "major": "컴퓨터공학과",
  "grade": 1,
  "email": "user@example.com",
  "phoneNumber": "010-0000-0000",
  "picture": "https://example.com/profile.png",
  "role": "BASIC",
  "type": "UNDERGRADUATE",
  "isHOF": false,
  "introduce": "자기소개"
}
```

`PUT /myInfo/detail`은 보낸 항목만 수정한다.

```json
{
  "major": "컴퓨터공학과",
  "grade": 2,
  "phoneNumber": "010-0000-0000",
  "type": "UNDERGRADUATE"
}
```

`major`는 최대 49자, `grade`는 0~5, `phoneNumber`는 `010-0000-0000` 형식이다.

`PUT /myInfo/intro`

```json
{ "introduce": "자기소개", "isHOF": false }
```

`introduce`는 최대 299자이며 생략하면 기존 자기소개가 지워진다. `isHOF`는 명예의 전당 공개 여부이며 생략하면 유지된다.

`POST /myInfo/picture`는 `multipart/form-data`로 `picture` 파일을 보낸다. 생략하면 기본 이미지로 바뀐다. gif, jpeg, jpg, png, bmp, svg, webp, ico만 사용할 수 있으며 다른 확장자는 500을 반환한다.

## 이름 변경 요청

`PUT /myInfo/name`으로 요청하고, 승인되면 이름이 바뀐다. 이름은 최대 49자다.

```json
{ "name": "김길동" }
```

`GET /myInfo/myRequests`, `GET /myInfo/requests`의 `data` 항목

```json
{
  "id": 1,
  "studentId": "12000000",
  "major": "컴퓨터공학과",
  "role": "BASIC",
  "type": null,
  "beforeName": "홍길동",
  "afterName": "김길동",
  "dateRequested": "2026-12-18T18:00:00",
  "status": "PENDING",
  "rejectReason": null
}
```

`type`은 현재 항상 `null`이다.

`PUT /myInfo/request`

```json
{ "id": 1, "status": "fail", "rejectReason": "거절 사유" }
```

`status`는 `pass`(승인) 또는 `fail`(거절)이다. `rejectReason`은 거절할 때만 저장된다. 없는 요청이면 404를 반환한다.

## 내가 쓴 글

모두 최신순이다. 예산 지원 신청과 회계 내역은 `GET /myInfo/boards`에 나오지 않는다.

`GET /myInfo/boards`의 `data` 항목

```json
{
  "id": 1,
  "menuId": 8,
  "menuType": "STORAGE",
  "menuName": "자료실",
  "title": "제목",
  "dateCreated": "2026-12-18T18:00:00"
}
```

`GET /myInfo/comments`의 `data` 항목

```json
{
  "id": 1,
  "menuId": 4,
  "menuType": "NOTICE",
  "menuName": "공지사항",
  "content": "댓글 내용",
  "isDeleted": false,
  "dateCreated": "2026-12-18T18:00:00"
}
```

`GET /myInfo/supports`의 `data` 항목

```json
{
  "id": 1,
  "status": "PENDING",
  "title": "제목",
  "dateCreated": "2026-12-18T18:00:00",
  "dateChecked": null,
  "dateDeposited": null
}
```

`dateChecked`는 승인 또는 거절한 시각, `dateDeposited`는 처리를 완료한 시각이다.
