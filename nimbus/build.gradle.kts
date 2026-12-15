dependencies {
    implementation(project(":shared"))
    implementation("com.nimbusds:nimbus-jose-jwt:10.11.1")
    runtimeOnly("com.google.crypto.tink:tink:1.23.0")
}
