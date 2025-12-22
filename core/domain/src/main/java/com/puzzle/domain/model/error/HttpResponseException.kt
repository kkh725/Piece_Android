package com.puzzle.domain.model.error

data class HttpResponseException(
    val status: HttpResponseStatus,
    val errorCode: PieceErrorCode,
    val msg: String? = null,
    override val cause: Throwable? = null,
) : Exception(msg, cause)

enum class HttpResponseStatus(val code: Int, val msg: String) {
    Ok(200, "Ok"),
    Created(201, "Created"),
    Accepted(202, "Accepted"),
    NotAuthoritative(203, "Not Authoritative"),
    NoContent(204, "No Content"),
    Reset(205, "Reset"),
    Partial(206, "Partial"),
    MultChoice(300, "Mult Choice"),
    MovedPerm(301, "Moved Perm"),
    MovedTemp(302, "Moved Temp"),
    SeeOther(303, "See Other"),
    NotModified(304, "Not Modified"),
    UseProxy(305, "Use Proxy"),
    BadRequest(400, "Bad Request"),
    Unauthorized(401, "Unauthorized"),
    PaymentRequired(402, "Payment Required"),
    Forbidden(403, "Forbidden"),
    NotFound(404, "Not Found"),
    BadMethod(405, "Bad Method"),
    NotAcceptable(406, "Not Acceptable"),
    ProxyAuth(407, "Proxy Auth"),
    ClientTimeout(408, "Client Timeout"),
    Conflict(409, "Conflict"),
    Gone(410, "Gone"),
    LengthRequired(411, "Length Required"),
    PreconFailed(412, "Precon Failed"),
    EntityTooLarge(413, "Entity Too Large"),
    ReqTooLong(414, "Req Too Long"),
    UnsupportedType(415, "Unsupported Type"),
    UnProcessableEntity(422, "Unprocessable Entity"),
    ReqTooMany(429, "Req Too Many"),
    InternalError(500, "Internal Error"),
    NotImplemented(501, "Not Implemented"),
    BadGateway(502, "Bad Gateway"),
    Unavailable(503, "Unavailable"),
    GatewayTimeout(504, "Gateway Timeout"),
    Version(505, "Version"),
    UnknownError(520, "Unknown Error"),
    Unknown(-1, "Unknown"),
    ;

    companion object {
        fun create(code: Int): HttpResponseStatus {
            return entries.firstOrNull { it.code == code } ?: Unknown
        }
    }

    override fun toString(): String {
        return "$code $msg"
    }
}

enum class PieceErrorCode(val msg: String) {
    // AuthErrorCode
    OAUTH_ERROR("OAuth 오류"),
    ACCESS_DENIED("접근 권한이 없습니다."),
    OAUTH_ID_NOT_FOUND("OAuth ID를 찾을 수 없습니다."),
    ID_TOKEN_NOT_FOUND("ID 토큰을 찾을 수 없습니다."),
    EXPIRED_TOKEN("토큰이 만료되었습니다."),
    INVALID_TOKEN_CATEGORY("토큰의 카테고리가 액세스 토큰이 아닙니다."),
    PERMANENTLY_BANNED("영구 정지당한 유저입니다"),

    // BlockContactErrorCode
    BLOCK_SYNC_TIME_NOT_FOUND("연락처 차단 동기화 시간 정보가 존재하지 않습니다."),

    // CommonErrorCode
    INVALID_PARAMETER("Invalid parameter included"),
    UNAUTHORIZED("Authentication required"),
    FORBIDDEN("You do not have permission to access this resource"),
    RESOURCE_NOT_FOUND("Resource not found"),
    INTERNAL_SERVER_ERROR("Internal server error"),

    // MatchErrorCode
    NOTFOUND_MATCH("찾을 수 없는 매칭입니다."),
    MATCH_NOT_ACCEPTED("매칭이 수락되지 않았습니다."),
    INVALID_MATCH_ACCESS("잘못된 매칭 접근입니다."),

