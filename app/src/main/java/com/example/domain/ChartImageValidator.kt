package com.example.domain

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns

object ChartImageValidator {

    private const val MAX_BYTES = 20L * 1024L * 1024L
    private const val MIN_BYTES = 1_024L
    private const val MIN_WIDTH_PX = 320
    private const val MIN_HEIGHT_PX = 200
    private val ALLOWED_MIME_TYPES = setOf("image/png", "image/jpeg", "image/jpg", "image/webp")

    fun validate(context: Context, timeframe: Timeframe, uri: Uri): ChartInput {
        val scheme = uri.scheme?.lowercase()
        if (scheme != "content" && scheme != "file") {
            return ChartInput(
                timeframe = timeframe,
                uriString = uri.toString(),
                isValidated = false,
                validationNote = "Rejected: unsupported URI scheme."
            )
        }

        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri)?.lowercase()
        if (mimeType != null && mimeType !in ALLOWED_MIME_TYPES) {
            return ChartInput(
                timeframe = timeframe,
                uriString = uri.toString(),
                mimeType = mimeType,
                isValidated = false,
                validationNote = "Rejected: unsupported format ($mimeType). Use PNG, JPEG, or WebP."
            )
        }

        var fileName: String? = null
        var byteSize = 0L
        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) fileName = cursor.getString(nameIdx)
                        if (sizeIdx >= 0) byteSize = cursor.getLong(sizeIdx)
                    }
                }
        }

        if (byteSize > MAX_BYTES) {
            return ChartInput(
                timeframe = timeframe,
                uriString = uri.toString(),
                fileName = fileName,
                byteSize = byteSize,
                mimeType = mimeType,
                isValidated = false,
                validationNote = "Rejected: file exceeds 20 MB ceiling."
            )
        }

        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val decodedOk = runCatching {
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }
            boundsOptions.outWidth > 0 && boundsOptions.outHeight > 0
        }.getOrDefault(false)

        if (!decodedOk) {
            return ChartInput(
                timeframe = timeframe,
                uriString = uri.toString(),
                fileName = fileName,
                byteSize = byteSize,
                mimeType = mimeType,
                isValidated = false,
                validationNote = "Rejected: unreadable or corrupted image header."
            )
        }

        val width = boundsOptions.outWidth
        val height = boundsOptions.outHeight
        if (byteSize in 1 until MIN_BYTES || width < MIN_WIDTH_PX || height < MIN_HEIGHT_PX) {
            return ChartInput(
                timeframe = timeframe,
                uriString = uri.toString(),
                fileName = fileName,
                widthPx = width,
                heightPx = height,
                byteSize = byteSize,
                mimeType = mimeType,
                isValidated = false,
                validationNote = "Rejected: resolution ${width}x${height} too low for chart reading."
            )
        }

        val aspectRatio = width.toFloat() / height.toFloat()
        if (aspectRatio < 0.4f || aspectRatio > 4.0f) {
            return ChartInput(
                timeframe = timeframe,
                uriString = uri.toString(),
                fileName = fileName,
                widthPx = width,
                heightPx = height,
                byteSize = byteSize,
                mimeType = mimeType,
                isValidated = false,
                validationNote = "Rejected: abnormal aspect ratio (${"%.2f".format(aspectRatio)})."
            )
        }

        return ChartInput(
            timeframe = timeframe,
            uriString = uri.toString(),
            fileName = fileName ?: "${timeframe.label}_chart",
            widthPx = width,
            heightPx = height,
            byteSize = byteSize,
            mimeType = mimeType,
            isValidated = true,
            validationNote = "Validated ${width}×${height} px"
        )
    }
}
