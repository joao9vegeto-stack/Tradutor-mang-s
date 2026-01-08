# Tradutor Mangás: site/pdf

## 📱 Descrição

Aplicativo Android nativo para tradução automática de histórias em quadrinhos (mangás, HQs, manhuas, webtoons). O app detecta balões de diálogo, extrai o texto usando OCR, traduz para o idioma desejado e renderiza as traduções de forma inteligente sobre a imagem original.

## ✨ Funcionalidades

### 🔄 Fluxos Principais
- **Tradução via URL**: Carregue páginas de mangá diretamente de sites
- **Tradução via PDF**: Selecione arquivos PDF locais e converta automaticamente

### 🤖 Tecnologias de IA
- **Detecção de Balões**: Algoritmo customizado para identificar balões de diálogo
- **OCR Multilíngue**: Google ML Kit Text Recognition
- **Detecção de Idioma**: ML Kit Language Identification
- **Tradução Neural**: Integração com Google Translate API e DeepL API
- **Renderização Inteligente**: Sobreposição de texto traduzido com ajuste automático

### 🌍 Idiomas Suportados
- Inglês (EN)
- Português (PT)
- Espanhol (ES)
- Francês (FR)
- Alemão (DE)
- Japonês (JA)
- Coreano (KO)

## 🏗️ Arquitetura

O projeto segue os princípios de **Clean Architecture** e **MVVM**:

```
📦 app
├── 📂 data
│   ├── 📂 models          # Modelos de dados
│   ├── 📂 repository      # Repositórios
│   └── 📂 api             # Clientes de API
├── 📂 domain
│   ├── 📂 usecase         # Casos de uso
│   └── 📂 model           # Modelos de domínio
├── 📂 presentation
│   ├── 📂 viewmodel       # ViewModels
│   ├── 📂 adapter         # Adapters
│   └── MainActivity.kt    # Activities
├── 📂 ml
│   ├── BalloonDetector.kt # Detecção de balões
│   └── TextRecognizer.kt  # OCR
├── 📂 util                # Utilitários
└── 📂 di                  # Injeção de dependências
```

## 🛠️ Tecnologias Utilizadas

### Core
- **Kotlin**: Linguagem principal
- **Android SDK 24+**: Compatível com 94% dos dispositivos

### Bibliotecas Principais
- **Hilt**: Injeção de dependências
- **Coroutines**: Programação assíncrona
- **LiveData & ViewModel**: Arquitetura reativa
- **View Binding**: Binding de views type-safe

### ML & AI
- **ML Kit Text Recognition**: OCR
- **ML Kit Language ID**: Detecção de idioma
- **TensorFlow Lite**: Framework de ML
- **Google Translate API**: Tradução
- **DeepL API**: Tradução alternativa

### Networking & Data
- **Retrofit**: Cliente HTTP
- **OkHttp**: Networking
- **Room**: Banco de dados local
- **Gson**: Serialização JSON

### Image Processing
- **Coil**: Carregamento de imagens
- **PDFBox Android**: Processamento de PDF
- **Jsoup**: Web scraping
- **PhotoView**: Zoom e pan de imagens

## 🚀 Setup do Projeto

### Pré-requisitos
- Android Studio Arctic Fox ou superior
- JDK 17
- Android SDK 34
- Gradle 8.1+

### Instalação

1. **Clone o repositório**
```bash
git clone <repository-url>
cd tradutormanga
```

2. **Configure as API Keys**

Crie um arquivo `gradle.properties` na raiz do projeto:

```properties
GOOGLE_TRANSLATE_API_KEY=your_google_translate_api_key_here
DEEPL_API_KEY=your_deepl_api_key_here
```

Para obter as chaves:
- Google Translate: https://cloud.google.com/translate/docs/setup
- DeepL: https://www.deepl.com/pro-api

3. **Sincronize o Gradle**
```bash
./gradlew build
```

4. **Execute o app**
- Conecte um dispositivo Android ou inicie um emulador
- Clique em "Run" no Android Studio

