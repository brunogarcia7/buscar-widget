# ===== Regras de ProGuard/R8 do Buscar Widget =====

# Componentes declarados no Manifest são instanciados por nome pelo sistema.
# Mantê-los evita que o R8 os remova/renomeie e quebre o widget.
-keep class com.example.buscarwidget.BuscarWidgetProvider { *; }
-keep class com.example.buscarwidget.DockWidgetProvider { *; }
-keep class com.example.buscarwidget.ThinPillWidgetProvider { *; }
-keep class com.example.buscarwidget.SearchTrampolineActivity { *; }
-keep class com.example.buscarwidget.AppPickerActivity { *; }
# Instanciada por nome pelo sistema (declarada no Manifest) ao abrir a voz.
-keep class com.example.buscarwidget.VoiceSearchActivity { *; }

# Enums persistidos por NOME (enum.name) e lidos com valueOf().
# Ofuscar os nomes das constantes quebraria a leitura das preferências salvas:
# WidgetStyle (widgets legados) e GlassProfile (perfis Pure Glass 2.0).
-keepclassmembers enum com.example.buscarwidget.WidgetStyle {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepnames class com.example.buscarwidget.WidgetStyle

-keepclassmembers enum com.example.buscarwidget.GlassProfile {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepnames class com.example.buscarwidget.GlassProfile

# AppWidgetProvider é um BroadcastReceiver; preserve o construtor padrão.
-keepclassmembers class * extends android.appwidget.AppWidgetProvider {
    public <init>();
}
