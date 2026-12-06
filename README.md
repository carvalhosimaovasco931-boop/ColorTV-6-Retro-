# Color TV-Game 6 Emulator — Android

Projeto Android nativo em Kotlin.

## Funcionalidades
- Três jogos documentados: Tennis, Volleyball e Hockey.
- Modos Singles e Doubles.
- Em Doubles, duas raquetes por lado.
- Rede central no Volleyball, balizas reduzidas no Hockey.
- Pontuação, colisões, controlos táteis e visual CRT.
- GitHub Actions incluído para compilar o APK na nuvem.

## Fidelidade técnica
A Color TV-Game 6 original usa lógica dedicada Mitsubishi (LSI), sem CPU/ROM convencional. Este projeto implementa um modelo comportamental das regras observáveis; não é uma simulação transistor-a-transistor nem ciclo-a-ciclo do chip original. Para chegar a esse nível seriam necessários esquemas e documentação interna detalhada do LSI.

## Compilar no GitHub
1. Crie um repositório.
2. Extraia o conteúdo do ZIP e carregue todos os ficheiros para a raiz do repositório (incluindo `.github`).
3. Abra Actions > Build Color TV-Game 6 Android APK > Run workflow.
4. Descarregue o artefacto `ColorTVGame6-Android-APK`.

Requisitos da compilação: Java 17, Android SDK 35 e Gradle 8.9.
