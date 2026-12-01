# Tarefas — AuraSearch 2.0 Pure Glass

## Fase B — Recuperação da base e contratos

### Task 1: Preservar tentativa 2.0 e restaurar base 1.3.1
**Arquivos:** Git branch; fontes Kotlin/XML existentes
**Aceitação:**
- Tentativa atual recuperável numa branch
- Main baseada em v1.3.0 com o delta `ACTION_ALL_APPS` da 1.3.1
- Pacote e assinatura inalterados
**Verificação:**
- [x] `git status` conhecido; alterações da fase atual identificadas
- [x] comparação de assinatura documentada

### Task 2: Corrigir layouts RemoteViews e adicionar testes de contrato
**Arquivos:** layouts dos widgets, providers, `app/src/test/...`
**Aceitação:**
- Nenhum layout de widget usa View não permitido
- Widget principal, fino e dock preservados sem erro de inflação
- Teste impede reintrodução de View incompatível
**Verificação:**
- [x] `./gradlew testDebugUnitTest`
- [x] `./gradlew lintDebug`
- [x] `./gradlew assembleDebug`

## Fase C–D — Pure White e personalização real

### Task 3: Persistir configuração por appWidgetId
**Arquivos:** repositório de preferências, providers, Activity de configuração
**Aceitação:**
- Cada instância mantém perfil, transparência e alvo próprios
- Preferências globais antigas migram sem perda
- Remoção do widget limpa apenas sua configuração
**Verificação:**
- [x] testes de múltiplos IDs e migração
- [x] build e lint verdes

### Task 4: Implementar Pure White responsivo e prévia
**Arquivos:** layouts por estado, drawables, provider, picker/config activity
**Aceitação:**
- Estados 200×40, 240×48, 280×56 e 320×72 guiados pelo espaço real
- Lupa, texto, divisor e microfone seguem o kit
- Preview usa os mesmos recursos do widget
- Transparência/borda/sombra alteram resultado real
**Verificação:**
- [x] testes de seleção de layout por largura (WidgetSizeStateTest)
- [x] contrato RemoteViews cobre os layouts aura
- [x] APK release assinado gerado para teste no Motorola
- [ ] teste visual no Motorola (requer dispositivo)

## Fase E — Ações

### Task 5: Integrar pesquisa por voz estável
**Arquivos:** VoiceSearchActivity, AppRepository, provider, manifesto
**Aceitação:**
- Microfone abre RecognizerIntent
- Texto reconhecido é enviado ao alvo compatível
- Indisponibilidade/cancelamento tratados
- Sem permissão desnecessária
**Verificação:**
- [x] teste de construção da URL de busca (SearchQueryUrlTest)
- [x] activity de voz registrada; query RECOGNIZE_SPEECH declarada
- [ ] teste manual no Motorola (requer dispositivo)

### Task 6: Implementar atalhos de apps instalados
**Arquivos:** picker, persistência, provider/layout responsivo
**Aceitação:**
- Usuário escolhe atalhos reais
- Ícones vêm do PackageManager
- App desinstalado é tratado
- Densidade do widget permanece adequada
**Verificação:**
- [ ] testes de seleção/serialização
- [ ] teste manual de clique

## Fase F–H — Perfis, qualidade e entrega

### Task 7: Implementar Frosted, Silver Premium e Icon Only
**Arquivos:** drawables, layouts, perfis, preview
**Aceitação:**
- Quatro perfis no mesmo widget principal
- Nenhum perfil é apenas decorativo ou quebrado
- Contraste e alvos de toque respeitados
**Verificação:**
- [x] lint RemoteViews sem erros (nenhum `RemoteViewLayout` no report)
- [x] `GlassProfileTest` cobre os 4 perfis; `RemoteViewsLayoutContractTest` inclui `widget_aura_icon`
- [x] `testDebugUnitTest`, `lintDebug`, `assembleDebug`, `assembleRelease` verdes com os 4 perfis
- [ ] teste individual de cada perfil no Motorola (requer dispositivo)

### Task 8: Compatibilidade Android 15, otimização e entrega
**Arquivos:** Gradle, manifesto, testes, documentação, CI
**Aceitação:**
- Target 35 avaliado/migrado sem regressão
- Debug e release assinados gerados
- Relatórios de testes e limitações atualizados
- Atualização instala sobre versões anteriores
**Verificação:**
- [x] target/compileSdk migrados para 35 (Android 15); minSdk 24 mantido
- [x] edge-to-edge tratado por WindowInsets na AppPickerActivity
- [x] R8 endurecido (GlassProfile + VoiceSearchActivity protegidos; validado no mapping)
- [x] `./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease`
- [x] `apksigner verify --print-certs` (SHA-256 igual à v1.3.0 → update por cima)
- [ ] validar visualmente edge-to-edge no Motorola Edge 30 Ultra (requer dispositivo)
