# Color TV-Game 6 Emulator — Android (SDK 30)

Projeto Android nativo em Kotlin.

## Configuração Android
- `compileSdk = 30`
- `targetSdk = 30`
- `minSdk = 23`
- Android Gradle Plugin 7.4.2
- Kotlin 1.8.22
- Gradle 7.6.4
- Java 17 na compilação automática

## Funcionalidades
- Três jogos: Tennis, Volleyball e Hockey.
- Modos Singles e Doubles.
- Em Doubles, duas raquetes por lado.
- Rede central no Volleyball, balizas reduzidas no Hockey.
- Pontuação, colisões, controlos táteis e visual CRT.
- GitHub Actions incluído para compilar o APK na nuvem.

## Fidelidade técnica
A Color TV-Game 6 original usa lógica dedicada Mitsubishi (LSI), sem CPU/ROM convencional. Este projeto implementa um modelo comportamental das regras observáveis; não é uma simulação transistor-a-transistor nem ciclo-a-ciclo do chip original.

## Compilar usando o GitHub no Android
1. Crie um repositório GitHub vazio.
2. Extraia este ZIP no telemóvel.
3. No repositório, use **Add file > Upload files** e carregue os ficheiros e pastas extraídos, incluindo a pasta `.github`.
4. Faça **Commit changes**.
5. Abra o separador **Actions** do repositório.
6. Escolha **Build Color TV-Game 6 Android APK (SDK 30)** e toque em **Run workflow** (ou aguarde pela compilação após o commit).
7. Quando terminar, abra a execução e descarregue o artefacto `ColorTVGame6-Android-APK-SDK30`.

O APK de depuração será criado em `app/build/outputs/apk/debug/app-debug.apk`.
