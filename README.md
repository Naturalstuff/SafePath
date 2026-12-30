## SafePath
SafePath is an Android app that helps users find hospitals near downtown
Toronto, view their details and locations on a map, and save places for
later. The search uses a fixed downtown Toronto location.
Features
•	Nearby Hospitals displays live Geoapify results.
•	Hospital Details shows the selected hospital’s name and address and
o	lets the user save it.
•	Saved Places retrieves the user’s saved hospitals from Firestore.
•	Safety Map displays hospital locations as pins on Google Maps.
How it works
SafePath uses Kotlin, Jetpack Compose, and MVVM. The Compose screens observe
UI state from `SafePlaceViewModel` through `StateFlow`. The ViewModel uses
coroutines to call `SafePlaceRepository`, which handles Geoapify requests
and Firestore operations.
Retrofit and Gson fetch and parse the Geoapify Places API response from
`GET /v2/places`. Firebase Anonymous Authentication identifies each user.
Saved hospital records are stored at `users/{uid}/savedPlaces/{placeId}`.
Configure and run
1.	Clone this repository and open `FinalProjectFall26` in Android Studio.
2.	Register my Android app in the Firebase project using the application ID
A.	Download `google-services.json` and
B.	place it in `FinalProjectFall26/app/`.
3.	Enable Anonymous Authentication and Cloud Firestore. Configure Firestore
A.	rules so (later to be added: signed-in) users can only access their own saved places.
4.	Obtained a Geoapify API key and a Google Maps key for Maps SDK for Android from Google Maps Platform and Geoapify.
A.	Restrict the Maps key to the Android package and the SHA-1 fingerprint
B.	of the signing certificate used for my build.
5.	Add the keys to `FinalProjectFall26/local.properties`:
```properties
GEOAPIFY_API_KEY =my_geoapify_key
MAPS_API_KEY=my_google_maps_key
```
6.	Sync Gradle and run the `app` configuration on an:
1.	emulator with Google Play services.
2.	Android device
Both worked 
