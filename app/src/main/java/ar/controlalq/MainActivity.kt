package ar.controlalq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ar.controlalq.data.repository.BillRepository
import ar.controlalq.data.repository.ContractRepository
import ar.controlalq.data.repository.OwnerRepository
import ar.controlalq.data.repository.PropertyRepository
import ar.controlalq.data.repository.ServiceRepository
import ar.controlalq.data.settings.ThemeMode
import ar.controlalq.navigation.AppNavigation
import ar.controlalq.ui.AppViewModelFactory
import ar.controlalq.ui.contract.ContractViewModel
import ar.controlalq.ui.theme.AppTheme
import ar.controlalq.ui.theme.LocalThemeMode
import ar.controlalq.ui.theme.LocalThemeModeToggle
import androidx.compose.runtime.CompositionLocalProvider
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Locale.setDefault(Locale.forLanguageTag("es-AR"))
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

            val onThemeModeToggle: () -> Unit = {
                val current = settingsRepository.themeMode.value
                settingsRepository.setThemeMode(if (current == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK)
            }

            CompositionLocalProvider(
                LocalThemeMode provides themeMode,
                LocalThemeModeToggle provides onThemeModeToggle,
            ) {
                AppTheme(themeMode = themeMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        AppNavigation(
                            contractViewModel = contractViewModel,
                            viewModelFactory = factory,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}
