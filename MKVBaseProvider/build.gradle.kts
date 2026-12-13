version = 1

cloudstream {
    description = "Search content indexed by MKVBase"
    authors = listOf("MKVBase")
    status = 3
    tvTypes = listOf("Others")
    iconUrl = "https://www.google.com/s2/favicons?domain=mkvbase.site&sz=%size%"
    isCrossPlatform = true
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}
