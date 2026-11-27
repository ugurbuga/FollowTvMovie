package com.ugurbuga.followtvmovie

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform