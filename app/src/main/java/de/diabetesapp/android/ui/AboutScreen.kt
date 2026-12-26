package de.diabetesapp.android.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import de.diabetesapp.android.BuildConfig
import de.diabetesapp.android.R
import de.diabetesapp.android.domain.GiSource
import java.util.Locale

@Composable
fun AboutScreen(theme: String, total: Int, giCount: Int, sources: List<GiSource>, onTheme: (String) -> Unit, onLanguage: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 14.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text(stringResource(R.string.about_title), style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(R.string.about_intro), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SectionCard {
            Text(stringResource(R.string.language), style = MaterialTheme.typography.titleMedium)
            val language = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            Column(Modifier.padding(top = 8.dp)) {
                listOf("" to stringResource(R.string.system_language), "de" to "Deutsch", "en" to "English").forEach { (code,label) ->
                    Row(Modifier.fillMaxWidth().clickable { onLanguage(code) }, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(selected = language == code, onClick = { onLanguage(code) }); Text(label)
                    }
                }
            }
            Text(stringResource(R.string.appearance), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 14.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("system" to R.string.theme_system,"light" to R.string.theme_light,"dark" to R.string.theme_dark).forEach { (code,label) ->
                    FilterChip(theme == code, { onTheme(code) }, label = { Text(stringResource(label)) })
                }
            }
        }
        SectionCard {
            Icon(Icons.AutoMirrored.Outlined.MenuBook, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 12.dp))
            Text(stringResource(R.string.gi_gl_explained), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.gi_gl_text), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 10.dp))
            Text(stringResource(R.string.gl_formula), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 14.dp))
            Text(stringResource(R.string.gi_caution), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp))
        }
        SectionCard {
            Text(stringResource(R.string.source), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.coverage, total, giCount), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp))
            Text(stringResource(R.string.source_usda_credit), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 14.dp))
            SourceButton("USDA FoodData Central", "https://fdc.nal.usda.gov/")
            Text(stringResource(R.string.source_gi_credit), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 14.dp))
            sources.forEach { source ->
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                Text(source.name, style = MaterialTheme.typography.titleMedium)
                Text(source.citation, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                Text(source.license, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 6.dp))
                SourceButton(stringResource(R.string.view_gi), source.url)
                SourceButton(stringResource(R.string.license), source.licenseUrl)
            }
            Text(stringResource(R.string.data_date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SectionCard {
            Icon(Icons.Outlined.Shield, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(bottom = 12.dp))
            Text(stringResource(R.string.privacy_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.privacy_text), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 10.dp))
        }
        Text(stringResource(R.string.medical_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.version, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
