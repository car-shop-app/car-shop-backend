//package com.packt.CarDatabase.domain;
//
//public record AuthResponse(
//        String accessToken,
//        String refreshToken
//) {
//}
package com.packt.CarDatabase.domain;

/**
 * The refresh token is NOT in here: it is only ever sent as an httpOnly cookie.
 */
public record AuthResponse(
        String accessToken,
        UserInfo user
) {
}