    // NotificationErrorCode
    FCM_SEND_ERROR("FCM 전송에 실패했습니다."),
    FCM_INIT_ERROR("FCM 초기화에 실패했습니다"),
    FCM_TOKEN_NOT_FOUND("FCM 토큰이 존재하지 않습니다"),

    NOTIFICATION_CLIENT_NOT_FOUND("알림 클라이언트를 찾을 수 없습니다."),
    NOTIFICATION_NOT_FOUND("존재하지 않는 알림 ID입니다."),
    NOT_OWNED_NOTIFICATION("자신의 알림이 아닙니다."),

    // ProfileErrorCode
    INACTIVE_PROFILE("비활성화 프로필입니다."),
    NOTFOUND_PROFILE("존재하지 않는 프로필입니다."),
    INVALID_PROFILE_IMAGE_TYPE("지원되지 않는 파일 형식입니다. (허용된 타입: JPEG, PNG, WEBP)"),

    // PurchaseErrorCode
    NOT_ENOUGH_USER_FOR_INSTANT_MATCH("즉시매칭에 필요한 유저가 부족합니다"),
    NO_FREE_MATCH_TODAY("오늘의 무료 즉시 매칭을 사용했습니다."),
    NOT_ENOUGH_PUZZLE("퍼즐이 부족합니다."),
    ALREADY_PURCHASED_IMAGE("이미 구매한 이미지입니다."),
    ALREADY_PURCHASED_CONTACT("이미 구매한 연락처입니다."),
    ALREADY_VIEWED_MATCH_INFO("이미 구매한 정보입니다."),
    ALREADY_ACCEPTED_MATCH_INFO("이미 수락한 매치입니다."),
    IMAGE_NOT_PURCHASED("이미지 조회 권한이 없습니다."),
    CONTACT_NOT_PURCHASED("연락처 조회 권한이 없습니다."),

    // ProfileValueTalkErrorCode
    NOTFOUND_PROFILE_VALUE_TALK("존재하지 않는 프로필 가치관 톡입니다."),

    // SecurityErrorCode
    MISSING_ACCESS_TOKEN("Access token is missing."),
    INVALID_ACCESS_TOKEN("Invalid access token."),
    EXPIRED_ACCESS_TOKEN("Access token has expired."),
    MISSING_REFRESH_TOKEN("Refresh token is missing."),
    INVALID_REFRESH_TOKEN("Invalid refresh token."),
    EXPIRED_REFRESH_TOKEN("Refresh token has expired."),

    INVALID_AUTHORIZATION_HEADER("Authorization header is invalid."),
    UNSUPPORTED_TOKEN("Unsupported token format."),
    INVALID_JWT_SIGNATURE("Invalid JWT signature."),
    ROLE_NOT_ALLOWED("User does not have the required role to access this resource."),

    // SettingErrorCode
    NOT_FOUND_SETTING("설정 정보가 존재하지 않습니다."),

    // SmsAuthErrorCode
    CODE_NOT_EXIST("code not exist"),
    CODE_NOT_CORRECT("code not correct"),

    // TermErrorCode
    INACTIVE_TERM("접근이 금지된 약관입니다."),
    NOTFOUND_TERM("유효하지 않은 약관입니다."),
    NOT_REQUIRED_TERM("모든 필수 약관을 동의해야합니다."),

    // UserErrorCode
    INACTIVE_USER("User is inactive"),
    NOTFOUND_USER("User not found"),
    INVALID_OAUTH_PROVIDER("유저의 OauthProvider가 올바르지 않습니다"),

    // InAppPayment
    VERIFICATION_FAILED("영수증 검증에 실패했습니다."),
    RECEIPT_ALREADY_USED("이미 사용된 영수증입니다."),

    DUPLICATE_PAYMENT("이미 처리된 결제입니다."),
    PAYMENT_ALREADY_COMPLETED("이미 완료된 결제입니다."),


    // Unknown
    UNKNOWN("알 수 없는 오류입니다.");

    companion object {
        fun create(value: String?): PieceErrorCode {
            return entries.firstOrNull { it.name == value } ?: UNKNOWN
        }
    }
}
