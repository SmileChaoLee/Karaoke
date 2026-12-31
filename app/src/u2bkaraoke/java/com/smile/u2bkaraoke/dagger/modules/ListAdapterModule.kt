package com.smile.u2bkaraoke.dagger.modules

import com.smile.karaoke.interfaces.RecyclerItemListener
import com.smile.u2bkaraoke.model.Singer
import com.smile.u2bkaraoke.model.Song
import com.smile.u2bkaraoke.adapters.SingerListAdapter
import com.smile.u2bkaraoke.adapters.SongListAdapter
import dagger.Module
import dagger.Provides
import javax.inject.Named
import java.util.ArrayList

@Module
class ListAdapterModule {
    @Provides
    fun songListAdapterProvider(@Named("RecyclerItemListener")listener : RecyclerItemListener?,
                                @Named("SongArrayList")songs : ArrayList<Song>?,
                                @Named("FloatValue")textFontSize : Float?
    ) : SongListAdapter {
        return SongListAdapter(listener!!, songs!!, textFontSize!!)
    }

    @Provides
    fun singerListAdapterProvider(@Named("RecyclerItemListener")listener : RecyclerItemListener?,
                                  @Named("SingerArrayList")singers : ArrayList<Singer>?,
                                  @Named("FloatValue")textFontSize : Float?
    ) : SingerListAdapter {
        return SingerListAdapter(listener!!, singers!!, textFontSize!!)
    }
}