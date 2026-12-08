package com.example.questplayer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.meta.spatial.core.Entity
import com.meta.spatial.core.Pose
import com.meta.spatial.core.SpatialFeature
import com.meta.spatial.core.Vector3
import com.meta.spatial.runtime.StereoMode
import com.meta.spatial.toolkit.AppSystemActivity
import com.meta.spatial.toolkit.PanelRegistration
import com.meta.spatial.toolkit.Transform
import com.meta.spatial.toolkit.createPanelEntity
import com.meta.spatial.vr.VRFeature
import com.meta.spatial.toolkit.VideoSurfacePanelRegistration
import com.meta.spatial.toolkit.PanelSettings
import com.meta.spatial.toolkit.EquirectShapeOptions

/**
 * Milestone 1: pick a video (USB drive works via the system picker),
 * play it as 180-degree left/right stereo in an equirect panel.
 */
class MainActivity : AppSystemActivity() {

    private lateinit var player: ExoPlayer

    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.play()
        }
    }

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
                PanelSettings(
                    shape = EquirectShapeOptions(radius = 20f),
                    stereoMode = StereoMode.LeftRight,
                )
            },
        )
    )

    override fun onSceneReady() {
        super.onSceneReady()
        Entity.createPanelEntity(R.id.video_panel, Transform(Pose(Vector3(0f, 0f, 0f))))
        picker.launch(arrayOf("video/*"))
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}
