plugins {
    kotlin("jvm") version "2.4.21"
}

kotlin {
    jvmToolchain(25)
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    wrapper {
        gradleVersion = "9.9.3"
    }
}
