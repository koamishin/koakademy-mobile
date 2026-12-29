package com.example.myapplication.ui

import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer

/** Offline decoder; the camera's luminance plane is sufficient for QR and 1D barcodes. */
internal class BarcodeFrameDecoder {
    private val reader = MultiFormatReader().apply {
        setHints(mapOf(DecodeHintType.TRY_HARDER to true, DecodeHintType.ALSO_INVERTED to true))
    }

    // CameraX uses a single analysis executor. Copy only Y, respecting crop, row stride and pixel stride.
    fun decode(frame: ImageProxy, onResult: (CameraScanResult?) -> Unit) {
        val result = try {
            val crop = frame.cropRect
            val plane = frame.planes.first()
            val buffer = plane.buffer.duplicate()
            val width = crop.width()
            val height = crop.height()
            val data = ByteArray(width * height)
            for (y in 0 until height) {
                val row = (crop.top + y) * plane.rowStride + crop.left * plane.pixelStride
                for (x in 0 until width) data[y * width + x] = buffer.get(row + x * plane.pixelStride)
            }
            val rotated = rotateLuminance(data, width, height, frame.imageInfo.rotationDegrees)
            decodeLuminance(reader, rotated)
        } catch (_: RuntimeException) {
            null
        } finally {
            frame.close()
        }
        if (result != null) onResult(result)
    }

    fun close() = Unit
}

/** Try the sensor-corrected orientation, then a quarter-turn for vertical 1D barcodes. */
internal fun decodeLuminance(reader: MultiFormatReader, frame: LuminanceFrame): CameraScanResult? {
    fun decode(candidate: LuminanceFrame): CameraScanResult? {
        val source = PlanarYUVLuminanceSource(
            candidate.bytes, candidate.width, candidate.height, 0, 0, candidate.width, candidate.height, false,
        )
        return try {
            val hit = reader.decodeWithState(BinaryBitmap(HybridBinarizer(source)))
            hit.text.trim().takeIf { it.isNotEmpty() }?.let {
                CameraScanResult(rawValue = it, formatLabel = when (hit.barcodeFormat) {
                    BarcodeFormat.QR_CODE -> "QR Code"
                    BarcodeFormat.CODE_128 -> "Code 128"
                    BarcodeFormat.CODE_39 -> "Code 39"
                    BarcodeFormat.CODE_93 -> "Code 93"
                    BarcodeFormat.DATA_MATRIX -> "Data Matrix"
                    BarcodeFormat.EAN_13 -> "EAN-13"
                    BarcodeFormat.EAN_8 -> "EAN-8"
                    BarcodeFormat.UPC_A -> "UPC-A"
                    BarcodeFormat.UPC_E -> "UPC-E"
                    else -> hit.barcodeFormat.name.replace('_', ' ')
                })
            }
        } catch (_: ReaderException) {
            null
        } finally {
            reader.reset()
        }
    }

    return decode(frame) ?: decode(rotateLuminance(frame.bytes, frame.width, frame.height, 90))
}

internal data class LuminanceFrame(val bytes: ByteArray, val width: Int, val height: Int)

internal fun rotateLuminance(data: ByteArray, width: Int, height: Int, degrees: Int): LuminanceFrame {
    if (degrees !in listOf(90, 180, 270)) return LuminanceFrame(data, width, height)
    val newWidth = if (degrees == 180) width else height
    val newHeight = if (degrees == 180) height else width
    val rotated = ByteArray(data.size)
    for (y in 0 until height) {
        for (x in 0 until width) {
            val dest = when (degrees) {
                90 -> x * newWidth + (height - 1 - y)
                180 -> (height - 1 - y) * newWidth + (width - 1 - x)
                else -> (width - 1 - x) * newWidth + y
            }
            rotated[dest] = data[y * width + x]
        }
    }
    return LuminanceFrame(rotated, newWidth, newHeight)
}
