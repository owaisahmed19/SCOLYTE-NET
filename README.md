<p align="center">
  <img src="docs/images/scolytenet-icon.png" width="96" height="96" alt="ScolyteNET app icon">
</p>

# ScolyteNET

ScolyteNET is an Android app for identifying bark beetles from photographs and recording field observations. The app checks and crops images on the phone, then sends them to a hosted classifier. It displays the predicted species and confidence alongside reference images and a species description when available.

[Field workflow](#field-workflow) · [Architecture](#architecture) · [Getting started](#getting-started) · [Prediction API](#prediction-api)

## Field workflow

1. **Capture or select a photo.** Use the camera or photo gallery. The app warns if the image appears too dark, too bright, or blurry.
2. **Crop around the beetle.** The app scales the crop to 640 pixels on the longest side and encodes the prediction upload as an 80% quality JPEG.
3. **Review the prediction.** The result screen shows the top prediction and its confidence, plus reference photos and ecological indicators when available.
4. **Record an observation.** The questionnaire collects where the beetle was found, the host tree species, and the part of the tree. The map lets users attach coordinates.

<p>
  <img src="docs/images/identification-result.webp" width="300" alt="ScolyteNET result screen showing a D. autographus prediction at 81% confidence, three reference photos, and a species description">
</p>

*Example identification screen from Figure 2 of the ScolyteNET project report.*

## Architecture

![ScolyteNET system architecture showing the Android image pipeline, the Dockerized FastAPI classifier behind Nginx, and Firebase Realtime Database and Storage.](docs/images/system-architecture.webp)

*Figure 1 from the ScolyteNET project report. The diagram includes a Room-based retry queue described in the report. The checked-in client sends prediction requests directly to the hosted API.*

| Component | Role |
| --- | --- |
| Android | Kotlin, Jetpack Navigation, Hilt, and View Binding handle the capture, results, and questionnaire screens. |
| Prediction service | Retrofit and OkHttp send the image to FastAPI. The project report describes a separately developed 40-species classifier served behind this API. |
| Observation data | Firebase Storage receives the cropped photo when the prediction request finishes. Firebase Realtime Database stores the questionnaire answers, coordinates when available, and photo URL when the user submits. |
| Maps | Maps SDK for Android and Google Play services support location selection. |

The repository contains the Android client. The FastAPI service and model weights are hosted separately. Predictions require a network connection and a reachable service.

## Getting started

**Requirements** · Android Studio, JDK 17, Android SDK 36, and a device or emulator running Android 7.0 (API 24) or later. The map flow needs Google Play services.

### 1. Open the project

```bash
git clone https://github.com/owaisahmed19/SCOLYTE-NET.git
cd SCOLYTE-NET
```

Open the project root in Android Studio and select the `debug` build variant.

### 2. Configure the services

| Service | Configuration |
| --- | --- |
| Firebase | Register Android package `com.example.barkbattle` in a Firebase project. Set up a default Realtime Database instance and a Cloud Storage bucket, then place the downloaded `google-services.json` at `app/google-services.json`. The client writes to `users_feedback` in Realtime Database and `users_feedback_images` in Storage. |
| Prediction API | Set `BASE_URL` in [RetrofitClient.kt](app/src/main/java/com/example/barkbattle/interfaces/RetrofitClient.kt) to your compatible HTTPS base URL with a trailing slash, such as `https://api.example.com/`. |
| Google Maps | Enable Maps SDK for Android and set the debug `map_api_key` resource in [app/build.gradle.kts](app/build.gradle.kts). For an Android-restricted key, use the app package name and the debug signing certificate's SHA-1 fingerprint. Run the Gradle `:app:signingReport` task to find the fingerprint. |

### 3. Build and run

Sync Gradle, select the `app` run configuration, and run on your device or emulator. To build the debug APK from a terminal, run:

```bash
bash gradlew :app:assembleDebug
```

On Windows, run `gradlew.bat :app:assembleDebug`. The build writes the APK to `app/build/outputs/apk/debug/`. The checked-in release configuration points to a machine-specific keystore path, so a release build requires your own signing configuration.

## Prediction API

The Android client sends `POST /predict` as multipart form data. The part is named `file` and its content type is `image/jpeg`.

The client expects a response with this shape:

```json
{
  "filename": "specimen.jpg",
  "prediction": "d_autographus",
  "confidence": 0.81,
  "top_5": [
    { "class": "d_autographus", "confidence": 0.81 }
  ]
}
```

Return confidence scores as fractions from 0 to 1. To match a prediction to the bundled reference entry, the app converts underscores to periods and looks up the resulting species label case-insensitively.

## Project credits

Owais Ahmed Khan and Muhammad Shiraz developed ScolyteNET as a Master 1 Internet of Things project at Université Marie et Louis Pasteur in Montbéliard, France, under the supervision of Dr. Coralie Bertheau-Rossel and Pierre-Emmanuel Leni. The companion report is titled *ScolyteNET: A Mobile-to-Cloud Architecture for Real-Time, Field-Ready Bark Beetle Identification*.
