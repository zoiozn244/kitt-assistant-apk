<div align="center">
  <img src="docs/assets/kitt-banner.svg" alt="KITT Assistant — scanner vermelho animado" width="100%" />
  <br />
  <img src="https://readme-typing-svg.demolab.com?font=Orbitron&weight=600&size=18&duration=2800&pause=900&color=FF5267&center=true&vCenter=true&repeat=true&width=620&height=42&lines=Uma+interface+Android+para+um+assistente+de+IA;Projeto+em+desenvolvimento+com+Kotlin" alt="Uma interface Android para um assistente de IA" />
  <br />
  <a href="https://github.com/zoiozn244/kitt-assistent-apk/actions/workflows/build-apk.yml"><img src="https://github.com/zoiozn244/kitt-assistent-apk/actions/workflows/build-apk.yml/badge.svg" alt="Build do APK" /></a>
  <img src="https://img.shields.io/badge/Kotlin-1.9.20-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 1.9.20" />
  <img src="https://img.shields.io/badge/Android-min%20API%2024-3DDC84?logo=android&logoColor=white" alt="Android API 24 ou superior" />
  <img src="https://img.shields.io/badge/Gradle-8.11.1-02303A?logo=gradle&logoColor=white" alt="Gradle 8.11.1" />
</div>

<br />

> 🚘 **KITT Assistant** é um app Android em Kotlin que transforma fala em uma pergunta para Gemini ou OpenAI e lê a resposta em voz alta. Configure sua chave de API, toque em **Ouvir** e fale em português; o app abre o reconhecedor de voz do dispositivo, consulta o provedor escolhido pelo formato da chave e mostra e pronuncia a resposta.

<p align="center">
  <a href="#-funcionalidades"><img src="https://img.shields.io/badge/FUNCIONALIDADES-171923?style=for-the-badge" alt="Funcionalidades" /></a>
  <a href="#-comece-aqui"><img src="https://img.shields.io/badge/COMECE%20AQUI-171923?style=for-the-badge" alt="Comece aqui" /></a>
  <a href="#-gerar-o-apk"><img src="https://img.shields.io/badge/GERAR%20APK-171923?style=for-the-badge" alt="Gerar APK" /></a>
  <a href="#-tecnologias"><img src="https://img.shields.io/badge/STACK-171923?style=for-the-badge" alt="Tecnologias" /></a>
</p>

<div align="center">
  <img src="docs/assets/kitt-hud.svg" alt="Painel visual conceitual do KITT Assistant, com scanner vermelho animado" width="100%" />
  <br />
  <sub>◉ PAINEL CONCEITUAL · A VOZ USA O RECONHECEDOR DO DISPOSITIVO</sub>
</div>

<br />

<div align="center">
  <b>◉ SYSTEM STATUS</b> &nbsp; ━━━━━━━━━━━━━ &nbsp; <b>◉ VOICE CHANNEL</b> &nbsp; ━━━━━━━━━━━━━ &nbsp; <b>◉ AI LINK</b><br />
  <code>READY</code> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; <code>VOICE → TEXT</code> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; <code>GEMINI / OPENAI</code>
</div>

<br />

## ✨ Funcionalidades

| Recurso | Estado | O que faz hoje |
|---|---|---|
| 🔑 Configuração de chave | ✅ Disponível | Salva e recupera a chave localmente no dispositivo. |
| 🧭 Identificação do provedor | ✅ Disponível | Reconhece chaves Gemini (`AIza…`/`AQ.…`) e OpenAI (`sk-…`). |
| 🎙️ Entrada de voz | ✅ Disponível | Solicita permissão de microfone e abre o reconhecedor do Android em português (Brasil). |
| 🤖 Resposta da IA | ✅ Disponível | Envia a transcrição para Gemini 3.8 Flash ou OpenAI Responses e mostra a resposta. |
| 🔊 Resposta falada | ✅ Disponível | Lê a resposta usando a síntese de voz do dispositivo. |

## 🚀 Comece aqui

### Requisitos

- Android Studio com suporte a projetos Android/Kotlin
- JDK 17
- Android SDK Platform 34
- Gradle 8.11.1 disponível no terminal para usar o comando abaixo

> Este repositório ainda não inclui o Gradle Wrapper (`gradlew`).

### Abrir o projeto

1. Clone o repositório:

   ```bash
   git clone https://github.com/zoiozn244/kitt-assistent-apk.git
   cd kitt-assistent-apk
   ```

2. Abra a pasta no Android Studio e aguarde a sincronização do Gradle.
3. Execute a configuração **app** em um emulador ou dispositivo Android.

4. Abra **API Key**, salve uma chave Gemini ou OpenAI e permita o acesso ao microfone quando solicitado.
5. Toque em **Ouvir**, fale e aguarde a transcrição e a resposta.

## 📦 Gerar o APK

Na raiz do projeto, execute:

```bash
gradle assembleDebug
```

O APK de depuração será gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Também é possível baixar o artefato **kitt-overlay-debug-apk** na execução mais recente do [workflow Build KITT Overlay APK](https://github.com/zoiozn244/kitt-assistent-apk/actions/workflows/build-apk.yml), quando ela terminar com sucesso.

## 🧰 Tecnologias

- **Kotlin** para a lógica do app
- **Android SDK 34**, com suporte mínimo a **Android 7.0 (API 24)**
- **AndroidX AppCompat** e **Core KTX**
- **Material Components** para os componentes visuais
- **OkHttp** para chamadas às APIs Gemini e OpenAI
- **Reconhecimento de voz** e **TextToSpeech** do Android
- **GitHub Actions** para gerar o APK de depuração

## 🔐 Sobre a chave de API

A chave é armazenada nas preferências locais do app (`SharedPreferences`), sem criptografia nesta versão. A fala reconhecida é enviada ao provedor correspondente à chave; a resposta recebida é exibida e falada pelo dispositivo. O uso da API pode ter cobrança separada do ChatGPT e depende dos créditos/configuração da conta do provedor. Não inclua chaves reais em capturas de tela, commits ou relatórios de erro.

## 🗺️ Próximos passos

- Proteger as credenciais armazenadas no dispositivo.
- Permitir configurar um modelo e endpoints OpenAI compatíveis.
- Guardar o contexto da conversa entre perguntas.
- Adicionar uma demonstração visual do app.

## 🤝 Contribuições

Contribuições são bem-vindas! Abra uma issue para discutir uma mudança maior ou envie um pull request com uma descrição clara do que foi alterado.

<div align="center">
  <sub>Feito com ❤️ e um scanner vermelho para quem curte tecnologia automotiva.</sub>
</div>
