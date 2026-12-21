package pt.softelabs.medicacao

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.io.File
import java.util.Locale

class Segmento(val inicioMs: Long, val fimMs: Long, val texto: String)

fun mmss(ms: Long): String =
    String.format(Locale("pt", "PT"), "[%02d:%02d]", ms / 60000, (ms % 60000) / 1000)

class AudioRecorder(private val context: Context, private val file: File) {
    private var recorder: MediaRecorder? = null
    private var recognizer: SpeechRecognizer? = null
    private var startMs = 0L
    val segmentos = mutableListOf<Segmento>()
    var aGravar = false
        private set
    var aoVivo: ((String) -> Unit)? = null

    fun decorridoMs(): Long =
        if (aGravar) SystemClock.elapsedRealtime() - startMs else 0L

    fun iniciar() {
        file.parentFile?.mkdirs()
        recorder = (if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context)
                    else @Suppress("DEPRECATION") MediaRecorder()).apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(96000)
            setAudioSamplingRate(44100)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        startMs = SystemClock.elapsedRealtime()
        aGravar = true
        segmentos.clear()
        if (SpeechRecognizer.isRecognitionAvailable(context)) iniciarASR()
    }

    private fun iniciarASR() {
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onResults(results: Bundle) {
                    val txt = results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION)?.lastOrNull()?.trim().orEmpty()
                    val fim = SystemClock.elapsedRealtime() - startMs
                    val ini = segmentos.lastOrNull()?.fimMs ?: 0L
                    if (txt.isNotEmpty()) {
                        segmentos.add(Segmento(ini, fim, txt))
                        aoVivo?.invoke(txt)
                    }
                    if (aGravar) escutar()
                }

                override fun onPartialResults(partialResults: Bundle) {
                    val t = partialResults.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION)?.lastOrNull()?.trim().orEmpty()
                    if (t.isNotEmpty()) aoVivo?.invoke(t)
                }

                override fun onError(error: Int) { if (aGravar) escutar() }
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            escutar()
        }
    }

    private fun escutar() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-PT")
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        recognizer?.startListening(intent)
    }

    fun parar(): Long {
        val dur = SystemClock.elapsedRealtime() - startMs
        aGravar = false
        recognizer?.let {
            try { it.stopListening() } catch (_: Exception) {}
            it.destroy()
        }
        recognizer = null
        recorder?.let {
            try { it.stop() } catch (_: Exception) {}
            it.release()
        }
        recorder = null
        return dur
    }
}

class AudioPlayer {
    private var player: MediaPlayer? = null

    fun tocar(file: File, offsetMs: Int) {
        parar()
        if (!file.exists()) return
        player = MediaPlayer().apply {
            try {
                setDataSource(file.absolutePath)
                setOnPreparedListener {
                    seekTo(offsetMs.coerceIn(0, it.duration))
                    start()
                }
                prepareAsync()
            } catch (_: Exception) {
                release()
            }
        }
    }

    fun parar() {
        player?.let {
            try { if (it.isPlaying) it.stop() } catch (_: Exception) {}
            it.release()
        }
        player = null
    }
}
