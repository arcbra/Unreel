// SPDX-License-Identifier: GPL-3.0-or-later
package com.unreel.app.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unreel.app.data.DiagnosticLog
import com.unreel.app.data.UnreelPrefs
import com.unreel.app.rules.BlockRule
import com.unreel.app.rules.Rules
import com.unreel.app.service.UnreelAccessibilityService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                UnreelScreen()
            }
        }
    }
}

@Composable
fun UnreelScreen() {
    val context = LocalContext.current
    var serviceEnabled by remember { mutableStateOf(isServiceEnabled(context)) }

    // Al volver de los ajustes de Android, comprobamos de nuevo si el servicio está activo.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        serviceEnabled = isServiceEnabled(context)
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Unreel", style = MaterialTheme.typography.headlineLarge)
            Text("Usa Instagram y YouTube sin Reels ni Shorts.")

            ServiceStatusCard(serviceEnabled) {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }

            Text("Bloqueos", style = MaterialTheme.typography.titleMedium)
            Rules.all.forEach { rule -> RuleRow(rule) }

            Text("Para desarrolladores", style = MaterialTheme.typography.titleMedium)
            DiagnosticRow()
        }
    }
}

@Composable
private fun ServiceStatusCard(enabled: Boolean, onOpenSettings: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (enabled) {
                Text("✅ Unreel está activo", style = MaterialTheme.typography.titleMedium)
            } else {
                Text("⚠️ Unreel está desactivado", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Actívalo en Ajustes → Accesibilidad → Unreel. Si la opción sale en gris, " +
                        "ve a Ajustes → Aplicaciones → Unreel → menú ⋮ → \"Permitir ajustes restringidos\" " +
                        "y vuelve a intentarlo.",
                )
                Button(onClick = onOpenSettings) { Text("Abrir ajustes de accesibilidad") }
            }
        }
    }
}

@Composable
private fun RuleRow(rule: BlockRule) {
    val context = LocalContext.current
    var checked by remember { mutableStateOf(UnreelPrefs.isRuleEnabled(context, rule.id)) }
    SwitchRow(
        title = "${rule.appName}: ${rule.title}",
        subtitle = rule.description,
        checked = checked,
    ) {
        checked = it
        UnreelPrefs.setRuleEnabled(context, rule.id, it)
    }
}

@Composable
private fun DiagnosticRow() {
    val context = LocalContext.current
    var checked by remember { mutableStateOf(UnreelPrefs.isDiagnosticMode(context)) }
    SwitchRow(
        title = "Modo diagnóstico",
        subtitle = "Muestra aquí los identificadores de cada pantalla de Instagram y YouTube " +
            "(y los bloqueos). Sirve para arreglar las reglas cuando esas apps cambian.",
        checked = checked,
    ) {
        checked = it
        UnreelPrefs.setDiagnosticMode(context, it)
    }
    if (checked) DiagnosticPanel()
}

@Composable
private fun DiagnosticPanel() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val entries by DiagnosticLog.entries.collectAsStateWithLifecycle()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (entries.isEmpty()) {
                Text(
                    "Aún no hay nada. Abre Instagram o YouTube, ve a la pantalla que quieras " +
                        "(por ejemplo, un Reel) y vuelve aquí.",
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = entries.isNotEmpty(),
                    onClick = {
                        clipboard.setText(AnnotatedString(DiagnosticLog.asText()))
                        Toast.makeText(context, "Copiado", Toast.LENGTH_SHORT).show()
                    },
                ) { Text("Copiar todo") }
                OutlinedButton(
                    enabled = entries.isNotEmpty(),
                    onClick = { DiagnosticLog.clear() },
                ) { Text("Borrar") }
            }
            entries.forEach { entry ->
                Text("[${entry.time}] ${entry.title}", style = MaterialTheme.typography.labelLarge)
                entry.lines.forEach { line ->
                    Text(line, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** ¿Ha activado el usuario el servicio de accesibilidad de Unreel? */
private fun isServiceEnabled(context: Context): Boolean {
    val expected = ComponentName(context, UnreelAccessibilityService::class.java)
    val enabled = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
    ) ?: return false
    return enabled.split(':').any { ComponentName.unflattenFromString(it) == expected }
}
