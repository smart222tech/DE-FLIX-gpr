package com.lagradost.cloudstream3.ui.search

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.core.view.isGone
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.lagradost.cloudstream3.APIHolder.getApiFromNameNull
import com.lagradost.cloudstream3.CloudStreamApp.Companion.getActivity
import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.R
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.databinding.CardPreviewBinding
import com.lagradost.cloudstream3.mvvm.Resource
import com.lagradost.cloudstream3.mvvm.logError
import com.lagradost.cloudstream3.ui.APIRepository
import com.lagradost.cloudstream3.ui.player.CS3IPlayer
import com.lagradost.cloudstream3.ui.result.extractTrailers
import com.lagradost.cloudstream3.utils.AppContextUtils.html
import com.lagradost.cloudstream3.utils.AppContextUtils.updateHasTrailers
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.ExtractorLinkType
import com.lagradost.cloudstream3.utils.ImageLoader.loadImage
import com.lagradost.cloudstream3.utils.getImageFromDrawable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Expands a card on TV into a panel with the description and a muted trailer, when the focus
 * rests on it. Only one preview exists at a time, and it never takes the focus itself.
 *
 * Everything here must be called on the main thread.
 */
object CardPreview {
    /** Long enough to not send a request for every card that is scrolled past */
    const val DELAY_MS = 800L
    private const val FADE_MS = 200L

    /** The panel is small, so a higher quality is wasted bandwidth */
    private const val MAX_TRAILER_QUALITY = 720

    private var current: Preview? = null

    fun onFocus(anchor: View, card: SearchResponse) {
        hide()
        current = Preview(anchor, card).also { it.start() }
    }

    fun hide() {
        current?.release()
        current = null
    }

    /** Hides the preview if it belongs to this view, or if the view is reused for another card */
    fun hide(anchor: View, newCard: SearchResponse? = null) {
        val preview = current ?: return
        if (preview.anchor === anchor && preview.card.url != newCard?.url) hide()
    }

    /**
     * The best quality that fits the panel, otherwise the lowest one above it.
     * YouTube has every quality in several codecs, and H264 is the one all TVs can decode.
     */
    internal fun pickTrailer(links: List<ExtractorLink>): ExtractorLink? {
        val playable = links.filter {
            it.type != ExtractorLinkType.TORRENT && it.type != ExtractorLinkType.MAGNET
        }
            .sortedByDescending { it.name.contains("H264") }
        // Both pick the first one when the quality is equal
        return playable.filter { it.quality <= MAX_TRAILER_QUALITY }.maxByOrNull { it.quality }
            ?: playable.minByOrNull { it.quality }
    }

