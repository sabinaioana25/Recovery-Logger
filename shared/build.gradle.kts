plugins {
  alias(libs.plugins.kotlinMultiplatform)
  alias(libs.plugins.androidMultiplatformLibrary)
  alias(libs.plugins.jetbrainsCompose)
  alias(libs.plugins.composeCompiler)
  alias(libs.plugins.sqlDelight)
}

kotlin {
  jvmToolchain(17)

  android {
    namespace = "com.example.recoverylogger.shared"
    compileSdk {
      version = release(37) {
        minorApiLevel = 1
      }
    }
    minSdk = 24

    withHostTest {}
  }

  compilerOptions {
    optIn.add("kotlin.uuid.ExperimentalUuidApi")
  }

  sourceSets {
    commonMain.dependencies {
      implementation(libs.cmp.foundation)
      implementation(libs.cmp.material3)
      implementation(libs.cmp.runtime)
      implementation(libs.cmp.ui)
      implementation(libs.kotlinx.coroutines.core)
      implementation(libs.kotlinx.datetime)
      implementation(libs.sql.runtime)
    }

    androidMain.dependencies {
      implementation(libs.sql.android.driver)
    }

    commonTest.dependencies {
      implementation(libs.kotlin.test)
      implementation(libs.kotlinx.coroutines.test)
    }
  }
}

tasks.withType<Test>().configureEach {
  useJUnitPlatform()
}

sqldelight {
  databases {
    create("AppDatabase") {
      packageName.set("com.example.recoverylogger.db")
    }
  }
}
