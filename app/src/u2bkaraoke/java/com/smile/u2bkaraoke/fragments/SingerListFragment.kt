package com.smile.u2bkaraoke.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.smile.karaoke.R
import com.smile.karaoke.constants.CommonConstants
import com.smile.karaoke.interfaces.RecyclerItemListener
import com.smile.karaoke.utilities.LogUtil
import com.smile.smilelibraries.utilities.ScreenUtil
import com.smile.u2bkaraoke.U2bKaraokeApp.Companion.appCompBuilder
import com.smile.u2bkaraoke.u2bkaok_constants.U2bKKConstants
import com.smile.u2bkaraoke.model.SingerList
import com.smile.u2bkaraoke.adapters.SingerListAdapter
import com.smile.u2bkaraoke.interfaces.U2bKkFunc
import com.smile.u2bkaraoke.retrofit.U2bKkRestApiSync
import com.smile.u2bkaraoke.utilities.U2bKaOkUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SingerListFragment : U2bKKBaseFragment(), RecyclerItemListener {


    companion object {
        private const val TAG = "SingerListFragment"
    }

    @JvmField
    @Inject
    var myViewAdapter: SingerListAdapter? = null
    private var mRecyclerView: RecyclerView? = null
    private var searchEditText: EditText? = null
    private var filterString: String? = null
    private var singerListEmptyTextView: TextView? = null
    private var firstPageButton: Button? = null
    private var previousPageButton: Button? = null
    private var nextPageButton: Button? = null
    private var lastPageButton: Button? = null
    private var pageNoTextView: TextView? = null
    private lateinit var singerList: SingerList
    private var pageNo = 1
    private var pageSize = 13
    private var totalPages = 0
    private var mU2bKkFunc: U2bKkFunc? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        LogUtil.d(TAG, "onCreate")
        super.onCreate(savedInstanceState)
        activity?.let {
            if (it is U2bKkFunc) mU2bKkFunc = it
            LogUtil.d(TAG, "onCreate.u2bKkFunc = $mU2bKkFunc")
        }
        listOf(
            CommonConstants.BACK_FROM_FAVORITES,
            U2bKKConstants.SONG_TO_SINGER,
        ).forEach { key ->
            parentFragmentManager.setFragmentResultListener(key, this) { requestKey, _ ->
                LogUtil.d(TAG, "onCreate.setFragmentResultListener.$requestKey")
                retrieveSingerList()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View? {
        LogUtil.d(TAG, "onCreateView")
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_singer_list,
            container, false)
        return view
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        LogUtil.d(TAG, "onViewCreated")
        textFontSize = ScreenUtil.getPxTextFontSizeNeeded(activity)
        singerList = SingerList()

        view.apply {
            filterString = ""
            searchEditText = findViewById(R.id.singerSearchEditText)
            searchEditText?.let { sEt ->
                ScreenUtil.resizeTextSize(sEt, textFontSize)
                sEt.setText(filterString)
                sEt.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {}
                    override fun onTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {}
                    override fun afterTextChanged(editable: Editable) {
                        LogUtil.d(TAG, "addTextChangedListener.afterTextChanged")
                        val content = editable.toString().trim()
                        filterString = if (content.isEmpty()) "" else "SingNa+$content"
                        LogUtil.d(TAG, "addTextChangedListener.afterTextChanged.filterString = $filterString")
                        pageNo = 1
                        retrieveSingerList(true)
                    }
                })
            }
            singerListEmptyTextView = findViewById(R.id.singerListEmptyTextView)
            ScreenUtil.resizeTextSize(singerListEmptyTextView, textFontSize)
            singerListEmptyTextView?.visibility = View.GONE
            mRecyclerView = findViewById(R.id.singerListRecyclerView)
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
        }

        super.onViewCreated(view, savedInstanceState)

        appCompBuilder
            .recyclerItemListenerModule(this@SingerListFragment)
            .singerArrayListModule(singerList.singers)
            .floatModule(textFontSize).build()
            .inject(this@SingerListFragment)
        mRecyclerView?.setAdapter(myViewAdapter)
        mRecyclerView?.setLayoutManager(LinearLayoutManager(requireContext()))

        // restApi = MyRestApi()
        retrieveSingerList()
    }

    private fun setFucusDirection() {
        LogUtil.d(TAG, "setFucusDirection")
        firstPageButton?.nextFocusUpId = R.id.singerListRecyclerView
        previousPageButton?.nextFocusUpId = R.id.singerListRecyclerView
        nextPageButton?.nextFocusUpId = R.id.singerListRecyclerView
        lastPageButton?.nextFocusUpId = R.id.singerListRecyclerView
        exitImageButton?.nextFocusUpId = R.id.nextPageButton
        showVideoButton?.nextFocusUpId = R.id.nextPageButton
        selectTab?.view?.let { tab ->
            LogUtil.d(TAG, "setFucusDirection.selectTab")
            tab.nextFocusDownId = R.id.singerSearchEditText
            searchEditText?.nextFocusUpId = tab.id
        }
        favoriteTab?.view?.let { tab ->
            tab.nextFocusDownId = R.id.singerSearchEditText
        }
    }

    override fun onResume() {
        LogUtil.d(TAG, "onResume")
        super.onResume()
        setFucusDirection()
    }

    override fun setClickListeners() {
        super.setClickListeners()
        firstPageButton?.setOnClickListener { firstPage() }
        previousPageButton?.setOnClickListener { previousPage() }
        nextPageButton?.setOnClickListener { nextPage() }
        lastPageButton?.setOnClickListener { lastPage() }
    }

    override fun onItemClick(v: View?, position: Int) {
        LogUtil.d(TAG, "onItemClick.position = $position")
        if (position < 0) return
        val act = activity ?: return
        val kkFunc = mU2bKkFunc ?: return
        val fragContainerId = this.id   // container id of the fragment
        val fragManager = act.supportFragmentManager
        singerList.let { list ->
            val singer = list.singers[position]
            LogUtil.d(TAG, "onItemClick.singer.singNa = ${singer.singNa}")
            ScreenUtil.showToast(act, singer.singNa,
                textFontSize,  Toast.LENGTH_SHORT)
            val nFragment = kkFunc.getSongListFragment().apply {
                arguments = Bundle().apply {
                    putInt(U2bKKConstants.ORDERED_FROM, U2bKKConstants.SINGER_ORDER)
                    putString(U2bKKConstants.SONG_LIST_TITLE, singer.singNa)
                    putParcelable(U2bKKConstants.SINGER_PARCELABLE, singer)
                }
            }
            U2bKaOkUtil.beginTransaction(
                fm = fragManager,
                fragContainerId = fragContainerId,
                nFragment = nFragment,
                fragmentTag = null,
                currentFragment = this@SingerListFragment
            )
        }
    }

    @SuppressLint("SetTextI18n", "NotifyDataSetChanged")
    private fun retrieveSingerList(isSearch: Boolean = false) {
        val logStr = "retrieveSingerList"
        LogUtil.d(TAG, "$logStr.filterString = $filterString")
        val act = activity ?: return
        act.lifecycleScope.launch(Dispatchers.Main) {
            mRecyclerView?.visibility = View.GONE
            singerListEmptyTextView?.visibility = View.VISIBLE
            singerListEmptyTextView?.text = act.getString(R.string.loadingString)
            var tempList: SingerList? = null
            withContext(Dispatchers.IO) {
                tempList = U2bKkRestApiSync.getApiSync().getSingers(pageSize, pageNo, "SingNa", filterString)
            }
            withContext(Dispatchers.Main) {
                tempList?.let { sList ->
                    if (sList.singers.isEmpty()) {
                        singerListEmptyTextView?.text = act.getString(R.string.noResultString)
                        singerListEmptyTextView?.visibility = View.VISIBLE
                    } else {
                        singerListEmptyTextView?.visibility = View.GONE
                    }
                } ?: run {
                    tempList = SingerList()
                    singerListEmptyTextView?.text = act.getString(R.string.failedMessage)
                    singerListEmptyTextView?.visibility = View.VISIBLE
                }
                LogUtil.d(TAG, "$logStr.tempList.singers.size = ${tempList?.singers?.size}")
                singerList.singers.clear()
                tempList?.let { tempList ->
                    singerList.pageNo = tempList.pageNo
                    singerList.pageSize = tempList.pageSize
                    singerList.totalRecords = tempList.totalRecords
                    singerList.totalPages = tempList.totalPages
                    singerList.singers.addAll(tempList.singers)
                }
                myViewAdapter?.notifyDataSetChanged()
                updateRecyclerView()
                pageNo = singerList.pageNo
                pageSize = singerList.pageSize
                totalPages = singerList.totalPages
                pageNoTextView?.text = "$pageNo/$totalPages"
                if (isSearch) searchEditText?.post { searchEditText?.requestFocus() }
            }
        }
    }

    private fun updateRecyclerView() {
        singerListEmptyTextView?.visibility = View.GONE
        singerList.let {
            if (it.singers.isEmpty()) {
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
        retrieveSingerList()
    }

    private fun previousPage() {
        pageNo--
        if (pageNo < 1) {
            pageNo = 1
        }
        retrieveSingerList()
    }

    private fun nextPage() {
        pageNo++
        if (pageNo > totalPages) {
            pageNo = totalPages
        }
        retrieveSingerList()
    }

    private fun lastPage() {
        pageNo = -1 // represent last page
        retrieveSingerList()
    }
}
