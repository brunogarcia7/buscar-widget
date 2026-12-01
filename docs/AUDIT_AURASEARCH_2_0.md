# Auditoria comparativa — AuraSearch 2.0

Data: 2026-11-18

## Materiais analisados

- Código e APK publicados da versão `v1.3.0`.
- Delta local que eleva a versão a 1.3.1 e adiciona `Buscar apps (launcher)`.
- APK `dist/AuraSearch-2.0-PureWhite.apk` (versionName 1.3.1, tentativa Pure White).
- Pasta `AuraSearch_PureGlass_Design_Kit`, incluindo `LEIA-ME_Kiro.txt` e as seis pranchas PNG.

> Limitação: o APK 1.3.1 original não está no disco nem nos releases do GitHub. A referência binária disponível é v1.3.0; o incremento 1.3.1 foi auditado pelo diff do código-fonte local. Não houve inferência de resultados de execução para um APK ausente.

## Diagnóstico funcional

| Funcionalidade | Versão funcional 1.3.x | APK 2.0 Pure White | Situação |
|---|---|---|---|
| Pesquisa | Pesquisa web/interna/assistente; delta 1.3.1 adiciona `ACTION_ALL_APPS` | Preservada e ganhou query por voz | Preservar base 1.3.1 |
| Widget principal | `widget_buscar.xml`, sem erro `RemoteViewLayout` | `widget_aura.xml` falha no host | Quebrado: `<View>` não permitido em `RemoteViews` |
| Dock | Incluído, mas usa `<View>` puro | Continua igual | Quebrado; lint confirma |
| Pílula fina | Carrega e abre pesquisa | Continua carregando | Funcional, sem microfone |
| Redimensionamento | Metadados 3×1; adaptação limitada | Alterado para 4×1 e mínimo 200 dp | Regressão de tamanho |
| Transparência | Quatro estilos fixos e globais | Sem controle real; apenas Pure White | Incompleto |
| Pesquisa por voz | Ausente | Fluxo estático existe, mas o widget principal não carrega | Não utilizável; sem validação em dispositivo |
| Perfis visuais | Quatro estilos antigos | Apenas `PURE_WHITE` | Regressão; três perfis do kit ausentes |
| Atalhos | Não existem | Não existem | Não implementado |
| Pré-visualização | Layout funcional | Usa o layout inválido | Quebrada |
| Configuração individual | Global | Global | Não implementada |
| Persistência | `SharedPreferences` global | `SharedPreferences` global | Migrar por `appWidgetId` |

## Evidência do defeito principal

`./gradlew lintDebug`:

```text
BuscarWidgetProvider.kt:37: Error: @layout/widget_aura includes views not allowed in a RemoteView: View [RemoteViewLayout]
DockWidgetProvider.kt:21: Error: @layout/widget_dock includes views not allowed in a RemoteView: View [RemoteViewLayout]
```

A divisória de `widget_aura.xml` e a superfície de `widget_dock.xml` são elementos `<View>` puros. Devem ser substituídos por classes permitidas pelo host de `RemoteViews`.

## Arquitetura observada

```text
AppPickerActivity
  ├─ AppRepository: descobre alvos e cria Intents
  ├─ SearchConfig: SharedPreferences globais
  └─ broadcasts APPWIDGET_UPDATE

BuscarWidgetProvider ──PendingIntent──> SearchTrampolineActivity ──> app de busca
DockWidgetProvider     (decorativo)
ThinPillWidgetProvider ─PendingIntent──> SearchTrampolineActivity
VoiceSearchActivity ──RecognizerIntent──> AppRepository.buildSearchIntentWithQuery
```

É uma aplicação de módulo único (`:app`), XML Views, AppCompat e `RemoteViews`; não há ViewModel, banco local, serviços ou trabalho em background.

## Compatibilidade e segurança

- `minSdk=24`, `targetSdk=34`, `compileSdk=34`.
- Instala no Android 15, mas o target 34 ativa compatibilidade de plataforma; a migração para target 35 deve ser isolada e testada.
- APK v1.3.0 e tentativa 2.0 compartilham certificado SHA-256 `151c726e240408dd23d367cc96c16d535b9627633a1e1a442da3a881411c22d8`.
- Não há permissões perigosas. A permissão dinâmica vista no APK é adicionada pelo AndroidX para receivers internos.
- `RecognizerIntent` terceiriza a captura de áudio ao reconhecedor do sistema; não exige `RECORD_AUDIO` no AuraSearch.
- Não há testes unitários nem instrumentados.

## Limitações técnicas

- `RemoteViews` não suporta blur do wallpaper, shaders arbitrários nem animações contínuas.
- Transparência pode ser real por alpha/drawables; blur deve ser aproximado com gradientes, bordas e níveis de opacidade.
- O launcher decide células e posição. O app reage a `OPTION_APPWIDGET_MIN/MAX_WIDTH/HEIGHT`, mas não força 200×40 dp exatos.
- O Motorola Launcher expõe `ACTION_ALL_APPS`, mas não uma API pública garantida para preencher sua busca interna com uma query de voz.

## Avaliação visual do Design Kit

As dimensões válidas são estados responsivos do mesmo componente:

- Compacto: 200×40 dp
- Pequeno: 240×48 dp
- Médio: 280×56 dp
- Grande: 320×72 dp
- Icon Only: 72×72 ou 80×80 dp

Os perfis exigidos são Pure White, Frosted Glass, Silver Premium e Icon Only. A implementação deve usar formas, gradientes, vetores e recursos nativos; as pranchas não serão usadas como fundos.

Princípios aplicados:

- `liquid-glass.md › The two layers`: vidro pertence à camada funcional, não ao conteúdo inteiro.
- `liquid-glass.md › Review checklist`: transparência precisa de fallback opaco e contraste suficiente.
- `widgets.md › Choosing margins and padding`: margens de referência de 16 pt, ou 11 pt para agrupamentos compactos.
- `widgets.md › Displaying text in widgets`: texto mínimo de 11 pt e fonte do sistema.
- `accessibility.md › Mobility`: alvos padrão de 44×44 pt, mínimo de 28×28 pt.
- `motion.md › Best practices`: movimento breve, funcional e opcional; sem animações contínuas no widget.

## Verificações executadas

- `apksigner verify --print-certs`: assinaturas equivalentes.
- `aapt2 dump badging/permissions/xmltree`: pacote, SDKs, providers, activities e queries conferidos.
- JADX: classes e recursos de ambos os APKs disponíveis comparados.
- `lintDebug`: falhou com 2 erros `RemoteViewLayout` e 48 warnings.
- `testDebugUnitTest`: não existem arquivos de teste; execução paralela foi interrompida e será repetida sequencialmente após a correção.
- `assembleDebug assembleRelease`: execução paralela sofreu contenção/timeout; será repetida sequencialmente.

## Decisão

A tentativa 2.0 não será promovida. A implementação partirá da base funcional 1.3.x, reaplicará o incremento 1.3.1 e introduzirá os recursos em fatias pequenas, com lint e build verdes em cada checkpoint.
