# Driver Inteligente 1.1

Aplicativo Android local para ajudar motoristas a analisar ofertas visíveis da Uber e da 99. O app lê o card por `AccessibilityService` em modo somente leitura e usa OCR/MediaProjection como fallback. Ele calcula pagamento, R$/km, R$/hora, tempos, distâncias e nota do passageiro, aplica filtros configuráveis e mostra um overlay temporário em verde, amarelo ou vermelho.

## Recursos

- leitura local por acessibilidade e ML Kit OCR;
- overlay não interativo com quatro métricas configuráveis;
- fala “aceitar”, “analisar” ou “recusar corrida”;
- GPS opcional de sessão, sem histórico de rota;
- Destino Casa por raio, TSV offline, texto conservador e Geocoder Android assíncrono;
- temas claro, escuro e sistema, com três escalas de fonte;
- fixtures visuais Uber, Uber Radar, 99 e 99 Negocia;
- diagnóstico agregado de latência com objetivo abaixo de 1 segundo.

## Garantias

- `INTERNET` usada somente pelo atualizador do app (GitHub Releases), isolada no pacote `update/` e protegida por teste;
- sem `ACCESS_BACKGROUND_LOCATION`;
- acessibilidade somente para leitura;
- sem clique, gesto, aceite ou recusa automática;
- overlay com `FLAG_NOT_TOUCHABLE` e `FLAG_SECURE`;
- sem persistência de frames, OCR bruto, ofertas ou rota GPS;
- distância GPS somente em memória durante a sessão.

## Privacidade: o que pode sair do aparelho

O OCR (ML Kit) roda com o modelo embutido no APK, e leitura, parser, filtros e overlay são locais.
A permissão `INTERNET` existe apenas para o atualizador (seção abaixo). Nenhuma oferta, localização,
perfil ou imagem é enviada a lugar nenhum. Há uma exceção
precisa ficar clara: quando o endereço de destino de uma oferta não é resolvido pelo pacote TSV
offline, o **Geocoder do Android** pode ser usado. Em muitos aparelhos ele consulta serviços do
Google pela rede, fora do processo do app. Nesse caso, o texto do endereço pode sair do aparelho.
Para evitar isso, use o pacote offline de endereços (veja `docs/OFFLINE_ADDRESS_PACK.md`).

## Atualização do app

Em **Ajustes → Atualização do app** o Driver Inteligente consulta a última versão publicada nas
Releases do GitHub deste projeto, baixa o APK e o entrega ao instalador do Android, que pede a sua
confirmação. A verificação roda quando o app é aberto (no máximo a cada 6 horas) e pode ser
desligada. O que protege o processo:

- só `api.github.com` e hosts de download do GitHub, sempre por HTTPS (cada redirecionamento é conferido);
- o arquivo é conferido pelo SHA-256 informado pelo GitHub;
- o Android só instala o APK se ele for do mesmo pacote e assinado com a mesma chave do app instalado;
- todo código de rede fica em `update/`, e o teste `NetworkIsolationTest` falha se outro pacote usar rede.

Cada commit na `main` publica uma Release assinada (`v1.1.N`). Isso exige os segredos de assinatura
descritos em [docs/RELEASE_SIGNING.md](docs/RELEASE_SIGNING.md) e o repositório público.

## Requisitos

- Android Studio compatível com AGP 8.13.2;
- JDK 17;
- Android SDK 36;
- dispositivo Android 10/API 29 ou superior.

## Build e testes

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat lintRelease
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
```

Os testes conectados exigem aparelho autorizado no ADB:


```powershell
.\gradlew.bat connectedDebugAndroidTest
```

O APK release é gerado em `app/build/outputs/apk/release/app-release.apk`. Consulte [RELEASE_SIGNING.md](docs/RELEASE_SIGNING.md) para configuração de assinatura.

## Documentação

- [Revisão de arquitetura](ARCHITECTURE_REVIEW.md)
- [Implementação GPS, Casa e UI](docs/GPS_HOME_UI_IMPLEMENTATION_LOG.md)
- [Orquestração Codex](docs/CODEX_ORCHESTRATION.md)
- [Pacote offline de endereços](docs/OFFLINE_ADDRESS_PACK.md)

## Aviso

O Driver Inteligente apenas apresenta uma análise visual e falada. A decisão e qualquer ação nos aplicativos de transporte continuam exclusivamente com o motorista.
