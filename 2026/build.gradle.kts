// build.gradle.kts
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.gradle.jvm.tasks.Jar

plugins {
    kotlin("multiplatform") version "2.5.0"
	kotlin("plugin.serialization") version "2.5.0"
}

repositories {
    // Specify the source to download the main bundle
    // Maven Central is used by default
    mavenCentral()
}

kotlin {
    // macosArm64()    // on macOS
    linuxX64() // on Linux
    // mingwX64()   // on Windows
	jvm {
		mainRun {
				mainClass.set("HelloKt")
		}
	}

    targets.withType<KotlinNativeTarget>().configureEach {
        binaries {
            executable()
        }
    }

	sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-io-core:0.9.3")
			implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
		}
		jvmMain.dependencies {
			implementation("io.ksmt:ksmt-core:0.6.7")
			implementation("io.ksmt:ksmt-z3:0.6.7")
        }
    }
}

/*tasks.withType<Wrapper> {
    gradleVersion = "9.7.0"
    distributionType = Wrapper.DistributionType.BIN
}*/

tasks.register<Jar>("jvmFatJar") {
    archiveFileName.set("aoc.jar")

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes["Main-Class"] = "HelloKt"
    }

    from(kotlin.jvm().compilations["main"].output)

    dependsOn(kotlin.jvm().compilations["main"].compileTaskProvider)

    from(configurations["jvmRuntimeClasspath"].map {
        if (it.isDirectory) it else zipTree(it)
    })
}

tasks.named("build") {
    dependsOn("jvmFatJar")
}
