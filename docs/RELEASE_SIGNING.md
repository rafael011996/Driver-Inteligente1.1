# Assinatura local da versão estável

O APK principal `br.com.nexo.driver` usa a chave local `driver-inteligente-release.jks` e as
credenciais privadas de `keystore.properties`. Os dois arquivos são ignorados pelo Git.

O pacote de desenvolvimento usa `br.com.nexo.driver.debug`. Assim, testes instrumentados podem
instalar e remover o APK de teste sem desinstalar a versão estável do aparelho.

## Cuidados obrigatórios

- Faça backup seguro de `driver-inteligente-release.jks` e `keystore.properties`.
- Nunca envie esses arquivos ao GitHub, por e-mail ou em mensagens.
- Perder a chave impede publicar atualizações assinadas sobre a versão instalada.
- Para distribuição pública, mantenha ao menos duas cópias criptografadas em locais separados.

## Build e verificação

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleRelease
```

O APK assinado será criado em `app/build/outputs/apk/release/app-release.apk`.

Para repetir apenas as fixtures visuais sem reinstalar o aplicativo principal:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\run-visual-fixtures.ps1
```

## Publicação automática (GitHub Actions)

A cada push na `main`, o workflow compila o APK assinado e publica uma Release `v1.1.N`
(versionCode = 100 + N). Para isso, cadastre em *Settings → Secrets and variables → Actions*:

- `KEYSTORE_BASE64`: o `.jks` em Base64 (PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("driver-inteligente-release.jks")) | Set-Clipboard`);
- `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`: os mesmos valores do `keystore.properties`.

Sem esses segredos a etapa é ignorada. O atualizador do app só instala APKs assinados com esta
mesma chave, então ela não pode mudar entre versões.
