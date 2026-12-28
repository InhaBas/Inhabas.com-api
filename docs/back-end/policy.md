# 정책

공통 규칙은 [README.md](README.md)를 참고한다.

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /policies` | 공개 | 200, 전체 정책 목록 |
| `GET /policy/{policyTermId}` | 공개 | 200, 정책 한 건 |
| `PUT /policy/{policyTermId}` | VICE_CHIEF | 204, 정책 내용 수정 |

`policyTermId`는 1, 2, 3만 있다. 없는 정책이면 404를 반환한다.

조회 응답

```json
{ "id": 1, "policyTypeId": 1, "title": "이용약관", "content": "내용" }
```

수정 요청

```json
{ "content": "내용" }
```
