package com.bugdigger.compose_wasm_wasi_runtime

import kotlin.wasm.WasmImport
import kotlin.wasm.unsafe.UnsafeWasmMemoryApi
import kotlin.wasm.unsafe.withScopedMemoryAllocator

/**
 * Imports the WASI `fd_read` syscall so we can read from stdin (fd 0).
 *
 * We use this instead of the stdlib `readlnOrNull()` because on the current
 * `wasmWasi` target that stdlib function throws an unhandled Wasm exception
 * at runtime (confirmed under both Wasmtime 45 and Node 25 WASI preview1).
 */
@WasmImport("wasi_snapshot_preview1", "fd_read")
private external fun wasiFdRead(fd: Int, iovsPtr: Int, iovsLen: Int, nreadPtr: Int): Int

/**
 * Reads a single byte from stdin via WASI `fd_read`.
 *
 * Returns the byte (0..255) on success, or -1 on EOF / error.
 * Reading one byte at a time is deliberate: it keeps the buffering
 * logic trivial for this demo and avoids having to carry leftover
 * bytes between line reads.
 */
@OptIn(UnsafeWasmMemoryApi::class)
private fun readByteFromStdin(): Int {
    var result = -1
    withScopedMemoryAllocator { allocator ->
        val buffer = allocator.allocate(1)

        // iovec struct: { buf: i32, buf_len: i32 }
        val iovec = allocator.allocate(8)
        (iovec + 0).storeInt(buffer.address.toInt())
        (iovec + 4).storeInt(1)

        val nreadPtr = allocator.allocate(4)
        val errno = wasiFdRead(0, iovec.address.toInt(), 1, nreadPtr.address.toInt())

        if (errno == 0 && nreadPtr.loadInt() > 0) {
            result = buffer.loadByte().toInt() and 0xFF
        }
    }
    return result
}

private fun readLineFromStdin(): String? {
    val sb = StringBuilder()
    while (true) {
        val b = readByteFromStdin()
        if (b == -1) return if (sb.isEmpty()) null else sb.toString()
        if (b == '\n'.code) {
            // Strip trailing \r for Windows CRLF line endings
            if (sb.isNotEmpty() && sb.last() == '\r') sb.deleteAt(sb.length - 1)
            return sb.toString()
        }
        sb.append(b.toChar())
    }
}

fun main() {
    while (true) {
        val line = readLineFromStdin() ?: break
        println("Wasm received: $line")
    }
}
