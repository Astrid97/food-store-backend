plugins {
    id("java")
}

// Compila siendo compatible con Java 21
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    compileOnly("org.projectlombok:lombok:1.18.46")
    annotationProcessor("org.projectlombok:lombok:1.18.46")

    //Librerias para Bean Validation
    implementation("org.hibernate.validator:hibernate-validator:9.1.0.Final")
    implementation("org.glassfish.expressly:expressly:6.0.0")

    // --- MÓDULO 8: JPA, HIBERNATE Y H2 ---

    // 1. API estándar de JPA (Jakarta Persistence)
    implementation("jakarta.persistence:jakarta.persistence-api:3.1.0")

    // 2. Hibernate: la implementación concreta de JPA
    implementation("org.hibernate.orm:hibernate-core:6.4.4.Final")

    // 3. H2 como base de datos (usada en modo archivo o memoria)
    runtimeOnly("com.h2database:h2:2.2.224")

    // 4. SLF4J: para que Hibernate pueda mostrar logs (como SQL generado)
    implementation("org.slf4j:slf4j-simple:2.0.13")
}

tasks.test {
    useJUnitPlatform()
}