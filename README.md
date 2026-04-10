# Kotlin/Wasm WASI Runtime

A Kotlin/Wasm CLI program targeting the WASI (WebAssembly System Interface) environment.
It reads lines from stdin and echoes each one back with a `Wasm received:` prefix.

## Prerequisites

- [Wasmtime](https://wasmtime.dev/) installed and available on PATH

## Run

```shell
./gradlew runWasm
```

On Windows:

```shell
.\gradlew.bat runWasm
```

Type lines into stdin. Each line is echoed back prefixed with `Wasm received:`.
Press `Ctrl+D` (Unix) or `Ctrl+Z` then `Enter` (Windows) to exit.
