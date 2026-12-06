# आराधना की रसोई (v4.0)

पूरी ऐप अब **Java + XML** में है — हर आइकन की अपनी अलग स्क्रीन और अपनी अलग फ़ाइलें।
जिस हिस्से में बदलाव करना हो, सिर्फ़ उसी की फ़ाइल बदलिए, बाक़ी को हाथ मत लगाइए।

पैकेज: `app/src/main/java/com/tarsem/aradhanakirasoi/` • दिखावट (XML): `app/src/main/res/layout/`

| आइकन | स्क्रीन (Java) | दिखावट (XML) | डेटा / सामान की सूची |
|---|---|---|---|
| होम (6 आइकन) | `MainActivity.java` | `activity_main.xml` | — |
| 🛒 किराना | `KiranaActivity.java` | `activity_kirana.xml` | `KiranaCatalog.java` (300+ सामान), सेव: `KiranaStore.java` |
| 💍 मैरिज | `MarriageActivity.java` | `activity_event.xml` | `MarriageData.java` |
| 🏠 होम राशन | `HomeRationActivity.java` | `activity_event.xml` | `HomeRationData.java` |
| 🙏 भोग | `BhogActivity.java` | `activity_event.xml` | `BhogData.java` |
| ⛺ टेंट हाउस | `TentActivity.java` | `activity_tent.xml` | `TentData.java` |
| 🍲 आराधना की रसोई | `RecipesActivity.java`, `RecipeDetailActivity.java` | `activity_recipes.xml`, `item_recipe.xml`, `activity_recipe_detail.xml`, `dialog_add_recipe.xml` | `RecipeData.java` (105 रेसिपी), सेव: `RecipeStore.java` |

मैरिज / होम राशन / भोग का साझा ढाँचा `EventBaseActivity.java` में है।

## साझा हिस्से
- `PriceUpdater.java` — 💰 नई प्राइस (GitHub की `prices.json` से रेट)
- `UpdateChecker.java` — ↻ अपडेट चेक (GitHub की `version.json` से)
- `Ui.java`, `Net.java`, `RowAdapter.java`, `AddItemDialog.java`, `EditDialog.java` — छोटे सहायक
- रंग: `res/values/colors.xml` • बटन/टाइल की शैली: `res/values/styles.xml` • गोल कोने/बैकग्राउंड: `res/drawable/`

## नया सामान या नई रेसिपी जोड़ना
- किराना: `KiranaCatalog.java` में `"नाम|इकाई|मात्रा|रेट"` की एक लाइन जोड़ें।
- रेसिपी: `RecipeData.java` में एक `add(l, ...)` लाइन जोड़ें (आईडी का नया नंबर रखें)।
- मैरिज/होम/भोग/टेंट: संबंधित `...Data.java` में एक `add(l, ...)` लाइन जोड़ें।
- या ऐप के अंदर "＋ नया" / "+ नई रेसिपी" बटन से जोड़ें (यह फ़ोन में सेव रहता है)।

## रिलीज़
`app/build.gradle.kts` में `versionCode` +1 और `versionName` बदलें, `version.json` में भी वही नंबर रखें, फिर GitHub पर पुश करें — Actions APK बनाकर Release में डाल देगा।