    private class Preview(val anchor: View, val card: SearchResponse) :
        View.OnAttachStateChangeListener, LifecycleEventObserver,
        ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnWindowFocusChangeListener {
        private var job: Job? = null
        private var player: ExoPlayer? = null
        private var binding: CardPreviewBinding? = null
        private var lifecycle: Lifecycle? = null
        private var observer: ViewTreeObserver? = null

        fun start() {
            val activity = anchor.context.getActivity() ?: return
            val owner = activity as? LifecycleOwner ?: return
            val api = getApiFromNameNull(card.apiName) ?: return

            lifecycle = owner.lifecycle.also { it.addObserver(this) }
            anchor.addOnAttachStateChangeListener(this)
            job = owner.lifecycleScope.launch {
                delay(DELAY_MS)
                // Cached, so opening the card afterwards does not load it again
                val response = withContext(Dispatchers.IO) { APIRepository(api).load(card.url) }
                val data = (response as? Resource.Success)?.value ?: return@launch

                activity.updateHasTrailers()
                val hasTrailer = LoadResponse.isTrailersEnabled && data.trailers.isNotEmpty()
                if (data.plot.isNullOrBlank() && !hasTrailer) return@launch
                show(activity.findViewById(android.R.id.content) ?: return@launch, data)

                if (!hasTrailer) return@launch
                val trailer = withContext(Dispatchers.IO) {
                    pickTrailer(extractTrailers(data, 2).flatMap { it.mirros }.map { it.first })
                } ?: return@launch
                try {
                    play(trailer)
                } catch (e: Exception) {
                    logError(e)
                }
            }
        }

        private fun show(root: ViewGroup, data: LoadResponse) {
            val context = anchor.context
            val view = CardPreviewBinding.inflate(
                LayoutInflater.from(context), root, false
            )
            binding = view

            view.cardPreviewTitle.text = data.name.html()
            view.cardPreviewPlot.text = data.plot?.html() ?: ""
            view.cardPreviewPlot.isGone = data.plot.isNullOrBlank()
            view.cardPreviewMeta.text = listOfNotNull(
                data.year?.toString(),
                data.score?.toStringNull(0.1, 10, 1, false)
                    ?.let { context.getString(R.string.extension_rating, it) },
                data.duration?.takeIf { it > 0 }
                    ?.let { context.getString(R.string.duration_format, it) },
            ).joinToString(" · ")
            view.cardPreviewMeta.isGone = view.cardPreviewMeta.text.isEmpty()

            val image = listOf(
                data.backgroundPosterUrl to data.posterHeaders,
                data.posterUrl to data.posterHeaders,
                card.posterUrl to card.posterHeaders
            ).firstOrNull { !it.first.isNullOrBlank() }
            if (image != null) {
                view.cardPreviewImage.loadImage(image.first, image.second) {
                    error { getImageFromDrawable(context, R.drawable.default_cover) }
                }
            } else view.cardPreviewImage.loadImage(R.drawable.default_cover)

            // Drawn above everything else, so the rows do not have to move
            view.root.alpha = 0f
            root.addView(
                view.root,
                FrameLayout.LayoutParams(view.root.layoutParams.width, view.root.layoutParams.height)
            )
            view.root.animate().alpha(1f).setDuration(FADE_MS).start()
            observer = root.viewTreeObserver.also {
                it.addOnPreDrawListener(this)
                it.addOnWindowFocusChangeListener(this)
            }
        }

        /** Follows the card while the rows scroll, and stays inside of the screen */
        override fun onPreDraw(): Boolean {
            val view = binding?.root ?: return true
            val root = view.parent as? ViewGroup ?: return true
            val card = Rect(0, 0, anchor.width, anchor.height)
            try {
                root.offsetDescendantRectToMyCoords(anchor, card)
            } catch (_: IllegalArgumentException) {
                return true // The card was just removed
            }
            val margin = root.resources.getDimensionPixelSize(R.dimen.card_preview_margin)
            fun fit(center: Int, size: Int, max: Int) =
                (center - size / 2).coerceAtMost(max - size - margin).coerceAtLeast(margin)

            view.translationX = fit(card.centerX(), view.width, root.width).toFloat()
            view.translationY = fit(card.centerY(), view.height, root.height).toFloat()
            return true
        }

        @OptIn(UnstableApi::class)
        private fun play(link: ExtractorLink) {
            val view = binding?.cardPreviewPlayer ?: return
            val source = CS3IPlayer.createVideoSource(link, engine = null, interceptor = null)
            val exo = ExoPlayer.Builder(view.context)
                .setMediaSourceFactory(
                    DefaultMediaSourceFactory(view.context).setDataSourceFactory(source)
                ).build()
            player = exo
            view.player = exo
            exo.volume = 0f
            exo.trackSelectionParameters = exo.trackSelectionParameters.buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                .setMaxVideoSize(Int.MAX_VALUE, MAX_TRAILER_QUALITY)
                .build()
            exo.addListener(object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    view.animate().alpha(1f).setDuration(FADE_MS).start()
                }

                // Show the image again
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) view.alpha = 0f
                }

                override fun onPlayerError(error: PlaybackException) {
                    logError(error)
                    view.alpha = 0f
                }
            })
            exo.setMediaItem(
                MediaItem.Builder().setUri(link.url).setMimeType(link.type.getMimeType()).build()
            )
            exo.prepare()
            exo.play()
        }

        fun release() {
            job?.cancel()
            anchor.removeOnAttachStateChangeListener(this)
            lifecycle?.removeObserver(this)
            observer?.takeIf { it.isAlive }?.let {
                it.removeOnPreDrawListener(this)
                it.removeOnWindowFocusChangeListener(this)
            }
            binding?.let { view ->
                view.cardPreviewPlayer.player = null
                view.root.animate().cancel()
                // Not in the middle of a layout or detach pass of the parent
                view.root.visibility = View.GONE
                view.root.post { (view.root.parent as? ViewGroup)?.removeView(view.root) }
            }
            player?.release()
            player = null
            binding = null
        }

        override fun onViewAttachedToWindow(v: View) = Unit
        override fun onViewDetachedFromWindow(v: View) = hide(anchor)

        /** A dialog or another app is on top */
        override fun onWindowFocusChanged(hasFocus: Boolean) {
            if (!hasFocus) hide(anchor)
        }

        override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_DESTROY) hide(anchor)
        }
    }
}
