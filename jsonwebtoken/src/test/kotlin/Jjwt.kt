import crypto.JwtUtils
import crypto.fromPEM
import crypto.toPEM
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jws
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.SignatureAlgorithm
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.security.PrivateKey
import java.security.PublicKey
import kotlin.test.assertEquals

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class Jjwt {
    @ParameterizedTest
    @ValueSource(strings = ["RS256", "ES256", "EdDSA"])
    fun test(algorithm: String) {
        val keyPair = (Jwts.SIG.get()[algorithm] as SignatureAlgorithm).keyPair().build()
        val jwt = sign(keyPair.private.toPEM())

        val jwtClaims = parse(jwt, keyPair.public.toPEM())

        JwtUtils.printJwt(jwt)
        println(jwtClaims.header)
        println(jwtClaims.payload)
        println(jwtClaims.payload.audience)

        assertEquals(12345, jwtClaims.payload["uuid", Number::class.java])
    }

    private fun sign(privateKeyPem: String): String {
        val privateKey = privateKeyPem.fromPEM<PrivateKey>()

        val jwt = Jwts.builder()
            .claims(JwtUtils.MAP)
            .audience()
            .add("A")
            .add("B")
            .and()
            .signWith(privateKey)
            .compact()
        return jwt
    }

    private fun parse(token: String, publicKeyPem: String): Jws<Claims> {
        val publicKey = publicKeyPem.fromPEM<PublicKey>()
        return Jwts.parser().keyLocator { publicKey }.build().parseSignedClaims(token)
    }
}
