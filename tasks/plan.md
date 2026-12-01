# Plano — AuraSearch 2.0 Pure Glass

## Objetivo

Evoluir a base funcional 1.3.1 sem reconstruir o app, mantendo pacote, assinatura e pesquisa. Corrigir primeiro os contratos de `RemoteViews`; depois introduzir configuração por instância, Pure White, voz, atalhos e os demais perfis.

## Dependências

```text
Base 1.3.1 restaurada
  └─ Contratos RemoteViews válidos + testes
      └─ Configuração por appWidgetId
          └─ Pure White responsivo + preview
              ├─ Transparência/borda/sombra reais
              ├─ Busca por voz
              └─ Atalhos instalados
                  └─ Frosted / Silver / Icon Only
                      └─ Android 15 + otimização + entrega
```

## Decisões técnicas

- Base principal: tag v1.3.0 + delta auditado 1.3.1 (`ACTION_ALL_APPS`).
- A tentativa Pure White atual será preservada numa branch de segurança antes da restauração.
- Layouts de widget usarão apenas classes aceitas por `RemoteViews`.
- Perfis serão dados/configuração do mesmo provider principal, não providers independentes.
- Configuração será persistida por `appWidgetId`, com fallback e migração das preferências globais.
- Responsividade usará as opções do `AppWidgetManager`; dimensões do kit são estados, não tamanhos forçados.
- Transparência será aplicada por recursos/alpha realmente suportados. Blur real do wallpaper não será prometido.
- Voice search usa `RecognizerIntent`, sem serviço nem permissão de microfone própria.
- Atalhos usam ícones e launch intents dos apps instalados.
- O Dock e a Pílula Fina são compatibilidade legada; não serão confundidos com os quatro perfis do widget principal.

## Riscos

- Motorola Launcher pode arredondar tamanhos para a grade e ignorar dimensões desejadas.
- `ACTION_ALL_APPS` não aceita query de voz e não é universal em outros launchers.
- Recursos de borda/glow muito complexos podem falhar no host; lint e testes de inflação serão gates.
- O APK 1.3.1 original está ausente; a referência binária é v1.3.0 e o delta 1.3.1 é preservado por código.

## Checkpoints

- Após tarefas 1–2: `testDebugUnitTest`, `lintDebug`, `assembleDebug`.
- Após tarefas 3–4: APK Pure White para teste no Motorola.
- Após tarefas 5–6: testes de voz, atalhos e múltiplas instâncias.
- Após tarefas 7–8: suíte completa, APKs e relatório final.
