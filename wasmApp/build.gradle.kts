import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmWasi("wasmWasi") {
        binaries.executable()
        nodejs()
    }
}

tasks.register<Exec>("runWasm") {
    group = "application"
    description = "Compile the Kotlin/Wasm WASI binary and run it with Wasmtime."

    val optimizeTask = tasks.named("compileProductionExecutableKotlinWasmWasiOptimize")
    dependsOn(optimizeTask)

    // Resolve the .wasm file lazily so Gradle configuration cache stays happy.
    val wasmFile = optimizeTask.map { task ->
        task.outputs.files.asFileTree
            .matching { include("*.wasm") }
            .singleFile
    }

    doFirst {
        commandLine(
            "wasmtime",
            "-W", "gc",
            "-W", "function-references",
            "-W", "exceptions",
            wasmFile.get().absolutePath,
        )
    }
    standardInput = System.`in`
}
