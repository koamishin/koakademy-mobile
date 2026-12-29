package com.example.myapplication.ui

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

/** Standard distributions retain the existing ML Kit barcode decoder. */
internal class BarcodeFrameDecoder {
    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS).build(),
    )

    @OptIn(ExperimentalGetImage::class)
    fun decode(frame: ImageProxy, onResult: (CameraScanResult?) -> Unit) {
        val media = frame.image
        if (media == null) {
            frame.close()
            return
        }
        val task = try {
            scanner.process(InputImage.fromMediaImage(media, frame.imageInfo.rotationDegrees))
        } catch (_: Exception) {
            frame.close()
            return
        }
        task.addOnSuccessListener { barcodes ->
            val hit = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
            val raw = hit?.rawValue?.trim()
            if (hit != null && !raw.isNullOrEmpty()) {
                onResult(CameraScanResult(rawValue = raw, formatLabel = barcodeFormatLabel(hit.format)))
            }
        }.addOnCompleteListener { frame.close() }
    }

    fun close() = scanner.close()
}

internal fun barcodeFormatLabel(format: Int): String = when (format) {
    Barcode.FORMAT_QR_CODE -> "QR Code"
    Barcode.FORMAT_CODE_128 -> "Code 128"
    Barcode.FORMAT_CODE_39 -> "Code 39"
    Barcode.FORMAT_CODE_93 -> "Code 93"
    Barcode.FORMAT_CODABAR -> "Codabar"
    Barcode.FORMAT_EAN_13 -> "EAN-13"
    Barcode.FORMAT_EAN_8 -> "EAN-8"
    Barcode.FORMAT_UPC_A -> "UPC-A"
    Barcode.FORMAT_UPC_E -> "UPC-E"
    Barcode.FORMAT_ITF -> "ITF"
    Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
    Barcode.FORMAT_PDF417 -> "PDF417"
    Barcode.FORMAT_AZTEC -> "Aztec"
    else -> "Barcode"
}
