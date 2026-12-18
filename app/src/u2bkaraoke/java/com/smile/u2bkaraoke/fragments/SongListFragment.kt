package com.smile.u2bkaraoke.fragments

import android.annotation.SuppressLint
import android.app.Activity.RESULT_CANCELED
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.smile.karaoke.R
import com.smile.karaoke.interfaces.RecyclerItemListener
import com.smile.karaoke.models.MySingleton
import com.smile.karaoke.models.SongInfo
import com.smile.karaoke.utilities.DatabaseUtil
import com.smile.karaoke.utilities.LogUtil
import com.smile.smilelibraries.utilities.ScreenUtil
import com.smile.u2bkaraoke.U2bKaraokeApp.Companion.appCompBuilder
import com.smile.u2bkaraoke.u2bkaok_constants.U2bKKConstants
import com.smile.u2bkaraoke.model.Language
import com.smile.u2bkaraoke.model.Singer
import com.smile.u2bkaraoke.model.SongList
import com.smile.u2bkaraoke.adapters.SongListAdapter
import com.smile.u2bkaraoke.model.Song
import com.smile.u2bkaraoke.retrofit.U2bKkRestApiSync
import com.smile.u2bplayer.u2bplay_constants.U2bPlayConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

open class SongListFragment : U2bKKBaseFragment(), RecyclerItemListener {

    companion object {
        private const val TAG = "SongListFrag"
    }

