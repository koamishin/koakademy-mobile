package com.example.myapplication.ui

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.MultiFormatWriter
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class FossBarcodeDecoderTest {
    @Test
    fun rotatesNonSquareFrames() {
        val data = byteArrayOf(1, 2, 3, 4, 5, 6)
        val clockwise = rotateLuminance(data, 3, 2, 90)
        assertEquals(2, clockwise.width)
        assertEquals(3, clockwise.height)
        assertContentEquals(byteArrayOf(4, 1, 5, 2, 6, 3), clockwise.bytes)
        assertContentEquals(byteArrayOf(6, 5, 4, 3, 2, 1), rotateLuminance(data, 3, 2, 180).bytes)
        assertContentEquals(byteArrayOf(3, 6, 2, 5, 1, 4), rotateLuminance(data, 3, 2, 270).bytes)
        assertContentEquals(data, rotateLuminance(data, 3, 2, 0).bytes)
    }

    @Test
    fun decodesSyntheticCampusQrAndIdBarcodeOffline() {
        val samples = listOf(
            BarcodeFormat.QR_CODE to "koakademy://connect?server=https://example.invalid",
            BarcodeFormat.CODE_128 to "2026-00001",
        )
        for ((format, payload) in samples) {
            val matrix = MultiFormatWriter().encode(payload, format, 480, 240)
            val pixels = ByteArray(matrix.width * matrix.height) { index ->
                if (matrix[index % matrix.width, index / matrix.width]) 0 else 255.toByte()
            }
            for (rotation in listOf(0, 90, 180, 270)) {
                val frame = rotateLuminance(pixels, matrix.width, matrix.height, rotation)
                val source = PlanarYUVLuminanceSource(
                    frame.bytes, frame.width, frame.height, 0, 0, frame.width, frame.height, false,
                )
                val result = MultiFormatReader().decode(
                    BinaryBitmap(HybridBinarizer(source)), mapOf(DecodeHintType.TRY_HARDER to true),
                )
                assertEquals(payload, result.text)
                assertEquals(format, result.barcodeFormat)
            }
        }
    }
}
