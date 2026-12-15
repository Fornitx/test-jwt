package crypto

import java.security.BinaryEncodable
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PEMDecoder
import java.security.PEMEncoder
import java.security.spec.ECGenParameterSpec

object KeyUtils {
    fun rsaKeyPair(keysize: Int = 2048): KeyPair {
        return keyPair("RSA") {
            initialize(keysize)
        }
    }

    fun ecKeyPair(): KeyPair {
        return keyPair("EC") {
            initialize(ECGenParameterSpec("secp256r1"))
        }
    }

    fun ed25519KeyPair(): KeyPair {
        return keyPair("Ed25519")
    }

    fun ed448KeyPair(): KeyPair {
        return keyPair("Ed448")
    }

    private fun keyPair(alg: String, init: KeyPairGenerator.() -> Unit = {}): KeyPair {
        val generator = KeyPairGenerator.getInstance(alg)
        generator.init()
        return generator.generateKeyPair()
    }

    fun BinaryEncodable.toPEM(): String {
        val pem = PEMEncoder.of().encodeToString(this)
        println(pem)
        return pem
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : BinaryEncodable> String.fromPEM(): T {
        return PEMDecoder.of().decode(this) as T
    }
}
