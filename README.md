# आराधना की रसोई (v1.1 — Clean Kotlin + XML)

पूरी ऐप अब साफ-सुथरे **Kotlin + XML** स्ट्रक्चर में है। हर सेक्शन की अपनी अलग Activity और अपनी अलग फ़ाइल है:

- `MainActivity.kt` (`activity_main.xml`) — मुख्य होम स्क्रीन
- `KiranaActivity.kt` (`activity_kirana.xml`) — किराना लिस्ट व कैलकुलेटर
- `MarriageActivity.kt` (`activity_event.xml`) — मैरिज (शादी) राशन लिस्ट
- `HomeRationActivity.kt` (`activity_event.xml`) — होम राशन (मासिक) लिस्ट
- `BhogActivity.kt` (`activity_event.xml`) — भोग कार्यक्रम राशन लिस्ट
- `TentActivity.kt` (`activity_tent.xml`) — टेंट हाउस साइज व किराया कैलकुलेटर
- `RecipesActivity.kt` व `RecipeDetailActivity.kt` — 105 रेसिपी बुक व हिंदी TTS
- `NewPriceActivity.kt` (`activity_new_price.xml`) — ऑनलाइन नई प्राइस अपडेट
- `AppUpdateActivity.kt` (`activity_app_update.xml`) — नया वर्ज़न व APK अपडेट
