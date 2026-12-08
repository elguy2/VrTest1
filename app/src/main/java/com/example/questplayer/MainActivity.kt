package com.example.questplayer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.meta.spatial.core.*
import com.meta.spatial.runtime.*
import com.meta.spatial.toolkit.*
import com.meta.spatial.vr.VRFeature

/**
 * Pick a video (USB drive works via the system picker),
 * play it as 180-degree left/right stereo.
 */
class MainActivity : AppSystemActivity() {

    private lateinit var player: ExoPlayer
    private val pickRequest = 4242

    override fun registerFeatures(): List<SpatialFeature> = listOf(VRFeature(this))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
    }

    override fun registerPanels(): List<PanelRegistration> = listOf(
        VideoSurfacePanelRegistration(
            R.id.video_panel,
            surfaceConsumer = { _, surface -> player.setVideoSurface(surface) },
            settingsCreator = {
                MediaPanelSettings(
                    shape = Equirect180ShapeOptions(radius = 50.0f),
                    display = PixelDisplayOptions(width = 3840, height = 1080),
                    rendering = MediaPanelRenderOptions(
                        stereoMode = StereoMode.LeftRight,
                        isDRM = false,
                    ),
                )
            },
        )
    )

    override fun onSceneReady() {
        super.onSceneReady()
        Entity.createPanelEntity(R.id.video_panel, Transform(Pose(Vector3(0f, 0f, 0f))))
        openPicker()
    }

    private fun openPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, pickRequest)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri: Uri? = data?.data
        if (requestCode == pickRequest && uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.play()
        }
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}
