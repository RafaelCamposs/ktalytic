package internal.request

enum class ParserState {
    INITIALIZED,
    HEADERS,
    BODY,
    DONE,
    ERROR
}