package dev.taiphuong.motif.data.generation.device

private const val BYTES_PER_GB = 1024L * 1024 * 1024

internal class PhoneMemory(private val totalBytes: () -> Long) {
    fun totalGb(): Int = ((totalBytes() + BYTES_PER_GB - 1) / BYTES_PER_GB).toInt()
}
