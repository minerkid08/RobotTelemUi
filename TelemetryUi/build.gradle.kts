plugins {
	id("java-library")
	alias(libs.plugins.jetbrains.kotlin.jvm)
}
java {
	sourceCompatibility = JavaVersion.VERSION_11
	targetCompatibility = JavaVersion.VERSION_11
}
kotlin {
	compilerOptions {
		jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
	}
}

tasks.register<Jar>("testJar") {
	// Ensure test classes are compiled before packaging
	dependsOn(tasks.named("testClasses"))

	// Set the naming scheme for the archive
	archiveClassifier.set("tests")

	// Grab the compiled classes from your local unit test source set
	from(project.layout.buildDirectory.dir("classes/kotlin/main"))
	from(project.layout.buildDirectory.dir("classes/kotlin/test"))
	from(project.layout.buildDirectory.dir("classes/java/test"))
}