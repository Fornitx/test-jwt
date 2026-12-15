import crypto.JwtUtils
import crypto.KeyUtils.fromPEM
import crypto.KeyUtils.toPEM
import crypto.setupLogback
import org.jose4j.jwk.EcJwkGenerator
import org.jose4j.jwk.OctetKeyPairJsonWebKey
import org.jose4j.jwk.OkpJwkGenerator
import org.jose4j.jwk.PublicJsonWebKey
import org.jose4j.jwk.RsaJwkGenerator
import org.jose4j.jws.AlgorithmIdentifiers
import org.jose4j.jws.JsonWebSignature
import org.jose4j.jwt.JwtClaims
import org.jose4j.jwt.consumer.JwtConsumerBuilder
import org.jose4j.keys.EllipticCurves
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.Arguments.arguments
import org.junit.jupiter.params.provider.MethodSource
import kotlin.test.assertEquals

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class Jose4j {
    fun test(): List<Arguments> {
        return listOf(
            arguments(
                RsaJwkGenerator.generateJwk(2048),
                AlgorithmIdentifiers.RSA_USING_SHA256,
            ),
            arguments(
                EcJwkGenerator.generateJwk(EllipticCurves.P256),
                AlgorithmIdentifiers.ECDSA_USING_P256_CURVE_AND_SHA256,
            ),
            arguments(
                OkpJwkGenerator.generateJwk(OctetKeyPairJsonWebKey.SUBTYPE_ED25519),
                AlgorithmIdentifiers.EDDSA,
            ),
            arguments(
                OkpJwkGenerator.generateJwk(OctetKeyPairJsonWebKey.SUBTYPE_ED448),
                AlgorithmIdentifiers.EDDSA,
            ),
        )
    }

    @BeforeAll
    fun setup() {
        setupLogback()
    }

    @ParameterizedTest
    @MethodSource
    fun test(jsonWebKey: PublicJsonWebKey, jwtAlgorithm: String) {
        val privatePem = jsonWebKey.privateKey.toPEM()
        val publicPem = jsonWebKey.publicKey.toPEM()

        val jwt = sign(privatePem, jwtAlgorithm)
        val jwtClaims = parse(publicPem, jwt)

        println(jwtClaims)
        println(jwtClaims.audience)
        assertEquals(12345, jwtClaims.getClaimValue("uuid", Number::class.java).toInt())
    }

    private fun sign(pem: String, jwtAlgorithm: String): String {
        val claims = JwtClaims.parse(JwtUtils.JSON)
        claims.setAudience("A", "B")

        val jws = JsonWebSignature()
        jws.payload = claims.toJson()
        jws.key = pem.fromPEM()
        jws.algorithmHeaderValue = jwtAlgorithm

        val jwt = jws.compactSerialization
        JwtUtils.printJwt(jwt)

        return jwt
    }

    private fun parse(pem: String, jwt: String): JwtClaims {
        val jwtConsumer = JwtConsumerBuilder()
            .setVerificationKeyResolver { _, _ ->
                pem.fromPEM()
            }
            .setSkipDefaultAudienceValidation()
            .build()

        return jwtConsumer.processToClaims(jwt)
    }
}
