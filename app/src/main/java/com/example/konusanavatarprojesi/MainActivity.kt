package com.example.konusanavatarprojesi // Paket adınızın doğru olduğundan emin olun

import android.media.MediaPlayer
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

// Projenin kaynaklarını (R) import et
import com.example.konusanavatarprojesi.R


class MainActivity : AppCompatActivity() {

    // --- UI Komponentleri ---
    private lateinit var avatarImageView: ImageView
    private lateinit var spokenTextView: TextView
    private lateinit var textInputEditText: EditText
    private lateinit var speakButton: Button
    private lateinit var previousButton: ImageButton
    private lateinit var nextButton: ImageButton
    private lateinit var loadingProgressBar: ProgressBar

    // --- API ve Medya ---
    private val client = OkHttpClient()
    private var mediaPlayer: MediaPlayer? = null

    // --- Konuşma Geçmişi ---
    // Pair<Metin, Ses Dosyası Yolu>
    private val speechHistory = ArrayList<Pair<String, String>>()
    private var currentSpeechIndex = -1

    // --- YENİ SUNUCU YAPILANDIRMASI ---
    companion object {
        // !!! BURAYI DEĞİŞTİRİN !!!
        // Emülatör için: "http://10.0.2.2:8000"
        // Fiziksel Cihaz için: "http://192.168.1.10:8000" (ipconfig'den aldığınız IP)
        private const val BACKEND_URL = "http://10.0.2.2:8000"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Adım: UI komponentlerini bağla
        initializeViews()

        // 2. Adım: Buton dinleyicilerini ayarla
        initializeClickListeners()

        // 3. Adım: Avatarı bekleme moduna al
        setAvatarState(isSpeaking = false)
    }

    private fun initializeViews() {
        avatarImageView = findViewById(R.id.avatarImageView)
        spokenTextView = findViewById(R.id.spokenTextView)
        textInputEditText = findViewById(R.id.textInputEditText)
        speakButton = findViewById(R.id.speakButton)
        previousButton = findViewById(R.id.previousButton)
        nextButton = findViewById(R.id.nextButton)
        loadingProgressBar = findViewById(R.id.loadingProgressBar)
    }

    private fun initializeClickListeners() {
        speakButton.setOnClickListener {
            val text = textInputEditText.text.toString().trim()
            if (text.isNotEmpty() && !BACKEND_URL.contains("[SUNUCU_IP_ADRESİNİZ]")) {
                // Konuşma ve API isteği sırasında butonları devre dışı bırak
                setUiEnabled(false)
                // YENİ FONKSİYONU ÇAĞIR
                fetchAudioFromBackend(text)
                textInputEditText.text.clear()
            } else if (BACKEND_URL.contains("[SUNUCU_IP_ADRESİNİZ]")) {
                spokenTextView.text = "Lütfen MainActivity.kt'deki BACKEND_URL'i güncelleyin."
            }
        }

        previousButton.setOnClickListener {
            if (currentSpeechIndex > 0) {
                currentSpeechIndex--
                val (text, filePath) = speechHistory[currentSpeechIndex]
                playAudioFile(filePath, text)
            }
        }

        nextButton.setOnClickListener {
            if (currentSpeechIndex < speechHistory.size - 1) {
                currentSpeechIndex++
                val (text, filePath) = speechHistory[currentSpeechIndex]
                playAudioFile(filePath, text)
            }
        }
    }

    // --- GÜNCELLENEN FONKSİYON ---
    // Artık ElevenLabs'ı değil, kendi yerel backend sunucumuzu çağırıyoruz.
    private fun fetchAudioFromBackend(text: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // FastAPI 'Form(...)' beklediği için FormBody kullanıyoruz
                val requestBody = FormBody.Builder()
                    .add("text", text)
                    // (Opsiyonel) Sunucudaki varsayılanı ezmek isterseniz:
                    // .add("voice_id", "pNInz6obpgDQGcFmaJgB")
                    .build()

                // API Anahtarı GÖNDERMİYORUZ. O artık sunucunun sorumluluğu.
                val request = Request.Builder()
                    .url("$BACKEND_URL/tts") // Sunucumuzdaki /tts endpoint'i
                    .post(requestBody)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        // Sunucudan gelen hata mesajını (JSON) logla
                        val errorBody = response.body?.string() ?: "Bilinmeyen sunucu hatası"
                        throw IOException("API İsteği Başarısız: ${response.code} - $errorBody")
                    }
                    val responseBody = response.body ?: throw IOException("Boş yanıt gövdesi")

                    // Ses dosyasını (MP3) geçici bir dosyaya kaydet
                    val audioFile = File.createTempFile("tts_audio_", ".mp3", cacheDir)
                    FileOutputStream(audioFile).use { fos ->
                        fos.write(responseBody.bytes())
                    }

                    // Ana thread'e geri dön ve sesi oynat
                    withContext(Dispatchers.Main) {
                        speechHistory.add(text to audioFile.absolutePath)
                        currentSpeechIndex = speechHistory.size - 1
                        playAudioFile(audioFile.absolutePath, text)
                    }
                }
            } catch (e: Exception) {
                Log.e("BackendCall", "API Hatası", e)
                withContext(Dispatchers.Main) {
                    setUiEnabled(true)
                    spokenTextView.text = "Sunucu Hatası: ${e.message}"
                }
            }
        }
    }

    // Bu fonksiyonda hiçbir değişiklik yok
    private fun playAudioFile(filePath: String, textToShow: String) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(filePath)

                setOnPreparedListener { mp ->
                    setUiEnabled(true)
                    spokenTextView.text = textToShow
                    setAvatarState(isSpeaking = true)
                    mp.start()
                }

                setOnCompletionListener { mp ->
                    setAvatarState(isSpeaking = false)
                    mp.release()
                    mediaPlayer = null
                }

                setOnErrorListener { mp, what, extra ->
                    Log.e("MediaPlayer", "Hata kodu: $what, Ekstra: $extra")
                    setUiEnabled(true)
                    setAvatarState(isSpeaking = false)
                    mp.release()
                    mediaPlayer = null
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            Log.e("MediaPlayer", "Dosya oynatılamadı", e)
            setUiEnabled(true)
        }
    }

    // Bu fonksiyonda hiçbir değişiklik yok
    private fun setAvatarState(isSpeaking: Boolean) {
        if (isSpeaking) {
            Glide.with(this)
                .asGif()
                .load(R.drawable.avatar_speaking) // Konuşma GIF'i
                .into(avatarImageView)
        } else {
            Glide.with(this)
                .asGif()
                .load(R.drawable.avatar_waiting) // Bekleme GIF'i
                .into(avatarImageView)
        }
    }

    // Bu fonksiyonda hiçbir değişiklik yok
    private fun setUiEnabled(isEnabled: Boolean) {
        speakButton.isEnabled = isEnabled
        previousButton.isEnabled = isEnabled && currentSpeechIndex > 0
        nextButton.isEnabled = isEnabled && currentSpeechIndex < speechHistory.size - 1
        loadingProgressBar.visibility = if (isEnabled) View.GONE else View.VISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
