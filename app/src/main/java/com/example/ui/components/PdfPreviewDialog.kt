package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.domain.LocalTajerStrings
import com.example.domain.PdfColorTheme
import com.example.ui.theme.LocalTajerColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PdfPreviewDialog(
    title: String,
    pdfFile: File,
    selectedPdfTheme: PdfColorTheme = PdfColorTheme.ACTIVITY_DEFAULT,
    onSelectPdfTheme: ((PdfColorTheme) -> Unit)? = null,
    onSaveToDevice: () -> Unit,
    onShareError: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    var renderedPages by remember(pdfFile.absolutePath) { mutableStateOf<List<Bitmap>>(emptyList()) }
    var isLoading by remember(pdfFile.absolutePath) { mutableStateOf(true) }
    var loadError by remember(pdfFile.absolutePath) { mutableStateOf<String?>(null) }
    var zoomFactor by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(pdfFile.absolutePath) {
        isLoading = true
        loadError = null
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val pages = mutableListOf<Bitmap>()
                ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val maxPages = renderer.pageCount.coerceAtMost(40)
                        for (i in 0 until maxPages) {
                            renderer.openPage(i).use { page ->
                                val scale = 2.2f
                                val w = (page.width * scale).toInt().coerceAtLeast(100)
                                val h = (page.height * scale).toInt().coerceAtLeast(100)
                                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                                bmp.eraseColor(AndroidColor.WHITE)
                                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                pages.add(bmp)
                            }
                        }
                    }
                }
                pages
            }
        }
        result.onSuccess { bitmaps ->
            renderedPages = bitmaps
            isLoading = false
        }.onFailure { err ->
            loadError = err.message ?: "تعذر معاينة ملف PDF"
            isLoading = false
        }
    }

    DisposableEffect(pdfFile.absolutePath) {
        onDispose {
            renderedPages.forEach { if (!it.isRecycled) it.recycle() }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RealisticIconBadge(
                            icon = Icons.Default.PictureAsPdf,
                            iconTint = semantic.debtRed,
                            containerColor = semantic.debtRedContainer,
                            size = 42.dp,
                            iconSize = 22.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isLoading) "جاري تجهيز المعاينة..." else "عدد الصفحات: ${renderedPages.size} • تكبير ${(zoomFactor * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { zoomFactor = (zoomFactor - 0.25f).coerceAtLeast(1f) },
                            enabled = zoomFactor > 1f,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "تصغير")
                        }
                        IconButton(
                            onClick = { zoomFactor = (zoomFactor + 0.25f).coerceAtMost(2f) },
                            enabled = zoomFactor < 2f,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "تكبير")
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("close_pdf_preview_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = s.close)
                        }
                    }
                }
                if (onSelectPdfTheme != null) {
                    HorizontalDivider()
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "لون التقرير:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            PdfColorTheme.entries.forEach { theme ->
                                val isSel = selectedPdfTheme == theme
                                Surface(
                                    onClick = { onSelectPdfTheme(theme) },
                                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        width = if (isSel) 1.5.dp else 1.dp,
                                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .heightIn(min = 38.dp)
                                        .testTag("pdf_preview_theme_${theme.code.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .background(Color(theme.headerArgb), CircleShape)
                                        )
                                        Text(
                                            theme.titleAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider()

                // Pages Viewer
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    when {
                        isLoading -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator()
                                Text("جاري عرض صفحات التقرير...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        loadError != null -> {
                            EmptyStateCard(
                                icon = Icons.Default.PictureAsPdf,
                                title = "تعذر فتح المعاينة",
                                subtitle = loadError ?: ""
                            )
                        }
                        renderedPages.isEmpty() -> {
                            EmptyStateCard(
                                icon = Icons.Default.PictureAsPdf,
                                title = "الملف فارغ",
                                subtitle = "لم يتم العثور على صفحات في هذا التقرير"
                            )
                        }
                        else -> {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val baseWidth = (maxWidth - 24.dp).coerceAtLeast(240.dp)
                                val scaledWidth = baseWidth * zoomFactor
                                val hScroll = rememberScrollState()
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .horizontalScroll(hScroll),
                                    contentPadding = PaddingValues(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    itemsIndexed(renderedPages) { index, bmp ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier
                                                    .width(scaledWidth)
                                                    .shadow(4.dp, RoundedCornerShape(10.dp))
                                            ) {
                                                Image(
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = "صفحة ${index + 1} من التقرير",
                                                    contentScale = ContentScale.FillWidth,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .aspectRatio(bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f))
                                                )
                                            }
                                            Text(
                                                text = "صفحة ${index + 1} من ${renderedPages.size}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                // Footer Actions
                Surface(color = MaterialTheme.colorScheme.surface) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                runCatching {
                                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                                        ?: error("خدمة الطباعة غير متوفرة على هذا الجهاز")
                                    val jobName = title.ifBlank { "TajerPro_Report" }
                                    val adapter = object : PrintDocumentAdapter() {
                                        override fun onLayout(
                                            oldAttributes: PrintAttributes?,
                                            newAttributes: PrintAttributes?,
                                            cancellationSignal: CancellationSignal?,
                                            callback: LayoutResultCallback,
                                            extras: Bundle?
                                        ) {
                                            if (cancellationSignal?.isCanceled == true) {
                                                callback.onLayoutCancelled()
                                                return
                                            }
                                            val info = PrintDocumentInfo.Builder(pdfFile.name)
                                                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                                                .setPageCount(renderedPages.size.coerceAtLeast(1))
                                                .build()
                                            callback.onLayoutFinished(info, true)
                                        }

                                        override fun onWrite(
                                            pages: Array<out PageRange>?,
                                            destination: ParcelFileDescriptor,
                                            cancellationSignal: CancellationSignal?,
                                            callback: WriteResultCallback
                                        ) {
                                            try {
                                                FileInputStream(pdfFile).use { input ->
                                                    FileOutputStream(destination.fileDescriptor).use { output ->
                                                        val buffer = ByteArray(8192)
                                                        var bytesRead: Int
                                                        while (input.read(buffer).also { bytesRead = it } >= 0) {
                                                            if (cancellationSignal?.isCanceled == true) {
                                                                callback.onWriteCancelled()
                                                                return
                                                            }
                                                            output.write(buffer, 0, bytesRead)
                                                        }
                                                        output.flush()
                                                    }
                                                }
                                                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                                            } catch (e: Exception) {
                                                callback.onWriteFailed(e.message)
                                            }
                                        }
                                    }
                                    printManager.print(jobName, adapter, PrintAttributes.Builder().build())
                                }.onFailure { err ->
                                    onShareError(err.message ?: "تعذر بدء الطباعة")
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("print_preview_pdf_btn")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("طباعة", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onSaveToDevice,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("save_preview_pdf_btn")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.savePdf, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    val shareUri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        pdfFile
                                    )
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, shareUri)
                                        putExtra(Intent.EXTRA_SUBJECT, title)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, s.sharePrint))
                                }.onFailure { err ->
                                    onShareError(err.message ?: "تعذر مشاركة ملف PDF")
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("share_preview_pdf_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("مشاركة", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(s.close, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
