import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.DecodedJWT
import com.auth0.jwt.interfaces.ECDSAKeyProvider
import com.auth0.jwt.interfaces.RSAKeyProvider
import crypto.JwtUtils
import crypto.ecKeyPair
import crypto.fromPEM
import crypto.rsaKeyPair
import crypto.toPEM
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import java.security.KeyPair
import java.security.interfaces.ECPrivateKey
import java.security.interfaces.ECPublicKey
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import kotlin.test.assertEquals

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class Auth0 {
    fun test(): List<Algorithm> = listOf(
        Algorithm.RSA256(MyRSAKeyProvider(rsaKeyPair())),
        Algorithm.ECDSA256(MyECDSAKeyProvider(ecKeyPair())),
    )

    @ParameterizedTest
    @MethodSource
    fun test(algorithm: Algorithm) {
        val jwt = sign(algorithm)
        val token = parse(jwt, algorithm)
        println()
        println(token.algorithm)
        println(token.claims)
        println(token.audience)
        assertEquals(12345, token.getClaim("uuid").asInt())
    }

    private fun sign(algorithm: Algorithm): String {
        val jwt = JWT.create()
            .withPayload(JwtUtils.MAP)
            .withAudience("A", "B")
            .sign(algorithm)

        JwtUtils.printJwt(jwt)
        return jwt
    }

    private fun parse(jwt: String, algorithm: Algorithm): DecodedJWT = JWT.require(algorithm).build().verify(jwt)

    class MyRSAKeyProvider(
        private val privateKeyPem: String,
        private val publicKeyPem: String,
    ) : RSAKeyProvider {
        constructor(keyPair: KeyPair) : this(keyPair.private.toPEM(), keyPair.public.toPEM())

        override fun getPrivateKey(): RSAPrivateKey {
            return privateKeyPem.fromPEM()
        }

        override fun getPublicKeyById(keyId: String?): RSAPublicKey {
            return publicKeyPem.fromPEM()
        }

        override fun getPrivateKeyId(): String? = null
    }

    class MyECDSAKeyProvider(
        private val privateKeyPem: String,
        private val publicKeyPem: String,
    ) : ECDSAKeyProvider {
        constructor(keyPair: KeyPair) : this(keyPair.private.toPEM(), keyPair.public.toPEM())

        override fun getPrivateKey(): ECPrivateKey {
            return privateKeyPem.fromPEM()
        }

        override fun getPublicKeyById(keyId: String?): ECPublicKey {
            return publicKeyPem.fromPEM()
        }

        override fun getPrivateKeyId(): String? = null
    }
}
