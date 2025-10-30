WhispiiTheAvatar: A Talking Avatar Android Project

This project is an Android application that takes a text input, converts it to speech via the ElevenLabs API, and synchronizes an avatar animation with the resulting audio.

The project consists of two main components:

Frontend (Android Application): A native Kotlin/XML app that handles the user interface, text input, animation management, and audio playback.

Backend (FastAPI Server): A Python server that fields requests from the Android app, securely manages the secret ElevenLabs API key, and returns the audio data to the app.

Technology Stack

Frontend (Android)

Language: Kotlin

UI: Android Views (XML) & ConstraintLayout

Asynchronous Ops: Kotlin Coroutines (lifecycleScope)

Networking: OkHttp

Audio Playback: MediaPlayer

Animation: Glide (For synchronizing GIF animations in an ImageView)

Backend (Python)

Framework: FastAPI

Server: Uvicorn

API Integration: Requests

TTS Service: ElevenLabs API

Configuration: python-dotenv (To read the API key from .env)

How It Works (Workflow)

The user enters text in the Android app and clicks the "Speak" button.

The Android app sends this text via an OkHttp POST request to the /tts endpoint on the local FastAPI server (e.g., http://10.0.2.2:8000).

The FastAPI server reads the secret ELEVENLABS_API_KEY from the .env file.

The server sends a POST request to the ElevenLabs API with the text, voice_id, and api_key.

ElevenLabs returns the audio data (MP3) to the FastAPI server.

FastAPI streams this audio data (audio/mpeg) directly back to the Android app as a Response.

The Android app receives the audio bytes and saves them to a temporary .mp3 file.

As the MediaPlayer prepares the file (prepareAsync):

The avatar switches to the avatar_speaking.gif (talking) state.

The audio begins to play.

When the audio finishes (onCompletionListener):

The avatar reverts to the avatar_waiting.gif (idle) state.

The spoken text and its file path are saved to an ArrayList for the "Previous/Next" buttons.

Setup and Running

To run this project, both the backend server and the Android application must be running simultaneously.

1. Backend Server Setup

Navigate to your backend directory.

Create and activate a virtual environment:

python -m venv venv
.\venv\Scripts\activate


Install the required libraries:

pip install fastapi "uvicorn[standard]" python-dotenv requests python-multipart


Create a .env file in the root directory and add your ElevenLabs API key:

ELEVENLABS_API_KEY="sk_...YOUR_API_KEY..."


(Optional) Update the DEFAULT_VOICE_ID constant in main.py with your preferred ElevenLabs Voice ID.

Start the server, binding it to 0.0.0.0 to make it accessible on your network:

uvicorn main:app --host 0.0.0.0 --port 8000


Test the server by visiting http://127.0.0.1:8000/docs.

2. Android Application Setup

Open the project in Android Studio.

Navigate to app/src/main/java/.../MainActivity.kt.

Update the BACKEND_URL constant in the companion object to point to your running server's IP address:

For Android Emulator: private const val BACKEND_URL = "http://10.0.2.2:8000"

For Physical Device (Same Wi-Fi): Use the IP found with ipconfig (e.g., http://19.168.1.10:8000).

Ensure android:usesCleartextTraffic="true" is added to the <application> tag in app/src/main/AndroidManifest.xml to allow http:// requests.

Run the application (Run ‣).
