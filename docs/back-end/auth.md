# 인증

공통 규칙은 [README.md](README.md)를 참고한다.

## 소셜 로그인

| 요청 | 권한 | 설명 |
| --- | --- | --- |
| `GET /login/oauth2/authorization/{provider}` | 공개 | 소셜 로그인 시작 |

`provider`는 `google`, `naver`, `kakao` 중 하나다. API 호출이 아니라 브라우저 페이지 이동으로 요청한다.

| 쿼리 파라미터 | 필수 | 설명 |
| --- | --- | --- |
| `redirect_url` | 아니요 | 로그인 후 돌아갈 주소. 서버에 등록된 주소만 사용할 수 있으며, 생략하면 기본 주소로 이동한다. |

로그인에 성공하면 `redirect_url`에 다음 쿼리 파라미터를 붙여 이동한다.

| 파라미터 | 설명 |
| --- | --- |
| `accessToken` | API 요청에 사용할 토큰 |
| `refreshToken` | access token 재발급에 사용할 토큰 |
| `expiresIn` | access token 유효 시간 |
| `imageUrl` | 소셜 계정 프로필 이미지 |

실패하면 기본 주소에 `error` 파라미터를 붙여 이동한다.

## 토큰 재발급

| 요청 | 권한 | 성공 응답 |
| --- | --- | --- |
| `POST /token/refresh` | 공개 | 200 |

요청

```json
{ "refreshToken": "<refreshToken>" }
```

응답

```json
{
  "grantType": "Bearer",
  "accessToken": "<accessToken>",
  "refreshToken": "",
  "expiresIn": 1800000
}
```

- access token만 새로 발급한다. 응답의 `refreshToken`은 항상 빈 문자열이므로 기존 refresh token을 계속 사용한다.
- `expiresIn`의 단위는 밀리초이며, 예시의 숫자는 실제 설정값과 다를 수 있다.
- refresh token이 유효하지 않거나 만료되면 403(M002), 서버에 저장되지 않은 토큰이면 500을 반환한다. 어느 경우든 다시 로그인해야 한다.
