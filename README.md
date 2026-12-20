<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:ad6894b2b0ba1c5b6e36e3034f436105a9846d6651ed26e06fd616ee50fb7931 -->

# FC Auto Experimental

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:58875ddb8d136b831abdfefcaa3e2b8f91ae88c6a03f500b837ed848463cb6ef -->

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:c783778ec118dc97b407bd4217cd4e521f11fa66c1d9775c7d9b8272fa353c89 -->

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:7ad502f63bc20cb6b406bf12c662a04cb6e4ceeda864062245d3fd8233fc5c4d -->

An experimental Android controller for FC Mobile. Attacking touches and mode detection were adjusted to the supplied Samsung A12 screenshots; defensive touch positions remain unchanged. The optional trained steering model uses 77 automatically inferred joystick positions from one video clip and falls back to standard steering on the supplied attacking screenshot. It has not been validated in a game. It does not learn passing, shooting, defense, tactics or outcomes, and cannot reproduce the player's full style or guarantee wins.

<!-- /coderabbit-ai-generated:v1 -->

<!-- /coderabbit-ai-generated:v1 -->

<!-- /coderabbit-ai-generated:v1 -->

## Use

1. Install the signed experimental APK on Android 8 or newer and open it. FC Mobile must already be installed.
2. Tap **Enable control service**, enable **FC Auto controls** in Android Accessibility settings, and return to the app. This grants the app permission to perform touches.
<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:ee604dffe1447a4972ce76baeeb58ee7fcd1a4ccfe8fabffd08a4519e6f31e6e -->

3. Choose the direction of attack. <!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:be47ef8307190de61cde5b976090f76280a378d0926a747b3412690c8aa53e4d -->

Optionally enable **Experimental trained steering** when attacking right; the existing steering is used when attacking left or if a coarse screen-color check fails.

<!-- /coderabbit-ai-generated:v1 --> Tap **Start and open FC Mobile**, and accept the screen-sharing prompt for the entire screen. Start a match using the normal button layout.

<!-- /coderabbit-ai-generated:v1 -->
4. To stop, tap **Stop** in the persistent notification or return to the app and tap **Stop autoplay**. Disable the accessibility service in Android settings when finished.

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:9dcdc2bb552d8b0752000d6eb8a806c2cfcbe21a399d4824d4f014a917fd58c6 -->

The optional steering model is disabled by default. It was trained on one 60-second reference clip with automatically inferred joystick labels (77 training frames, 30 held out and a two-second gap). Its held-out joystick error was lower than the fixed steering baseline on that clip; this does not establish that it plays better. Passing and shooting remain rule-based and defense is unchanged.

The prototype processes frames locally; it has no network permission.

<!-- /coderabbit-ai-generated:v1 --> It only sends gestures while the FC Mobile app is the active window and the expected controls and player marker are recognized. It will not act reliably with different layouts, display scaling, game updates, capture restrictions or colors. Select the other attack direction after the sides change.

## Build

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:f32f87c2afa3ef73a47af0547a37d6600507d59af192e6fd01a2dd060e238efa -->

The optional model can be reproduced from a locally supplied 854×480 reference clip using `python training/train_steering.py <clip> --output app/src/main/java/com/fcautoplay/SteeringWeights.java` after installing `training/requirements.txt`. Video is not bundled with the repository.

Install Android SDK platform 35 and build tools 35.0.0, and Java 17.

<!-- /coderabbit-ai-generated:v1 --> With `ANDROID_HOME` pointing to the SDK, run `bash scripts/build-apk.sh`. <!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:a2b8167c2ab277d58bc1041058b85a803980894c84d2a95b7e46ad5308870386 -->

The signed development APK is written to `build/fc-auto-experimental.apk`; the local signing key is kept in `workspace-context/private/` outside the repository. Set `FC_AUTO_KEYSTORE` to override its location. Keep the signing key to allow future app updates.

<!-- /coderabbit-ai-generated:v1 -->


<!-- /coderabbit-ai-generated:v1 -->