## 📋 Permissões Necessárias

O aplicativo requer as seguintes permissões:

- `INTERNET`: Para carregar imagens de URLs e fazer chamadas de API
- `READ_EXTERNAL_STORAGE` (API < 33): Para acessar arquivos PDF
- `READ_MEDIA_IMAGES` (API >= 33): Para acessar imagens
- `ACCESS_NETWORK_STATE`: Para verificar conectividade

## 🎯 Como Usar

### Traduzir via URL

1. Abra o app e clique em **"Traduzir via URL"**
2. Digite a URL da página do mangá/HQ
3. Selecione o idioma de destino
4. Aguarde o processamento
5. Visualize as páginas traduzidas com zoom e scroll

### Traduzir via PDF

1. Clique em **"Traduzir PDF"**
2. Selecione um arquivo PDF do seu dispositivo
3. Selecione o idioma de destino
4. Aguarde a conversão e processamento
5. Navegue pelas páginas traduzidas

### Funcionalidades da Tela de Visualização

- **Pinch to Zoom**: Amplie e reduza as páginas
- **Scroll**: Navegue entre páginas
- **Toggle Tradução**: Mostre/oculte as traduções
- **Configurações**: Ajuste tamanho da fonte e opacidade

## 🧪 Testes

### Executar Testes Unitários
```bash
./gradlew test
```

### Executar Testes Instrumentados
```bash
./gradlew connectedAndroidTest
```

## 📦 Build para Produção

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

O APK será gerado em: `app/build/outputs/apk/release/`

## 🔧 Configurações Avançadas

### Ajustar Parâmetros de Detecção

Edite `util/Constants.kt`:

```kotlin
const val MIN_BALLOON_CONFIDENCE = 0.5f  // Confiança mínima de detecção
const val MAX_IMAGE_DIMENSION = 2048     // Dimensão máxima da imagem
```

### Personalizar Renderização

Ajuste os parâmetros em `domain/usecase/RenderTranslationUseCase.kt`

## 🐛 Troubleshooting

### Problema: "No balloons detected"
**Solução**: Ajuste `MIN_BALLOON_CONFIDENCE` ou melhore a qualidade da imagem

### Problema: "Translation API error"
**Solução**: Verifique se as API keys estão configuradas corretamente

### Problema: "Out of memory"
**Solução**: Reduza `MAX_IMAGE_DIMENSION` em Constants.kt

## 🤝 Contribuindo

Contribuições são bem-vindas! Por favor:

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto é fornecido como está, sem garantias. Use por sua conta e risco.

## 👥 Autores

- Desenvolvido como projeto de demonstração de aplicativo Android com ML

## 🙏 Agradecimentos

- Google ML Kit pela excelente biblioteca de OCR
- TensorFlow Lite pela framework de ML
- Comunidade Android pela documentação e suporte

## 📞 Suporte

Para problemas, sugestões ou dúvidas:
- Abra uma issue no GitHub
- Entre em contato com o time de desenvolvimento

## 🗺️ Roadmap

### v1.1 (Futuro)
- [ ] Suporte a mais idiomas
- [ ] Modelo customizado de detecção de balões com TensorFlow
- [ ] Cache offline de traduções
- [ ] Compartilhamento de páginas traduzidas
- [ ] Modo escuro completo
- [ ] Histórico de traduções

### v1.2 (Futuro)
- [ ] Tradução em tempo real via câmera
- [ ] Suporte a legendas de vídeo
- [ ] Exportação de PDF traduzido
- [ ] Integração com leitores de mangá populares

## 📊 Status do Projeto

✅ **v1.0 - MVP Completo**
- Detecção de balões ✅
- OCR multilíngue ✅
- Tradução via API ✅
- Renderização inteligente ✅
- UI completa ✅
- Fluxos de URL e PDF ✅

---

**Nota**: Este é um projeto educacional/demonstrativo. Para uso em produção, considere otimizações adicionais e testes extensivos.
