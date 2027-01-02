package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.AddWidgetResult
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.today
import dev.taiphuong.motif.domain.widget.repository.CitySearch
import dev.taiphuong.motif.domain.widget.repository.WeatherService
import dev.taiphuong.motif.domain.widget.usecase.AddWidget
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

private const val KEY_TEXT = "countdown_text"
private const val KEY_DAY = "countdown_day"
private const val KEY_BY_HAND = "by_hand"
private const val KEY_CITY = "city_text"
private const val LETTERS_TO_SEARCH = 2
private val pauseBeforeSearch = 600.milliseconds

internal class AddWidgetViewModel(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val addWidget: AddWidget,
    private val keepWidgetsRight: KeepWidgetsRight,
    private val weatherService: WeatherService,
    private val homeScreen: HomeScreen,
    private val savedState: SavedStateHandle,
    private val key: AddWidgetNavKey,
    today: () -> LocalDate = ::today,
    private val drawingScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
) : ViewModel() {
    private val _state = MutableStateFlow(AddWidgetUiState(today = today()))
    val state: StateFlow<AddWidgetUiState> = _state.asStateFlow()

    private val _effects = Channel<AddWidgetEffect>(Channel.BUFFERED)
    val effects: Flow<AddWidgetEffect> = _effects.receiveAsFlow()

    private var drawing: Job? = null
    private var request: Job? = null

    init {
        viewModelScope.launch { loadDesign() }
    }

    fun onIntent(intent: AddWidgetIntent) {
        when (intent) {
            is AddWidgetIntent.SetText -> setText(intent.text)
            AddWidgetIntent.OpenCalendar -> _state.update { it.copy(isCalendarOpen = true) }
            AddWidgetIntent.DismissCalendar -> _state.update { it.copy(isCalendarOpen = false) }
            is AddWidgetIntent.SetDay -> setDay(intent.day)
            is AddWidgetIntent.SetCityText -> setCityText(intent.text)
            is AddWidgetIntent.PickCity -> pickCity(intent.city)
            AddWidgetIntent.TryAgain -> tryAgain()
            AddWidgetIntent.Add -> submit()
        }
    }

    private suspend fun loadDesign() {
        val recipe = designRepository.observeDesign(key.designId).first()?.recipe
        val manifest = recipe?.let { templateRepository.manifestOf(it) }
        if (recipe == null || manifest == null) return send(AddWidgetEffect.Dismiss)
        val savedDay = savedState.get<String>(KEY_DAY)?.let { LocalDate.parse(it) }
        val step = firstStepOf(recipe.blocks?.widget)
        _state.update {
            it.copy(
                recipe = recipe.resolved(manifest),
                step = step,
                text = savedState[KEY_TEXT] ?: recipe.caption().asOneLine(MAX_COUNTDOWN_TEXT),
                day = savedDay?.takeIf { day -> day in it.selectableDays },
            )
        }
        when (step) {
            AddWidgetStep.COUNTDOWN -> Unit
            AddWidgetStep.CITY -> savedState.get<String>(KEY_CITY)?.let(::setCityText)
            AddWidgetStep.BY_HAND -> drawForHomeScreen()
        }
    }

    private fun firstStepOf(kind: WidgetKind?): AddWidgetStep = when {
        kind == WidgetKind.WEATHER -> AddWidgetStep.CITY
        kind == WidgetKind.COUNTDOWN && savedState.get<Boolean>(KEY_BY_HAND) != true -> AddWidgetStep.COUNTDOWN
        else -> AddWidgetStep.BY_HAND
    }

    private fun setText(typed: String) {
        val text = typed.asOneLine(MAX_COUNTDOWN_TEXT)
        savedState[KEY_TEXT] = text
        _state.update { it.copy(text = text) }
    }

    private fun setDay(day: LocalDate) {
        if (day !in state.value.selectableDays) return
        savedState[KEY_DAY] = day.toString()
        _state.update { it.copy(day = day, isCalendarOpen = false) }
    }

    private fun setCityText(typed: String) {
        if (state.value.isAdding) return
        val text = typed.asOneLine(MAX_CITY_TEXT)
        savedState[KEY_CITY] = text
        _state.update { it.copy(weather = WeatherUiState(text)) }
        searchCities(pauseBeforeSearch)
    }

    private fun searchCities(pause: Duration) {
        request?.cancel()
        val name = state.value.weather.text.trim()
        if (name.count(Char::isLetter) < LETTERS_TO_SEARCH) return
        request = viewModelScope.launch {
            delay(pause)
            updateWeather { it.copy(isLoading = true, problem = null) }
            val search = weatherService.findCities(name, homeScreen.language)
            ensureActive()
            updateWeather { it.withPlacesOf(search) }
        }
    }

    private fun WeatherUiState.withPlacesOf(search: CitySearch): WeatherUiState = when (search) {
        is CitySearch.Found -> copy(
            isLoading = false,
            places = search.cities,
            problem = if (search.cities.isEmpty()) CityProblem.NONE_FOUND else null,
        )

        CitySearch.NoConnection -> copy(isLoading = false, problem = CityProblem.NO_CONNECTION)
    }

    private fun pickCity(city: City) {
        if (city !in state.value.weather.places) return
        _state.update { it.copy(weather = WeatherUiState(city.name, city = city)) }
        loadForecast(city)
    }

    private fun loadForecast(city: City) {
        request?.cancel()
        request = viewModelScope.launch {
            updateWeather { it.copy(isLoading = true, problem = null) }
            val forecast = weatherService.forecastFor(city)
            ensureActive()
            updateWeather {
                it.copy(
                    isLoading = false,
                    forecast = forecast,
                    texts = forecast?.let { loaded -> homeScreen.weatherNow(city, loaded) },
                    problem = if (forecast == null) CityProblem.NO_CONNECTION else null,
                )
            }
        }
    }

    private fun tryAgain() {
        val city = state.value.weather.city
        if (city == null) searchCities(pause = Duration.ZERO) else loadForecast(city)
    }

    private fun updateWeather(change: (WeatherUiState) -> WeatherUiState) =
        _state.update { it.copy(weather = change(it.weather)) }

    private fun submit() {
        val added = state.value
        val recipe = added.previewRecipe ?: return
        val setup = added.setup ?: return
        if (!added.canAdd) return
        _state.update { it.copy(isAdding = true) }
        viewModelScope.launch {
            val result = addWidget(recipe, setup, added.weather.forecast)
            _state.update { it.copy(isAdding = false) }
            when (result) {
                AddWidgetResult.ASKED -> send(AddWidgetEffect.Dismiss)

                AddWidgetResult.BY_HAND -> {
                    savedState[KEY_BY_HAND] = true
                    _state.update { it.copy(step = AddWidgetStep.BY_HAND) }
                    drawForHomeScreen()
                }

                AddWidgetResult.FAILED, AddWidgetResult.NEEDS_DAY, AddWidgetResult.NEEDS_CITY ->
                    send(AddWidgetEffect.ShowFailure)
            }
        }
    }

    private fun drawForHomeScreen() {
        if (drawing?.isActive == true) return
        drawing = drawingScope.launch { keepWidgetsRight() }
    }

    private fun Recipe.caption(): String = blocks?.rows
        ?.flatMap { it.blocks }
        ?.find { it.kind == BlockKind.CAPTION }
        ?.value(0)
        .orEmpty()

    private fun String.asOneLine(maxLength: Int): String =
        replace('\n', ' ').replace('\r', ' ').take(maxLength).dropLastWhile { it.isHighSurrogate() }

    private fun send(effect: AddWidgetEffect) {
        _effects.trySend(effect)
    }
}
