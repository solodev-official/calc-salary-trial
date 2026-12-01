package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppBottomNavBar
import com.example.ui.AppTab
import com.example.ui.AppTopHeader
import com.example.ui.AppViewModel
import com.example.ui.CalculatorScreen
import com.example.ui.InsightsScreen
import com.example.ui.ModeSegmentedControl
import com.example.ui.SalaryScreen
import com.example.ui.theme.CalcSalaryTheme
import com.example.ui.theme.LocalPastelPalette
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CalcSalaryTheme {
        CalcSalaryApp()
      }
    }
  }
}

@Composable
fun CalcSalaryApp(
  viewModel: AppViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val palette = LocalPastelPalette.current
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val copiedMsg = stringResource(R.string.copied_to_clipboard)

  BackHandler(enabled = uiState.activeTab != AppTab.CALCULATOR) {
    viewModel.selectTab(AppTab.CALCULATOR)
  }

  fun copyToClipboard(label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(copiedMsg)
    }
  }

  val subtitle = when (uiState.activeTab) {
    AppTab.CALCULATOR -> stringResource(R.string.subtitle_calculator)
    AppTab.SALARY -> stringResource(R.string.subtitle_salary)
    AppTab.INSIGHTS -> stringResource(R.string.subtitle_insights)
  }

  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
    containerColor = palette.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      Column(
        modifier = Modifier
          .background(palette.background)
          .windowInsetsPadding(WindowInsets.statusBars),
      ) {
        AppTopHeader(subtitle = subtitle)
        ModeSegmentedControl(
          activeTab = uiState.activeTab,
          onSelectTab = viewModel::selectTab,
        )
      }
    },
    bottomBar = {
      AppBottomNavBar(
        activeTab = uiState.activeTab,
        onSelectTab = viewModel::selectTab,
      )
    },
  ) { innerPadding ->
    Crossfade(
      targetState = uiState.activeTab,
      animationSpec = tween(durationMillis = 180),
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      label = "tab_crossfade",
    ) { tab ->
      when (tab) {
        AppTab.CALCULATOR -> {
          CalculatorScreen(
            state = uiState.calculator,
            onDigit = viewModel::onDigit,
            onDecimal = viewModel::onDecimal,
            onOperator = viewModel::onOperator,
            onOpenParen = viewModel::onOpenParen,
            onCloseParen = viewModel::onCloseParen,
            onPercent = viewModel::onPercent,
            onToggleSign = viewModel::onToggleSign,
            onBackspace = viewModel::onBackspace,
            onClearAll = viewModel::onClearAll,
            onEquals = viewModel::onEquals,
            onCopyResult = {
              copyToClipboard("Calculation Result", viewModel.getClipboardText())
            },
            onUseInSalary = viewModel::useCalculatorResultInSalary,
          )
        }
        AppTab.SALARY -> {
          SalaryScreen(
            state = uiState.salary,
            onAmountChange = viewModel::onSalaryAmountChange,
            onPeriodSelected = viewModel::onSalaryPeriodSelected,
            onCurrencySelected = viewModel::onCurrencySelected,
            onStepHours = viewModel::stepHoursPerWeek,
            onHoursChange = viewModel::onHoursPerWeekChange,
            onStepWeeks = viewModel::stepWeeksPerYear,
            onWeeksChange = viewModel::onWeeksPerYearChange,
            onTaxRateSelected = viewModel::onTaxRateSelected,
            onTaxRateChange = viewModel::onTaxRateChange,
            onCopySummary = {
              copyToClipboard("Salary Estimate", viewModel.buildSalarySummaryForClipboard())
            },
          )
        }
        AppTab.INSIGHTS -> {
          InsightsScreen(
            salaryState = uiState.salary,
            onOpenCalculator = { viewModel.selectTab(AppTab.CALCULATOR) },
            onOpenSalary = { viewModel.selectTab(AppTab.SALARY) },
          )
        }
      }
    }
  }
}
