# 예산

공통 규칙은 [README.md](README.md)를 참고한다. 영수증은 [첨부파일 업로드](board.md#첨부파일)로 먼저 올린 뒤 `id`를 `files`에 넣는다.

## 예산 지원 신청

`menuId`는 14다.

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /budget/applications` | DEACTIVATED | 200, 신청 목록 `페이지` |
| `GET /budget/application/{applicationId}` | DEACTIVATED | 200, 신청 상세 |
| `POST /budget/application` | DEACTIVATED | 201 |
| `POST /budget/application/{applicationId}` | 작성자 | 204, 신청 전체 수정 |
| `DELETE /budget/application/{applicationId}` | 작성자, SECRETARY | 204 |
| `PUT /budget/application/{applicationId}/status` | SECRETARY | 204, 상태 변경 |

목록은 최신순이다. `status`에 RequestStatus를 지정하면 해당 상태만 조회한다.

목록의 `data` 항목

```json
{
  "id": 1,
  "title": "제목",
  "applicantId": 1,
  "applicantStudentId": "12000000",
  "applicantName": "홍길동",
  "dateCreated": "2026-12-18T18:00:00",
  "status": "PENDING"
}
```

상세 응답

```json
{
  "id": 1,
  "dateUsed": "2026-12-17T18:00:00",
  "dateCreated": "2026-12-18T18:00:00",
  "dateUpdated": "2026-12-18T18:00:00",
  "title": "제목",
  "details": "사용 내용",
  "outcome": 10000,
  "account": "은행 000-000-000000",
  "applicantId": 1,
  "applicantStudentId": "12000000",
  "applicantName": "홍길동",
  "memberIdInCharge": null,
  "memberStudentIdInCharge": null,
  "memberNameInCharge": null,
  "status": "PENDING",
  "rejectReason": null,
  "receipts": []
}
```

`receipts`에는 이미지 파일만 나온다.

작성과 수정 요청

```json
{
  "title": "제목",
  "details": "사용 내용",
  "dateUsed": "2026-12-17T18:00:00",
  "outcome": 10000,
  "account": "은행 000-000-000000",
  "files": ["00000000-0000-0000-0000-000000000000"]
}
```

| 필드 | 필수 | 조건 |
| --- | --- | --- |
| `title` | 예 | 최대 99자 |
| `details` | 예 | 최대 299자 |
| `dateUsed` | 예 | 과거 시각 |
| `outcome` | 예 | 0 이상 |
| `account` | 예 | 최대 99자 |
| `files` | 예 | 하나 이상 |

### 상태 변경

```json
{ "status": "REJECTED", "rejectReason": "거절 사유" }
```

```
PENDING ─┬→ APPROVED → COMPLETED
         └→ REJECTED
```

- `rejectReason`은 거절할 때 필수이며 최대 199자다.
- `COMPLETED`로 변경하면 회계 내역에 출금 내역이 자동으로 추가된다.
- 순서에 맞지 않는 상태 변경과, `PENDING`이 아닌 신청의 수정·삭제는 500을 반환한다.

## 회계 내역

`menuId`는 15다.

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `GET /budget/histories/years` | DEACTIVATED | 200, 내역이 있는 연도 배열 |
| `GET /budget/histories` | DEACTIVATED | 200, 내역 목록과 잔액 |
| `GET /budget/history/{historyId}` | DEACTIVATED | 200, 내역 상세 |
| `POST /budget/history` | SECRETARY | 201 |
| `POST /budget/history/{historyId}` | SECRETARY | 204, 내역 전체 수정 |
| `DELETE /budget/history/{historyId}` | 작성자이면서 SECRETARY | 204 |

`GET /budget/histories`는 `page`, `size`와 `year`를 받는다. `year`를 생략하면 전체 기간을 조회한다. 목록은 사용일 내림차순이며, 다른 목록과 달리 페이지 정보가 `page` 안에 있다.

```json
{
  "page": {
    "pageInfo": { "pageNumber": 0, "pageSize": 10, "totalPages": 1, "totalElements": 1 },
    "data": [
      {
        "id": 1,
        "dateUsed": "2026-12-17T18:00:00",
        "dateCreated": "2026-12-18T18:00:00",
        "dateUpdated": "2026-12-18T18:00:00",
        "title": "제목",
        "income": 0,
        "outcome": 10000,
        "memberStudentIdReceived": "12000000",
        "memberNameReceived": "홍길동",
        "memberIdInCharge": 2,
        "memberStudentIdInCharge": "12000001",
        "memberNameInCharge": "김총무"
      }
    ]
  },
  "balance": 100000
}
```

상세 응답

```json
{
  "id": 1,
  "dateUsed": "2026-12-17T18:00:00",
  "dateCreated": "2026-12-18T18:00:00",
  "dateUpdated": "2026-12-18T18:00:00",
  "title": "제목",
  "details": "사용 내용",
  "income": 0,
  "outcome": 10000,
  "account": null,
  "memberIdReceived": 1,
  "memberStudentIdReceived": "12000000",
  "memberNameReceived": "홍길동",
  "memberStudentIdInCharge": "12000001",
  "memberNameInCharge": "김총무",
  "receipts": []
}
```

작성과 수정 요청

```json
{
  "dateUsed": "2026-12-17T18:00:00",
  "title": "제목",
  "details": "사용 내용",
  "income": 0,
  "outcome": 10000,
  "memberIdReceived": 1,
  "memberStudentIdReceived": "12000000",
  "memberNameReceived": "홍길동",
  "files": ["00000000-0000-0000-0000-000000000000"]
}
```

- `title`(최대 99자), `details`(최대 299자), `dateUsed`(과거 시각), `files`(하나 이상)는 필수다.
- 입금은 `income`만 0보다 크게, `outcome`은 0으로 보내고 `member...Received`를 모두 생략한다.
- 출금은 `outcome`만 0보다 크게, `income`은 0으로 보내고 `member...Received`를 모두 채운다.
- 입금이나 출금 조건에 맞지 않으면 400, 받는 회원의 ID·학번·이름이 일치하지 않으면 500을 반환한다.
