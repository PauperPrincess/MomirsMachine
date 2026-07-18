package com.momirvig.manaprint

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.UUID

/** Direct RFCOMM client for Canon IVY 2, ported from github.com/dtgreene/ivy2. BIG THANKS */
class Ivy2Printer(private val device: BluetoothDevice) {
    companion object {
        private val SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
        private const val START_SESSION = 0
        private const val GET_STATUS = 257
        private const val GET_SETTING = 259
        private const val PRINT_READY = 769
        private const val CHUNK_SIZE = 990
    }

    @SuppressLint("MissingPermission")
    fun print(source: Bitmap, progress: (String) -> Unit) {
        val socket = device.createInsecureRfcommSocketToServiceRecord(SPP_UUID)
        try {
            progress("Connecting directly to ${device.name ?: device.address}…")
            socket.connect()
            val input = socket.inputStream
            val output = socket.outputStream
            val session = request(output, input, message(START_SESSION, first = true))
            val battery = (((session.getOrElse(9) { 0 }.toInt() and 255) shl 8) or (session.getOrElse(10) { 0 }.toInt() and 255)) and 0x3f
            if (battery < 5) throw IOException("Printer battery is $battery%; charge it to at least 5%.")
            progress("Checking paper and printer state…")
            val status = request(output, input, message(GET_STATUS))
            val flags = ((status.getOrElse(12) { 0 }.toInt() and 255) shl 8) or (status.getOrElse(13) { 0 }.toInt() and 255)
            when {
                flags and 1 != 0 -> throw IOException("Printer cover is open.")
                flags and 2 != 0 -> throw IOException("Printer has no paper.")
                flags and 16 != 0 -> throw IOException("The ZINK SMART SHEET needs attention.")
            }
            request(output, input, message(GET_SETTING))
            val jpeg = prepareImage(source)
            val ready = message(PRINT_READY).apply {
                this[8] = (jpeg.size ushr 24).toByte(); this[9] = (jpeg.size ushr 16).toByte()
                this[10] = (jpeg.size ushr 8).toByte(); this[11] = jpeg.size.toByte(); this[12] = 1.toByte(); this[13] = 1.toByte()
            }
            request(output, input, ready)
            progress("Sending ${jpeg.size / 1024} KB to printer…")
            var offset = 0
            while (offset < jpeg.size) {
                val count = minOf(CHUNK_SIZE, jpeg.size - offset)
                output.write(jpeg, offset, count); output.flush(); Thread.sleep(20)
                offset += count
                progress("Transferring image: ${offset * 100 / jpeg.size}%")
            }
            readPacket(input, 60_000)
            progress("Transfer complete. The IVY2 is printing.")
        } finally { socket.close() }
    }

    private fun request(output: java.io.OutputStream, input: java.io.InputStream, packet: ByteArray): ByteArray {
        output.write(packet); output.flush()
        return readPacket(input, 5_000)
    }

    private fun readPacket(input: java.io.InputStream, timeoutMs: Long): ByteArray {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (input.available() > 0) {
                val buffer = ByteArray(4096)
                val count = input.read(buffer)
                if (count > 0) return buffer.copyOf(count)
            }
            Thread.sleep(25)
        }
        throw IOException("Printer did not respond in time.")
    }

    private fun message(command: Int, first: Boolean = false) = ByteArray(34).apply {
        this[0] = 0x43.toByte(); this[1] = 0x0f.toByte()
        this[2] = if (first) 0xff.toByte() else 0.toByte(); this[3] = if (first) 0xff.toByte() else 1.toByte()
        this[4] = if (first) 0xff.toByte() else 32.toByte()
        this[5] = (command ushr 8).toByte(); this[6] = command.toByte()
    }

    private fun prepareImage(source: Bitmap): ByteArray {
        val scale = maxOf(1280f / source.width, 1920f / source.height)
        val scaled = Bitmap.createScaledBitmap(source, (source.width * scale).toInt(), (source.height * scale).toInt(), true)
        val canvasBitmap = Bitmap.createBitmap(1280, 1920, Bitmap.Config.ARGB_8888)
        Canvas(canvasBitmap).apply { drawColor(Color.BLACK); drawBitmap(scaled, (1280 - scaled.width) / 2f, (1920 - scaled.height) / 2f, null) }
        val resized = Bitmap.createScaledBitmap(canvasBitmap, 640, 1616, true)
        val rotated = Bitmap.createBitmap(resized, 0, 0, resized.width, resized.height, Matrix().apply { postRotate(180f) }, true)
        return ByteArrayOutputStream().use { out -> rotated.compress(Bitmap.CompressFormat.JPEG, 100, out); out.toByteArray() }
    }
}
