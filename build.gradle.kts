import org.openapitools.generator.gradle.plugin.tasks.GenerateTask

plugins {
    java
    id("org.springframework.boot") version "3.2.5"
    id("io.spring.dependency-management") version "1.1.4"
    id("org.openapi.generator") version "7.5.0"
}

group = "com.haiilo.checkout"
version = "0.1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("io.swagger.core.v3:swagger-annotations:2.2.22")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.5.0")
    implementation("jakarta.annotation:jakarta.annotation-api:2.1.1")
    implementation("org.openapitools:jackson-databind-nullable:0.2.6")

    runtimeOnly("com.h2database:h2")

    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

val openApiOutputDir = layout.buildDirectory.dir("generated/openapi")

tasks.named<GenerateTask>("openApiGenerate") {
    generatorName.set("spring")
    inputSpec.set("${projectDir}/api/openapi.yaml")
    outputDir.set(openApiOutputDir.get().asFile.absolutePath)
    apiPackage.set("com.haiilo.checkout.api.generated")
    modelPackage.set("com.haiilo.checkout.api.generated.model")
    invokerPackage.set("com.haiilo.checkout.api.generated.invoker")
    generateApiTests.set(false)
    generateModelTests.set(false)
    configOptions.set(mapOf(
        "interfaceOnly" to "true",
        "useTags" to "true",
        "useSpringBoot3" to "true",
        "useBeanValidation" to "true",
        "dateLibrary" to "java8"
    ))
    globalProperties.set(mapOf(
        "apis" to "",
        "apiDocs" to "false",
        "models" to "",
        "modelDocs" to "false"
    ))
}

sourceSets["main"].java.srcDir(openApiOutputDir.map { it.dir("src/main/java") })

tasks.named("compileJava") {
    dependsOn("openApiGenerate")
}