    @JvmField
    @Inject
    var myViewAdapter: SongListAdapter? = null
    private var mRecyclerView: RecyclerView? = null
    private var searchCompleted = true
    var searchEditText: EditText? = null
    private var filterString: String? = null
    private var songListEmptyTextView: TextView? = null
    private var firstPageButton: Button? = null
    private var previousPageButton: Button? = null
    private var nextPageButton: Button? = null
    private var lastPageButton: Button? = null
    private var pageNoTextView: TextView? = null
    private var unselectButton: ImageButton? = null
    private var playSelectedButton: ImageButton? = null
    private var addToFavoriteButton: ImageButton? = null
    private var languageSpinner: Spinner? = null
    private var wordCountSpinner: Spinner? = null
    private var availableLanguages: List<Language> = emptyList()
    private var selectedLanguageFilter: Language? = null
    private var selectedWordCount = 0
    lateinit var songList: SongList
    private var singer: Singer? = null
    private var language: Language? = null
    private var objectPassed: Any? = null
    private var orderedFrom = 0
    private var activityTitle = ""
    private var numOfWords = 0
    private var pageNo = 1
    private var pageSize = 10
    private var totalPages = 0
    private val selectedSongInfos : ArrayList<SongInfo> = ArrayList()
    val selectedSongs : ArrayList<Pair<Song, Int>> = ArrayList()
    lateinit var searchToolLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        LogUtil.d(TAG, "onCreate")
        super.onCreate(savedInstanceState)
        searchToolLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()) { result ->
            val logStr = "searchToolLauncher.receive"
            LogUtil.d(TAG, "$logStr.result = $result")
            if (result.resultCode == RESULT_CANCELED) return@registerForActivityResult
            retrieveSongList()
        }

        orderedFrom = 0 // default value
        numOfWords = 0
        arguments?.let { args ->
            orderedFrom = args.getInt(U2bKKConstants.OrderedFrom, 0)
            activityTitle = args.getString(U2bKKConstants.SongListTitle, "").trim()
            when (orderedFrom) {
                U2bKKConstants.SingerOrdered -> {
                    singer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        args.getParcelable(U2bKKConstants.SingerParcelable, Singer::class.java)
                    } else args.getParcelable(U2bKKConstants.SingerParcelable)
                    objectPassed = singer
                }
                // Constants.NewSongOrdered -> objectPassed = language
                U2bKKConstants.NewSongLanguageOrdered, U2bKKConstants.HotSongLanguageOrdered -> {
                    language = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        args.getParcelable(U2bKKConstants.LanguageParcelable, Language::class.java)
                    } else args.getParcelable(U2bKKConstants.LanguageParcelable)
                    objectPassed = language
                    LogUtil.d(TAG, "onCreate.NewSongLanguageOrdered.language = $language")
                }
                // Constants.HotSongOrdered -> objectPassed = null
                U2bKKConstants.LanguageOrdered, U2bKKConstants.LanguageWordsOrdered -> {
                    language = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        args.getParcelable(U2bKKConstants.LanguageParcelable, Language::class.java)
                    } else args.getParcelable(U2bKKConstants.LanguageParcelable)
                    objectPassed = language
                    numOfWords = args.getInt(U2bKKConstants.NumOfWords)
                }
            }
        }
        if (orderedFrom == U2bKKConstants.ALL_SONG_ORDERED) {
            activityTitle = getString(R.string.allSongsString)
        }
        LogUtil.d(TAG, "onCreate.orderedFrom = $orderedFrom")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View? {
        LogUtil.d(TAG, "onCreateView")
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_song_list,
            container, false)
        return view
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        LogUtil.d(TAG, "onViewCreated")
        textFontSize = ScreenUtil.getPxTextFontSizeNeeded(activity)
        songList = SongList()

        view.apply {
            val songsListMenuTextView = findViewById<TextView>(R.id.songsListMenuTextView)
            ScreenUtil.resizeTextSize(songsListMenuTextView, textFontSize)
            songsListMenuTextView.text = activityTitle
            languageSpinner = findViewById(R.id.songLanguageSpinner)
            wordCountSpinner = findViewById(R.id.songWordCountSpinner)
            languageSpinner?.isVisible = true
            wordCountSpinner?.isVisible = true
            setupLanguageSpinner()
            setupWordCountSpinner()

            filterString = ""
            searchEditText = findViewById(R.id.songSearchEditText)
            searchEditText?.let { sEt ->
                ScreenUtil.resizeTextSize(sEt, textFontSize)
                sEt.setText(filterString)
                sEt.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {
                        LogUtil.d(TAG, "addTextChangedListener.beforeTextChanged")
                    }
                    override fun onTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {
                        LogUtil.d(TAG, "addTextChangedListener.onTextChanged")
                    }
                    override fun afterTextChanged(editable: Editable) {
                        LogUtil.d(TAG, "addTextChangedListener.afterTextChanged")
                        val content = editable.toString().trim()
                        filterString = if (content.isEmpty()) "" else "SongNa+$content"
                        LogUtil.d(TAG, "addTextChangedListener.afterTextChanged.filterString = $filterString")
                        pageNo = 1
                        retrieveSongList(true)
                    }
                })
            }
            mRecyclerView = findViewById(R.id.songListRecyclerView)
            songListEmptyTextView = findViewById(R.id.songListEmptyTextView)
            ScreenUtil.resizeTextSize(songListEmptyTextView, textFontSize)
            songListEmptyTextView?.visibility = View.GONE
            val smallButtonFontSize = textFontSize * 0.7f
            firstPageButton = findViewById(R.id.firstPageButton)
            ScreenUtil.resizeTextSize(firstPageButton, smallButtonFontSize)
            previousPageButton = findViewById(R.id.previousPageButton)
            ScreenUtil.resizeTextSize(previousPageButton, smallButtonFontSize)
            nextPageButton = findViewById(R.id.nextPageButton)
            ScreenUtil.resizeTextSize(nextPageButton, smallButtonFontSize)
            lastPageButton = findViewById(R.id.lastPageButton)
            ScreenUtil.resizeTextSize(lastPageButton, smallButtonFontSize)
            pageNoTextView = findViewById(R.id.pageNoTotal)
            ScreenUtil.resizeTextSize(pageNoTextView, smallButtonFontSize)
            unselectButton = findViewById(R.id.songUnselectButton)
            playSelectedButton = findViewById(R.id.songPlaySelectedButton)
            addToFavoriteButton = findViewById(R.id.songAddToFavButton)
        }

        super.onViewCreated(view, savedInstanceState)

        appCompBuilder
            .recyclerItemListenerModule(this@SongListFragment)
            .songArrayListModule(songList.songs)
            .floatModule(textFontSize).build()
            .inject(this@SongListFragment)
        mRecyclerView?.apply {
            setAdapter(myViewAdapter)
            setLayoutManager(LinearLayoutManager(requireContext()))
        }

        if (orderedFrom == U2bKKConstants.ALL_SONG_ORDERED) {
            loadLanguageOptions()
        }
        retrieveSongList()
    }

    private fun setupLanguageSpinner() {
        val act = activity ?: return
        languageSpinner?.adapter = ArrayAdapter(
            act,
            android.R.layout.simple_spinner_item,
            listOf(getString(R.string.allString))
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }

    private fun setupWordCountSpinner() {
        val act = activity ?: return
        val wordCounts = listOf(getString(R.string.allString)) + (1..10).map { it.toString() }
        wordCountSpinner?.adapter = ArrayAdapter(
            act,
            android.R.layout.simple_spinner_item,
            wordCounts
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        wordCountSpinner?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val wordCount = position
                if (selectedWordCount == wordCount) return
                selectedWordCount = wordCount
                pageNo = 1
                retrieveSongList()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun loadLanguageOptions() {
        val act = activity ?: return
        val restApi = U2bKkRestApiSync.getApiSync()
        act.lifecycleScope.launch(Dispatchers.Main) {
            val result = withContext(Dispatchers.IO) {
                restApi.getAllLanguages()
            }
            if (!isAdded) return@launch
            if (result == null) {
                LogUtil.e(TAG, "loadLanguageOptions.failed")
                ScreenUtil.showToast(
                    act,
                    getString(R.string.failedMessage),
                    textFontSize,
                    Toast.LENGTH_SHORT
                )
                return@launch
            }
            availableLanguages = result.languages
            val languageNames = listOf(getString(R.string.allString)) +
                    availableLanguages.map { it.langNa }
            languageSpinner?.adapter = ArrayAdapter(
                act,
                android.R.layout.simple_spinner_item,
                languageNames
            ).also { adapter ->
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            languageSpinner?.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        val language = availableLanguages.getOrNull(position - 1)
                        if (selectedLanguageFilter?.id == language?.id) return
                        selectedLanguageFilter = language
                        pageNo = 1
                        retrieveSongList()
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                }
        }
    }

    private fun setFucusDirection() {
        LogUtil.d(TAG, "setFucusDirection")
        firstPageButton?.nextFocusUpId = R.id.songListRecyclerView
        previousPageButton?.nextFocusUpId = R.id.songListRecyclerView
        nextPageButton?.nextFocusUpId = R.id.songListRecyclerView
        lastPageButton?.nextFocusUpId = R.id.songListRecyclerView
        val showVisible = showVideoButton?.isVisible ?: false
        exitImageButton?.let { exitB ->
            exitB.nextFocusUpId = R.id.nextPageButton
            if (showVisible) exitB.nextFocusRightId = R.id.u2bKShowVideoButton
            else exitB.nextFocusRightId = R.id.songUnselectButton
        }
        showVideoButton?.let { showB ->
            showB.nextFocusUpId = R.id.nextPageButton
            showB.nextFocusRightId = R.id.songUnselectButton
            showB.nextFocusLeftId = R.id.u2bKExitButton
        }
        unselectButton?.let { unB ->
            if (showVisible) unB.nextFocusLeftId = R.id.u2bKShowVideoButton
            else unB.nextFocusLeftId = R.id.u2bKExitButton
        }
        selectTab?.view?.let { tab ->
            LogUtil.d(TAG, "setFucusDirection.selectTab")
            tab.nextFocusDownId = R.id.songSearchEditText
            searchEditText?.nextFocusUpId = tab.id
        }
        favoriteTab?.view?.let { tab ->
            tab.nextFocusDownId = R.id.songSearchEditText
        }
    }

    override fun onResume() {
        LogUtil.d(TAG, "onResume")
        super.onResume()
        setFucusDirection()
    }

    override fun onDestroy() {
        LogUtil.d(TAG, "onDestroy")
        selectedSongInfos.clear()
        selectedSongs.clear()
        songList.songs.clear()
        super.onDestroy()
    }

    open fun inAddToFavoriteDatabase(act: FragmentActivity) {
        LogUtil.d(TAG,"inAddToFavoriteDatabase" )
        lifecycleScope.launch(Dispatchers.IO) {
            if (DatabaseUtil.addSongsToFavorites(act,
                    U2bPlayConstants.U2B_FAV_DB_NAME,
                    selectedSongInfos)) {
                withContext(Dispatchers.Main) {
                    ScreenUtil.showToast(
                        act,
                        getString(R.string.add_to_favorites),
                        textFontSize, Toast.LENGTH_SHORT
                    )
                }
            }
        }
    }

    private fun addToFavoriteDatabase() {
        LogUtil.d(TAG, "addToFavoriteDatabase")
        val act = activity?: return
        if (selectedSongInfos.isEmpty()) {
            ScreenUtil.showToast(act,
                getString(R.string.noFilesSelectedString),
                textFontSize,Toast.LENGTH_SHORT)
            return
        }
        inAddToFavoriteDatabase(act)
    }

    open fun inPlaySelectedSongList(songInfos: ArrayList<SongInfo>,
                                    songPs: ArrayList<Pair<Song, Int>>
    ) {
        LogUtil.d(TAG,"inPlaySelectedSongList" )
        playSongs?.playSongList(songInfos, false)
        // update remote database
        lifecycleScope.launch(Dispatchers.IO) {
            var song: Song
            for (songP in songPs) {
                song = songP.first
                song.orderNum += 1
                val result = U2bKkRestApiSync.getApiSync().updateOneSong(song.id, song)
                LogUtil.d(TAG, "inPlaySelectedSongList.result = $result")
            }
            selectedSongInfos.clear()
            selectedSongs.clear()
        }
    }

    private fun playSelectedSongList(songInfos: ArrayList<SongInfo>,
                                     songPs: ArrayList<Pair<Song, Int>>
    ) {
        inPlaySelectedSongList(songInfos, songPs)
    }

    private fun unSelectAllSongs() {
        songList.let { list ->
            val songs = list.songs
            for (i in 0 until songs.size) {
                if (songs[i].vodYn.uppercase() != "N") {
                    songs[i].vodYn = "N"
                    myViewAdapter?.myNotifyItemChanged(i)
                }
            }
        }
    }

    override fun setClickListeners() {
        firstPageButton?.setOnClickListener { firstPage() }
        previousPageButton?.setOnClickListener { previousPage() }
        nextPageButton?.setOnClickListener { nextPage() }
        lastPageButton?.setOnClickListener { lastPage() }
        unselectButton?.setOnClickListener {
            val logStr = "unselectButton.setOnClickListener"
            LogUtil.d(TAG, "$logStr.searchCompleted = $searchCompleted")
            if (!searchCompleted) return@setOnClickListener // searching
            unSelectAllSongs()
        }
        playSelectedButton?.setOnClickListener {
            val logStr = "playSelectedButton.setOnClickListener"
            LogUtil.d(TAG, "$logStr.searchCompleted = $searchCompleted")
            if (!searchCompleted) return@setOnClickListener // searching
            val act = activity?: return@setOnClickListener
            LogUtil.d(TAG, "$logStr.songs.size = ${selectedSongInfos.size}")
            if (selectedSongInfos.isEmpty()) {
                ScreenUtil.showToast(act,
                    getString(R.string.noFilesSelectedString),
                    textFontSize, Toast.LENGTH_SHORT)
            } else {
                val vSongInfos = ArrayList(selectedSongInfos.take(MySingleton.MAX_SONGS))
                val vSongs = ArrayList(selectedSongs.take(MySingleton.MAX_SONGS))
                playSelectedSongList(vSongInfos, vSongs)
                unSelectAllSongs()
                setShowVideoButtonVisibility()
                setFucusDirection()
            }
        }
        addToFavoriteButton?.setOnClickListener {
            val logStr = "addToFavoriteButton.setOnClickListener"
            LogUtil.d(TAG, "$logStr.searchCompleted = $searchCompleted")
            if (!searchCompleted) return@setOnClickListener // searching
            addToFavoriteDatabase()
        }
        super.setClickListeners()
    }

    override fun setButtonsSize() {
        super.setButtonsSize()
        unselectButton?.layoutParams = buttonParam
        playSelectedButton?.layoutParams = buttonParam
        addToFavoriteButton?.layoutParams = buttonParam
    }

    open fun isItemValid(act: FragmentActivity,
                           list: SongList,
                           song: Song
    ): Boolean {
        val isValid = if (song.nMpeg != "00" || song.mMpeg != "00") {
            // cannot be selected
            val notReadyYet = act.getString(R.string.songNotReadyYet)
            ScreenUtil.showToast(act,
                "${song.songNa}\n$notReadyYet",
                textFontSize, Toast.LENGTH_SHORT)
            false
        } else {
            true
        }
        LogUtil.d(TAG,"isItemValid.isValid = $isValid" )
        return isValid
    }

    override fun onItemClick(v: View?, position: Int) {
        LogUtil.d(TAG, "onItemClick.position = $position")
        if (position < 0) return
        val act = activity ?: return
        // val fragContainerId = this.id   // container id of the fragment
        // val fragManager = act.supportFragmentManager
        songList.let { list ->
            val song = list.songs[position]
            if (!isItemValid(act, list, song)) return
            ScreenUtil.showToast(act, song.songNa,
                textFontSize, Toast.LENGTH_SHORT)
            val songInfo = dataSongToSongInfo(song)
            var isUpdated = false
            if (song.vodYn.uppercase() == "Y") {
                LogUtil.d(TAG, "onItemClick.remove")
                song.vodYn = "N"
                selectedSongInfos.remove(songInfo)
                selectedSongs.remove(Pair(song, position))
                isUpdated = true
            } else {
                if (selectedSongInfos.size >= MySingleton.MAX_SONGS) {
                    ScreenUtil.showToast(
                        act, getString(R.string.excess_max) +
                                " ${MySingleton.MAX_SONGS}", textFontSize,
                        Toast.LENGTH_SHORT)
                } else {
                    LogUtil.d(TAG, "onItemClick.add")
                    song.vodYn = "Y"
                    selectedSongInfos.add(songInfo)
                    selectedSongs.add(Pair(song, position))
                    isUpdated = true
                }
            }
            LogUtil.d(TAG, "onItemClick.selectedSongInfos.size = ${selectedSongInfos.size}")
            LogUtil.d(TAG, "onItemClick.selectedSongs.size = ${selectedSongs.size}")
            if (isUpdated) myViewAdapter?.notifyItemChanged(position)
        }
    }

    override fun myBackgroundColor(position: Int): Int {
        if (position < 0) return super.myBackgroundColor(position)
        if (position >= songList.songs.size) return super.myBackgroundColor(position)
        val song = songList.songs[position]
        return if (song.vodYn == "Y") Color.rgb(0x00, 0xff, 0x00)
            else super.myBackgroundColor(position)
    }

    open fun baseFilter(): String {
        return "VideoReady+00"
    }

    @SuppressLint("SetTextI18n")
    fun retrieveSongList(isSearch: Boolean = false) {
        val logStr = "retrieveSongList"
        LogUtil.d(TAG, "$logStr.orderedFrom = $orderedFrom")
        LogUtil.d(TAG, "$logStr.filterString = $filterString")
        val act = activity ?: return
        // the code is to filter out the songs that are not ready net
        val baseFilter = baseFilter()
        /*
        LogUtil.d(TAG, "$logStr.mU2bKkFunc = $mU2bKkFunc")
        mU2bKkFunc?.let { funcIt ->
            if (funcIt.isU2bKkTool()) baseFilter = ""
        }
        */
        val vFilter = if (filterString.isNullOrEmpty()) {
            baseFilter
        } else {
            if (baseFilter.isEmpty()) filterString!! else "$filterString+$baseFilter"
        }
        //
        // vFilter = filterString ?: ""
        LogUtil.d(TAG, "$logStr.vFilter = $vFilter")
        val languageFilter = selectedLanguageFilter
        val wordCountFilter = selectedWordCount
        act.lifecycleScope.launch(Dispatchers.Main) {
            searchCompleted = false
            mRecyclerView?.visibility = View.GONE
            songListEmptyTextView?.visibility = View.VISIBLE
            songListEmptyTextView?.text = act.getString(R.string.loadingString)
            var tempList: SongList? = null
            withContext(Dispatchers.IO) {
                val restApi = U2bKkRestApiSync.getApiSync()
                when (orderedFrom) {
                    U2bKKConstants.ALL_SONG_ORDERED -> {
                        LogUtil.d(TAG, "$logStr.ALL_SONG_ORDERED")
                        restApi.let { rApi ->
                            LogUtil.d(TAG, "retrieveSongList.ALL_SONG_ORDERED.vFilter = $vFilter")
                            tempList = when {
                                languageFilter != null && wordCountFilter > 0 ->
                                    rApi.getSongsByLanguageNumOfWords(
                                        languageFilter,
                                        wordCountFilter,
                                        pageSize,
                                        pageNo,
                                        vFilter
                                    )
                                languageFilter != null ->
                                    rApi.getSongsByLanguage(
                                        languageFilter,
                                        pageSize,
                                        pageNo,
                                        vFilter
                                    )
                                wordCountFilter > 0 ->
                                    rApi.getSongsWithFilter(
                                        pageSize,
                                        pageNo,
                                        "$vFilter+NumWords+$wordCountFilter"
                                    )
                                else -> {
                                    val song = objectPassed as? Song ?: Song()
                                    objectPassed = song
                                    rApi.getSongsWithFilter(pageSize, pageNo, vFilter)
                                }
                            }
                        }
                    }
                    U2bKKConstants.SingerOrdered -> {
                        LogUtil.d(TAG, "$logStr.SingerOrdered")
                        restApi.let { rApi ->
                            val singer = objectPassed as? Singer ?: Singer()
                            tempList = rApi.getSongsBySinger(singer, pageSize, pageNo, vFilter)
                            objectPassed = singer
                        }
                    }
                    U2bKKConstants.NewSongLanguageOrdered -> {
                        LogUtil.d(TAG, "$logStr.NewSongLanguageOrdered")
                        restApi.let { rApi ->
                            val language = objectPassed as? Language ?: Language()
                            tempList = rApi.getNewSongsByLanguage(language, pageSize, pageNo, vFilter)
                            objectPassed = language
                        }
                    }
                    U2bKKConstants.HotSongLanguageOrdered -> {
                        LogUtil.d(TAG, "$logStr.HotSongLanguageOrdered")
                        restApi.let { rApi ->
                            val language = objectPassed as? Language ?: Language()
                            tempList = rApi.getHotSongsByLanguage(language, pageSize, pageNo, vFilter)
                            objectPassed = language
                        }
                    }
                    U2bKKConstants.LanguageOrdered -> {
                        LogUtil.d(TAG, "$logStr.LanguageOrdered")
                        restApi.let { rApi ->
                            val language = objectPassed as? Language ?: Language()
                            tempList = rApi.getSongsByLanguage(language, pageSize, pageNo, vFilter)
                            objectPassed = language
                        }
                    }
                    U2bKKConstants.LanguageWordsOrdered -> {
                        LogUtil.d(TAG, "$logStr.LanguageWordsOrdered")
                        restApi.let { rApi ->
                            val language = objectPassed as? Language ?: Language()
                            tempList = rApi.getSongsByLanguageNumOfWords(language, numOfWords, pageSize,
                                pageNo, vFilter)
                            objectPassed = language
                        }
                    }
                }   // end of when(), finished the retrieving song list from server
            }
            // update the UI
            withContext(Dispatchers.Main) {
                tempList?.let { sList ->
                    if (sList.songs.isEmpty()) {
                        songListEmptyTextView?.text = act.getString(R.string.noResultString)
                        songListEmptyTextView?.visibility = View.VISIBLE
                    } else {
                        songListEmptyTextView?.visibility = View.GONE
                        for (song in sList.songs) {
                            // use song.vodYn for the selection by user
                            song.vodYn = "N"    // set to unselected
                        }
                    }
                } ?: run{
                    tempList = SongList()
                    songListEmptyTextView?.text = act.getString(R.string.failedMessage)
                    songListEmptyTextView?.visibility = View.VISIBLE
                }
                LogUtil.d(TAG, "$logStr.tempList.songs.size = ${tempList?.songs?.size}")
                selectedSongInfos.clear()
                selectedSongs.clear()
                songList.songs.clear()
                tempList?.let { tempList ->
                    songList.pageNo = tempList.pageNo
                    songList.pageSize = tempList.pageSize
                    songList.totalRecords = tempList.totalRecords
                    songList.totalPages = tempList.totalPages
                    songList.songs.addAll(tempList.songs)
                }
                myViewAdapter?.myNotifyDataSetChanged()
                updateRecyclerView()
                pageNo = songList.pageNo
                pageSize = songList.pageSize
                totalPages = songList.totalPages
                pageNoTextView?.text = "$pageNo/$totalPages"
                if (isSearch) searchEditText?.post { searchEditText?.requestFocus() }
            }
            searchCompleted = true
        }
    }

    private fun updateRecyclerView() {
        LogUtil.d(TAG, "updateRecyclerView")
        songListEmptyTextView?.visibility = View.GONE
        songList.let {
            if (it.songs.isEmpty()) {
                mRecyclerView?.visibility = View.GONE
                exitImageButton?.post { exitImageButton?.requestFocus() }
            } else {
                mRecyclerView?.visibility = View.VISIBLE
                mRecyclerView?.post { mRecyclerView?.requestFocus() }
            }
        }
    }

    private fun firstPage() {
        pageNo = 1
        retrieveSongList()
    }

    private fun previousPage() {
        pageNo--
        if (pageNo < 1) {
            pageNo = 1
        }
        retrieveSongList()
    }

    private fun nextPage() {
        pageNo++
        if (pageNo > totalPages) {
            pageNo = totalPages
        }
        retrieveSongList()
    }

    private fun lastPage() {
        pageNo = -1 // represent last page
        retrieveSongList()
    }

    fun dataSongToSongInfo(vSong: Song): SongInfo {
        val logStr = "dataSongToSongInfo"
        LogUtil.d(TAG, logStr)
        return SongInfo().apply {
            included = "1"
            filePath = vSong.vodNo
            songName = vSong.songNa
            bitmapUrl = vSong.pathname
        }
    }

    private fun dataSongsToSongs(): ArrayList<SongInfo> {
        val logStr = "dataSongsToSongs"
        LogUtil.d(TAG, logStr)
        val songs = ArrayList<SongInfo>()
        songList.let { list ->
            val listSongs = list.songs
            var index = 0
            for (i in 0 until listSongs.size) {
                val lSong = listSongs[i]
                if (lSong.vodYn.uppercase() != "Y") continue
                songs.add(dataSongToSongInfo(lSong))
                index++
                if (index >= MySingleton.MAX_SONGS) {
                    // excess the max
                    LogUtil.d(TAG, "$logStr.excess the max")
                    ScreenUtil.showToast(
                        activity, getString(R.string.excess_max) +
                                " ${MySingleton.MAX_SONGS}", textFontSize,
                        Toast.LENGTH_SHORT)
                    break
                }
            }
        }
        return songs
    }

    fun songSearchTerm(song: Song): String {
        var searchTerm = ""
        if (song.singer1Na.isNotEmpty() && song.singer1Na.uppercase() != "UNKNOWN") {
            searchTerm += (song.singer1Na.trim() + " ")
        }
        if (song.singer2Na.isNotEmpty() && song.singer2Na.uppercase() != "UNKNOWN") {
            searchTerm += (song.singer2Na.trim() + " ")
        }
        searchTerm += song.songNa.trim()

        LogUtil.d(TAG, "songSearchTerm.searchTerm = $searchTerm")
        return searchTerm
    }
}
