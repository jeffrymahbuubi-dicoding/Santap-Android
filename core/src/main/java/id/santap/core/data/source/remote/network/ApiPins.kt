package id.santap.core.data.source.remote.network

import okhttp3.CertificatePinner

/**
 * Public-key pins (SHA-256 of the SubjectPublicKeyInfo) for the API host: the leaf, its intermediate and its root
 * certificate, plus a second Amazon root as a spare. Several pins are alternatives, so a renewed leaf still passes
 * through the intermediate or root pin.
 */
object ApiPins {
    const val HOST = "restaurant-api.dicoding.dev"

    val PINS: List<String> = listOf(
        "sha256/ExTY4bYLXRHw/XKmvVETLqzbx9tQO2gkzL8rmKxMOx4=",
        "sha256/Qn2rVbyC3wQTe4rKJB9XU1WaCtwtBNpusM7f5eHjj9M=",
        "sha256/NqvDJlas/GRcYbcWE8S/IceH9cq77kg0jVhZeAPXq8k=",
        "sha256/++MBgDH5WGvL9Bcn5Be30cRcL0f5O+NyoXuWtQdX1aI="
    )

    fun certificatePinner(): CertificatePinner {
        val builder = CertificatePinner.Builder()
        PINS.forEach { builder.add(HOST, it) }
        return builder.build()
    }
}
