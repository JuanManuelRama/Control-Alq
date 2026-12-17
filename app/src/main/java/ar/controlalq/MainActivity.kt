package ar.controlalq

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ar.controlalq.data.repository.BillRepository
import ar.controlalq.data.repository.ContractRepository
import ar.controlalq.data.repository.OwnerRepository
import ar.controlalq.data.repository.PropertyRepository
import ar.controlalq.data.repository.ServiceRepository
import ar.controlalq.data.settings.ThemeMode
import ar.controlalq.data.settings.appLocale
import ar.controlalq.navigation.AppNavigation
import ar.controlalq.ui.AppViewModelFactory
import ar.controlalq.ui.contract.ContractViewModel
import ar.controlalq.ui.theme.AppTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val application = applicationContext as ControlAlq

            val settingsRepository = application.settingsRepository
            val themeMode by settingsRepository.themeMode.collectAsStateWithLifecycle()

            val factory = remember(application) {
                AppViewModelFactory(
                    propertyRepository = PropertyRepository(application.database),
                    ownerRepository = OwnerRepository(application.database.ownerDao()),
                    serviceRepository = ServiceRepository(application.database.serviceDao()),
                    contractRepository = ContractRepository(application.database),
                    billStore = BillRepository(application.database.billDao()),
                )
            }

            val contractViewModel: ContractViewModel by viewModels { factory }

            val onThemeModeToggle = {
                val nextMode = if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                settingsRepository.setThemeMode(nextMode)
            }

            SpanishLocalizedContent {
                AppTheme(themeMode = themeMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        AppNavigation(
                            contractViewModel = contractViewModel,
                            viewModelFactory = factory,
                            themeMode = themeMode,
                            onThemeModeToggle = onThemeModeToggle,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun SpanishLocalizedContent(
        content: @Composable () -> Unit,
    ) {
        val currentContext = LocalContext.current
        val currentConfiguration = LocalConfiguration.current

        val locale = remember(currentConfiguration) {
            appLocale(SPANISH_LOCALE, currentConfiguration.locales[0])
        }

        LaunchedEffect(locale) {
            Locale.setDefault(locale)
        }

        val localizedConfiguration = remember(locale, currentConfiguration) {
            Configuration(currentConfiguration).apply {
                setLocale(locale)
            }
        }

        val localizedContext = remember(currentContext, localizedConfiguration) {
            currentContext.createConfigurationContext(localizedConfiguration)
        }

        val activityResultOwner = currentContext as? ActivityResultRegistryOwner

        val providers = remember(localizedContext, localizedConfiguration, activityResultOwner) {
            buildList {
                add(LocalContext provides localizedContext)
                add(LocalConfiguration provides localizedConfiguration)
                if (activityResultOwner != null) {
                    add(LocalActivityResultRegistryOwner provides activityResultOwner)
                }
            }.toTypedArray()
        }

        CompositionLocalProvider(*providers) {
            content()
        }
    }

    companion object {
        private val SPANISH_LOCALE: Locale = Locale.forLanguageTag("es")
    }
}
