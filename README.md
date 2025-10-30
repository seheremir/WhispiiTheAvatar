#  WhispiiTheAvatar: A Talking Avatar Android Project

**WhispiiTheAvatar** is an Android application that takes text input, converts it to speech via the **ElevenLabs API**, and synchronizes an animated avatar’s mouth movements with the generated speech audio.

---

##  Project Overview

The system is composed of two main components:

### Frontend (Android Application)
A native **Kotlin/XML** Android app responsible for:
- Handling text input and user interface
- Managing avatar animations
- Sending text requests to the backend
- Receiving and playing back generated speech audio

### Backend (FastAPI Server)
A **Python** backend service that:
- Receives text requests from the Android app
- Securely manages the ElevenLabs API key
- Sends TTS (Text-to-Speech) requests to ElevenLabs
- Streams the resulting audio (MP3) back to the Android client

---

##  Technology Stack

### Frontend (Android)
- **Language:** Kotlin  
- **UI:** Android Views (XML) + ConstraintLayout  
- **Async Operations:** Kotlin Coroutines (`lifecycleScope`)  
- **Networking:** OkHttp  
- **Audio Playback:** MediaPlayer  
- **Animation:** Glide (for synchronizing GIF avatars)  

### Backend (Python)
- **Framework:** FastAPI  
- **Server:** Uvicorn  
- **API Integration:** Requests  
- **TTS Service:** ElevenLabs API  
- **Config Management:** python-dotenv  

---

##  How It Works

1. The user enters text in the Android app and presses **"Speak"**.
2. The app sends the text to the FastAPI backend (`/tts` endpoint) via an **HTTP POST** request.
3. The backend:
   - Reads the `ELEVENLABS_API_KEY` from the `.env` file.
   - Sends a POST request to the ElevenLabs TTS API with the text and voice parameters.
4. ElevenLabs responds with the generated audio (MP3).
5. The FastAPI server streams the audio back to the Android app.
6. The Android app:
   - Saves the audio bytes as a temporary `.mp3` file.
   - Plays it using `MediaPlayer`.
   - Switches the avatar to the **talking animation** (`avatar_speaking.gif`).
   - Reverts to **idle animation** (`avatar_waiting.gif`) when playback ends.
7. Spoken texts and audio file paths are stored for navigation via **Previous/Next** buttons.

---

##  Setup and Running

###  Backend Server Setup

#### Create and activate a virtual environment
```bash
python -m venv venv
# On Windows
.\venv\Scripts\activate
# On macOS/Linux
source venv/bin/activate
