package com.puzzle.data.image

enum class UriScheme(val scheme: String) {
    CONTENT("content://"),
    FILE("file://"),
    HTTP("http://"),
    HTTPS("https://");

    companion object {
        fun isLocalUri(uri: String): Boolean {
            return uri.startsWith(UriScheme.CONTENT.scheme) ||
                    uri.startsWith(UriScheme.FILE.scheme)
        }
    }
}
