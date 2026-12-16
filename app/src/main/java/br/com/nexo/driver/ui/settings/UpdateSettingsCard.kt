package br.com.nexo.driver.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.nexo.driver.update.UpdateController
import br.com.nexo.driver.update.UpdateUiState

private fun UpdateUiState.isBusy(): Boolean =
    this is UpdateUiState.Checking || this is UpdateUiState.Downloading || this is UpdateUiState.Installing

private fun UpdateUiState.describe(): String = when (this) {
    UpdateUiState.Idle -> "Toque em verificar para buscar uma versão nova."
    UpdateUiState.Checking -> "Verificando..."
    UpdateUiState.UpToDate -> "Você está na versão mais recente."
    is UpdateUiState.Available -> "Nova versão ${release.versionName} disponível."
    is UpdateUiState.NeedsInstallPermission ->
        "Permita instalar apps deste aplicativo na tela que abriu e toque em Atualizar de novo."
    is UpdateUiState.Downloading -> "Baixando a versão ${release.versionName}: $percent%"
    is UpdateUiState.Installing -> "Aguardando a confirmação do Android para instalar a ${release.versionName}."
    is UpdateUiState.Failed -> message
}

/** Settings card: current version, manual check, install button and the auto-check switch. */
@Composable
fun UpdateSettingsCard(
    controller: UpdateController,
    onCheck: () -> Unit,
    onInstall: () -> Unit,
) {
    val state = controller.state
    PreferenceCard(
        title = "Atualização do app",
        description = "Versão instalada: ${controller.installedVersionName}",
    ) {
        Text(
            text = state.describe(),
            style = MaterialTheme.typography.bodyMedium,
            color = if (state is UpdateUiState.Failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(10.dp))
        val release = when (state) {
            is UpdateUiState.Available -> state.release
            is UpdateUiState.NeedsInstallPermission -> state.release
            else -> null
        }
        if (release != null) {
            Button(modifier = Modifier.fillMaxWidth(), onClick = onInstall) {
                Text("Atualizar para ${release.versionName}")
            }
            Spacer(Modifier.height(8.dp))
        }
        Button(modifier = Modifier.fillMaxWidth(), enabled = !state.isBusy(), onClick = onCheck) {
            Text("Verificar agora")
        }
        Spacer(Modifier.height(8.dp))
        ToggleRow(
            label = "Verificar ao abrir o app",
            checked = controller.autoCheckEnabled,
            onCheckedChange = controller::setAutoCheck,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "A verificação só consulta as versões publicadas no GitHub deste projeto. " +
                "Nenhuma oferta, localização ou dado do perfil é enviado.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Slim bar above the main screens, shown only while an update is available or being installed. */
@Composable
fun UpdateBanner(
    controller: UpdateController,
    onInstall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = controller.state
    val release = when (state) {
        is UpdateUiState.Available -> state.release
        is UpdateUiState.NeedsInstallPermission -> state.release
        is UpdateUiState.Downloading -> state.release
        is UpdateUiState.Installing -> state.release
        else -> return
    }
    Surface(color = MaterialTheme.colorScheme.primaryContainer, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (state is UpdateUiState.Available || state is UpdateUiState.NeedsInstallPermission) {
                    "Nova versão ${release.versionName}"
                } else {
                    state.describe()
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f),
                maxLines = 2,
            )
            if (state is UpdateUiState.Available || state is UpdateUiState.NeedsInstallPermission) {
                Spacer(Modifier.padding(horizontal = 6.dp))
                Button(onClick = onInstall) { Text("Atualizar") }
            }
        }
    }
}
