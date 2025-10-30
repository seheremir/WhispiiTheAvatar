import os
import requests
from fastapi import FastAPI, Form, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import Response, JSONResponse
from dotenv import load_dotenv
from pydantic import BaseModel
from typing import Optional

# .env dosyasındaki değişkenleri yükle
load_dotenv()

# --- Yapılandırma ---
ELEVENLABS_API_KEY = os.getenv("ELEVENLABS_API_KEY")

# NOT: Varsayılan ID, her hesapta bulunan "Adam" sesine ayarlandı.
# Bu, '404 Voice Not Found' hatasını çözmek içindir.
# Kendi geçerli ID'nizi buraya girebilirsiniz.
DEFAULT_VOICE_ID = "BlgEcC0TfWpBak7FmvHW" 

# Model ID (Türkçe ve çoklu dil desteği için bu gereklidir)
DEFAULT_MODEL_ID = "eleven_multilingual_v2"

# --- Uygulama Başlatma ---
app = FastAPI(
    title="Minimal TTS Backend",
    description="ElevenLabs için metinden sese dönüştürme (TTS) sunucusu."
)

# CORS (Cross-Origin Resource Sharing) Ayarları
# Android emülatörünün (veya web'in) erişebilmesi için gereklidir.
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"], # Herkese izin ver (Geliştirme için)
    allow_credentials=True,
    allow_methods=["*"], # Tüm metodlara izin ver (POST, GET, vb.)
    allow_headers=["*"], # Tüm başlıklara izin ver
)

# --- Veri Modelleri (İyi pratik için) ---
class TTSRequest(BaseModel):
    text: str
    voice_id: Optional[str] = None
    model_id: Optional[str] = DEFAULT_MODEL_ID

# --- API Endpointleri ---

@app.get("/")
def home():
    """
    Sunucunun çalışıp çalışmadığını kontrol etmek için kök dizin.
    """
    if not ELEVENLABS_API_KEY:
        raise HTTPException(status_code=500, detail="ELEVENLABS_API_KEY .env dosyasında ayarlanmamış.")
    return {"message": "ElevenLabs TTS sunucusu çalışıyor."}

@app.post("/tts")
async def text_to_speech(text: str = Form(...), 
                         voice_id: Optional[str] = Form(None)):
    """
    Metni (Form verisi olarak) alır, ElevenLabs API'sine gönderir
    ve doğrudan ses dosyasının baytlarını (audio/mpeg) döndürür.
    """
    if not ELEVENLABS_API_KEY:
        return JSONResponse(
            status_code=500, 
            content={"error": "Sunucuda API anahtarı yapılandırılmamış."}
        )

    # Kullanıcı bir voice_id sağlamazsa varsayılanı kullan
    active_voice_id = voice_id if voice_id else DEFAULT_VOICE_ID
    
    tts_url = f"https://api.elevenlabs.io/v1/text-to-speech/{active_voice_id}"

    headers = {
        "Accept": "audio/mpeg",
        "Content-Type": "application/json",
        "xi-api-key": ELEVENLABS_API_KEY
    }

    data = {
        "text": text,
        "model_id": DEFAULT_MODEL_ID,
        "voice_settings": {
            "stability": 0.7,
            "similarity_boost": 0.7
        }
    }

    try:
        response = requests.post(tts_url, json=data, headers=headers)

        if response.status_code == 200:
            # Başarılı: Sesi (MP3) doğrudan Android uygulamasına geri döndür
            return Response(content=response.content, media_type="audio/mpeg")
        else:
            # Hata: ElevenLabs'tan gelen hata mesajını (JSON) döndür
            # Bu, 401, 404, 422 gibi hataları ayıklamamızı sağlar
            return JSONResponse(status_code=response.status_code, content=response.json())

    except requests.exceptions.RequestException as e:
        return JSONResponse(status_code=503, content={"error": f"API'ye bağlanırken hata oluştu: {str(e)}"})
    except Exception as e:
        return JSONResponse(status_code=500, content={"error": f"Beklenmedik sunucu hatası: {str(e)}"})
