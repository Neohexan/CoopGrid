package com.example.coopgrid.data.di
import com.example.coopgrid.BuildConfig

object NetworkConstants {
    // 1. Agar local test kar rahe hain toh false, Cloudflare domain ke liye TRUE
    private const val IS_TUNNEL = true

    // 2. IP aur Tunnel Domains
    val LOCAL_HOST: String
        get() = BuildConfig.LOCAL_HOST

    val TUNNEL_DOMAIN: String
        get() = BuildConfig.TUNNEL_DOMAIN

    val PORT: String
        get() = if (IS_TUNNEL) "" else BuildConfig.LOCAL_PORT

    // 4. Schemes (const hatakar sirf val)
    private val HTTP_SCHEME = if (IS_TUNNEL) "https" else "http"
    private val WS_SCHEME = if (IS_TUNNEL) "wss" else "ws"

    private val HOST = if (IS_TUNNEL) TUNNEL_DOMAIN else LOCAL_HOST
    private val AUTHORITY = if (PORT.isEmpty()) HOST else "$HOST:$PORT"

    /** Base HTTP URL for Retrofit (End me '/' zaroori hai Retrofit ke liye) */
    val BASE_URL = "$HTTP_SCHEME://$AUTHORITY/"

    /** Base WebSocket URL (End me '/' MAT rakhiye taaki path easily append ho sake) */
    val BASE_WS_URL = "$WS_SCHEME://$AUTHORITY"

    const val TIMEOUT_SECONDS = 30L

    /** WebSocket Full Connection Route */
    fun getTerminalWsUrl(sessionToken: String): String {
        return "${BASE_WS_URL}ws/v1/terminal?token=$sessionToken"
    }
}