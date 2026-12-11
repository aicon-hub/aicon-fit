package com.aiconhub.fit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Bundled demo playback with a real poster while loading or when motion is off. */
@Composable
fun DemoMedia(
    video: String?,
    anim: String,
    reduceMotion: Boolean,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        // The still (or the animated loop for moves with no footage) sits under
        // the video so a slow first frame, a decode error or reduce motion all
        // still show the movement instead of an empty box.
        AnimImage(
            assetPath = anim,
            reduceMotion = reduceMotion || video != null,
            contentDescription = contentDescription,
            modifier = Modifier.matchParentSize()
        )
        if (video != null && !reduceMotion) {
            key(video) {
                var failed by remember { mutableStateOf(false) }
                if (!failed) {
                    VideoLoop(
                        video = video,
                        onFailed = { failed = true },
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
        }
    }
}
