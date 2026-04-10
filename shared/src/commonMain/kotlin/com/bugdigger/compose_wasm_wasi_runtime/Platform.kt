package com.bugdigger.compose_wasm_wasi_runtime

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform