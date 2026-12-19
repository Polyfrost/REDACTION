plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    oneconfig()
    modJson {
        onlyOn("fabric") {
            depends("fabric-screen-api-v1")
        }
    }
}

// 1.8.9 has its own mixins under versions/1.8.9-ornithe/src
if (sc.current.project.endsWith("-ornithe")) {
    sourceSets.main {
        java.exclude("org/polyfrost/redaction/mixin/client/*.java", "org/polyfrost/redaction/mixin/client/accessor/*.java")
    }
}
