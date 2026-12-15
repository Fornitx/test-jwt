import crypto.JwtUtils
import io.fusionauth.jwt.JWTUtils
import io.fusionauth.jwt.Signer
import io.fusionauth.jwt.Verifier
import io.fusionauth.jwt.domain.JWT
import io.fusionauth.jwt.domain.KeyPair
import io.fusionauth.jwt.ec.ECSigner
import io.fusionauth.jwt.ec.ECVerifier
import io.fusionauth.jwt.ed.EdDSASigner
import io.fusionauth.jwt.ed.EdDSAVerifier
import io.fusionauth.jwt.rsa.RSASigner
import io.fusionauth.jwt.rsa.RSAVerifier
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.Arguments.argumentSet
import org.junit.jupiter.params.provider.MethodSource
import kotlin.test.assertEquals

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FusionAuth {
    fun test(): List<Arguments> = listOf(
        argumentSet(
            "generate2048_RSAKeyPair",
            JWTUtils::generate2048_RSAKeyPair,
            { key: String -> RSASigner.newSHA256Signer(key) },
            { key: ByteArray -> RSAVerifier.newVerifier(key) },
        ),
        argumentSet(
            "generate256_ECKeyPair",
            JWTUtils::generate256_ECKeyPair,
            { key: String -> ECSigner.newSHA256Signer(key) },
            { key: ByteArray -> ECVerifier.newVerifier(key) },
        ),
        argumentSet(
            "generate_ed25519_EdDSAKeyPair",
            JWTUtils::generate_ed25519_EdDSAKeyPair,
            { key: String -> EdDSASigner.newSigner(key) },
            { key: ByteArray -> EdDSAVerifier.newVerifier(key) },
        ),
        argumentSet(
            "generate_ed448_EdDSAKeyPair",
            JWTUtils::generate_ed448_EdDSAKeyPair,
            { key: String -> EdDSASigner.newSigner(key) },
            { key: ByteArray -> EdDSAVerifier.newVerifier(key) },
        ),
    )

    @ParameterizedTest
    @MethodSource
    fun test(
        keyPairGenerator: () -> KeyPair,
        signerGenerator: (String) -> Signer,
        verifierGenerator: (ByteArray) -> Verifier,
    ) {
        val keyPair = keyPairGenerator()
        println(keyPair.privateKey)
        println()
        println(keyPair.publicKey)
        println()

        val signer = signerGenerator(keyPair.privateKey)
        val encodedJWT = sign(signer)

        val verifier = verifierGenerator(keyPair.publicKey.toByteArray())
        parse(encodedJWT, verifier)
    }

    private fun sign(signer: Signer): String {
        val jwt = JWT().setAudience(arrayOf("A", "B"))
        jwt.otherClaims.putAll(JwtUtils.MAP)

        val encodedJWT = JWT.getEncoder().encode(jwt, signer)
        JwtUtils.printJwt(encodedJWT)

        return encodedJWT
    }

    private fun parse(encodedJWT: String, verifier: Verifier) {
        val jwt = JWT.getDecoder().decode(encodedJWT, verifier)
        println()
        println(jwt.header)
        println(jwt)
        println(jwt.audience)
        assertEquals(12345, jwt.getInteger("uuid"))
    }
}
