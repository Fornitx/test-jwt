package crypto

import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec
import java.security.spec.NamedParameterSpec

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

fun mldsa44KeyPair(): KeyPair {
    return keyPair("ML-DSA") {
        initialize(NamedParameterSpec.ML_DSA_44)
    }
}

private fun keyPair(alg: String, init: KeyPairGenerator.() -> Unit = {}): KeyPair {
    val generator = KeyPairGenerator.getInstance(alg)
    generator.init()
    return generator.generateKeyPair()
}
