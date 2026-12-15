package crypto

import java.security.BinaryEncodable
import java.security.PEMDecoder
import java.security.PEMEncoder

fun BinaryEncodable.toPEM(): String {
    val pem = PEMEncoder.of().encodeToString(this)
    println(pem)
    return pem
}

@Suppress("UNCHECKED_CAST")
fun <T : BinaryEncodable> String.fromPEM(): T {
    return PEMDecoder.of().decode(this) as T
}
