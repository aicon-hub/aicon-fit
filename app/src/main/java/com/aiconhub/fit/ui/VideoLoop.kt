package com.aiconhub.fit.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Container that gives up on the video when this window cannot draw a texture
 * layer (a software canvas, for example). The poster frame underneath is a
 * better answer than a failed draw.
 */
private class VideoHost(context: Context, private val onNoGpu: () -> Unit) : FrameLayout(context) {
    override fun drawChild(canvas: Canvas, child: View, drawingTime: Long): Boolean {
        return try {
            super.drawChild(canvas, child, drawingTime)
        } catch (e: RuntimeException) {
            post { onNoGpu() }
            false
        }
    }
}

/**
 * Looping, muted demo video drawn into a TextureView.
 *
 * TextureView is used instead of VideoView on purpose: VideoView is a
 * SurfaceView, which cannot be clipped by a Compose shape and can draw in the
 * wrong place (or plain black) while it sits inside a scrolling column. A
 * TextureView is composited like any other view, so the rounded card clips it
 * and it scrolls with the rest of the screen.
 */
@Composable
fun VideoLoop(
    video: String,
    onFailed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentOnFailed by rememberUpdatedState(onFailed)
    val resId = remember(video) {
        context.resources.getIdentifier(video, "raw", context.packageName)
    }
    var player by remember(video) { mutableStateOf<MediaPlayer?>(null) }

    fun releasePlayer() {
        player?.let { mp ->
            runCatching { mp.stop() }
            runCatching { mp.release() }
        }
        player = null
    }

    DisposableEffect(video) {
        onDispose { releasePlayer() }
    }

    if (resId == 0) {
        // No bundled file for this id: fall back to the poster frame.
        androidx.compose.runtime.LaunchedEffect(video) { currentOnFailed() }
        return
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val host = VideoHost(ctx) { currentOnFailed() }
            host.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            val texture = TextureView(ctx).apply {
                isOpaque = false
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
            }
            texture.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                    try {
                        val afd = ctx.resources.openRawResourceFd(resId) ?: run {
                            currentOnFailed()
                            return
                        }
                        val mp = MediaPlayer()
                        afd.use { mp.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                        mp.setSurface(Surface(st))
                        mp.isLooping = true
                        mp.setVolume(0f, 0f)
                        mp.setOnPreparedListener { prepared -> prepared.start() }
                        mp.setOnErrorListener { _, _, _ ->
                            currentOnFailed()
                            true
                        }
                        mp.prepareAsync()
                        player = mp
                    } catch (e: Exception) {
                        currentOnFailed()
                    }
                }

                override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {}

                override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                    releasePlayer()
                    return true
                }

                override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
            }
            host.addView(
                texture,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
            host
        }
    )
}
