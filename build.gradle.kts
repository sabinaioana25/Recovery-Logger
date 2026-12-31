plugins {
  //trick: for the same plugin versions in all sub-modules
  alias(libs.plugins.androidApplication).apply(false)
  alias(libs.plugins.androidMultiplatformLibrary).apply(false)
  alias(libs.plugins.kotlinMultiplatform).apply(false)
  alias(libs.plugins.jetbrainsCompose).apply(false)
  alias(libs.plugins.composeCompiler).apply(false)
  alias(libs.plugins.sqlDelight).apply(false)
  alias(libs.plugins.hilt).apply(false)
  alias(libs.plugins.ksp).apply(false)
  alias(libs.plugins.googleServices).apply(false)
}
