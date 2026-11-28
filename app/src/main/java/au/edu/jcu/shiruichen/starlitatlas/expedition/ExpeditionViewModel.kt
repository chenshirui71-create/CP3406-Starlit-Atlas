package au.edu.jcu.shiruichen.starlitatlas.expedition

import android.graphics.Bitmap
import androidx.lifecycle.*
import au.edu.jcu.shiruichen.starlitatlas.data.repository.IssRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
import java.util.UUID

@HiltViewModel class ExpeditionViewModel @Inject constructor(val repository:ExpeditionRepository,private val iss:IssRepository,private val saved:SavedStateHandle):ViewModel() {
 val journal=repository.journal.catch{error.value="Learning journal could not be loaded. Try reopening this page.";emit(Journal())}.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),Journal())
 val favorites=repository.favorites.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val forecasts=repository.forecasts.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val presets=repository.presetForecasts.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val busy=MutableStateFlow(false);val error=MutableStateFlow<String?>(null)
 val apod=MutableStateFlow<Apod?>(null);val bitmap=MutableStateFlow<Bitmap?>(null)
 val places=MutableStateFlow<List<Area>>(emptyList())
 val selected=MutableStateFlow(saved.get<String>("area")?.let{runCatching{Json.decodeFromString<Area>(it)}.getOrNull()})
 val forecast=MutableStateFlow<AreaForecast?>(null);val cached=MutableStateFlow(false)
 val orbit=MutableStateFlow<List<IssPosition>>(emptyList())
 val snapshot=MutableStateFlow(iss.cachedPosition())
 private var task:Job?=null
 fun action(block:suspend ()->Unit) {
   if(busy.value)return
   busy.value=true;error.value=null
   task=viewModelScope.launch{try{block()}catch(e:CancellationException){throw e}catch(_:Exception){error.value="Could not complete this action. Check your connection, wait a few seconds and retry. Saved records are kept."}finally{busy.value=false}}
 }
 fun search(query:String)=action{places.value=repository.search(query);if(places.value.isEmpty())error.value="No matching cities. Try a nearby city or a different spelling."}
 fun select(area:Area){if(busy.value)return;selected.value=area.blurred();saved["area"]=Json.encodeToString(selected.value!!);forecast.value=null;cached.value=false;error.value=null}
 fun loadArea()=action{selected.value?.let{val result=repository.loadArea(it);forecast.value=result.first;cached.value=result.second}}
 fun nasa()=action{apod.value=repository.loadApod();bitmap.value=null}
 fun showFavorite(value:Apod){apod.value=value;bitmap.value=null}
 fun image()=action{apod.value?.takeIf{it.media_type=="image"}?.imageUrl?.let{bitmap.value=repository.image(it)}}
 fun favorite(item:Apod,save:Boolean)=action{repository.favorite(item,save)}
 fun refreshSnapshot(){snapshot.value=listOfNotNull(iss.cachedPosition(),repository.latestIss.value).maxByOrNull{it.timestampSeconds}}
 fun summary()=action{
    val failures=mutableListOf<String>()
    try{repository.loadArea(Area("Singapore",1.3,103.8,"Asia/Singapore"))}catch(e:CancellationException){throw e}catch(_:Exception){failures+="sky"}
    try{snapshot.value=iss.fetchPosition();repository.latestIss.value=snapshot.value}catch(e:CancellationException){throw e}catch(_:Exception){failures+="ISS"}
    if(failures.isNotEmpty())error.value="Could not update ${failures.joinToString(" and ")}. Any available previous data remains labelled with its time."
 }
 fun loadOrbit()=action {
    val start=System.currentTimeMillis()/1000;val times=(0..9).map{start+it*600}
    val rows=repository.issApi.positions(times.joinToString(",")).map{it.asModel()}.sortedBy{it.timestampSeconds}
    require(rows.size==10 && rows.map{it.timestampSeconds}==times)
    orbit.value=rows;snapshot.value=rows.first();repository.latestIss.value=rows.first()
 }
 fun cancelOperation(){task?.cancel();busy.value=false}
 fun clearAreaCache()=action{repository.clearAreaCache();forecast.value=null}
 // Fixed round identity, order and answer choices survive ordinary process recreation.
 val roundId:String get()=saved.get<String>("visualId")?:UUID.randomUUID().toString().also{saved["visualId"]=it}
 val answers=MutableStateFlow(saved.get<String>("visualAnswers")?.let{runCatching{Json.decodeFromString<List<RecognitionAnswer>>(it)}.getOrNull()}?:emptyList())
 val completed=MutableStateFlow(saved.get<Boolean>("visualDone")?:false)
 private var revision:Long?=null
 private val started:Long=saved.get<Long>("visualStarted")?:System.currentTimeMillis().also{saved["visualStarted"]=it}
 init {viewModelScope.launch {
    revision=saved.get<Long>("visualRevision")?:repository.db.historyAdminDao().generation().let{it?:0L}.also{saved["visualRevision"]=it}
 }}
 fun choose(pattern:String,selection:String){
    if(answers.value.any{it.pattern==pattern} || completed.value)return
    answers.value=answers.value+RecognitionAnswer(pattern,selection);saved["visualAnswers"]=Json.encodeToString(answers.value)
 }
 fun finish()=action {
    val rev=revision?:throw IllegalStateException("Preparing round")
    repository.saveRecognition(roundId,answers.value,((System.currentTimeMillis()-started)/1000).coerceAtLeast(0),rev)
    completed.value=true;saved["visualDone"]=true
 }
}
