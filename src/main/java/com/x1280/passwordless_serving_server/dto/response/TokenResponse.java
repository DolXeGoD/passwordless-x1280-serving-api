package com.x1280.passwordless_serving_server.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TokenResponse {
    private String token;

    // X1280 1.1.6부터 응답에 포함됨. 현재는 빈 문자열로 내려오며, 복호화는 기존처럼 서버 키를 IV로 사용한다.
    private String iv;
}
