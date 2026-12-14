
package at.fhjoanneum.passwordmanager

/**
 * Stores the test flag in separate parts.
 * The flag is assembled when the application runs.
 */
object TestFlag {

    private const val PART_ONE = "NMD26{"
    private const val PART_TWO = "biometric_keystore_"
    private const val PART_THREE = "cryptoobject_2026}"

    /**
     * Returns the complete test flag.
     */
    fun getFlag(): String {
        return PART_ONE + PART_TWO + PART_THREE
    }
}
