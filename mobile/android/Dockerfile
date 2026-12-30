# Android build environment. Building it downloads the Android SDK, which is covered by Google's
# licence: https://developer.android.com/studio/terms - you accept it by setting the build arg.
FROM eclipse-temurin:25-jdk
ARG ACCEPT_ANDROID_SDK_LICENSES=no
ENV ANDROID_HOME=/opt/android-sdk
RUN test "$ACCEPT_ANDROID_SDK_LICENSES" = "yes" \
    || { echo "Set ACCEPT_ANDROID_SDK_LICENSES=yes in .env after reading the Android SDK licence."; exit 1; }
RUN apt-get update && apt-get install -y --no-install-recommends curl unzip && rm -rf /var/lib/apt/lists/*
RUN curl -fsSL -o /tmp/tools.zip https://dl.google.com/android/repository/commandlinetools-linux-17093898_latest.zip \
    && mkdir -p "$ANDROID_HOME/cmdline-tools" \
    && unzip -q /tmp/tools.zip -d "$ANDROID_HOME/cmdline-tools" \
    && mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest" \
    && rm /tmp/tools.zip \
    && yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --licenses >/dev/null \
    && "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platforms;android-37.2" "build-tools;37.0.0" "platform-tools"
WORKDIR /project
