package ml.docilealligator.infinityforreddit.viewmodels

import androidx.core.graphics.Insets
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ViewGalleryViewModel: ViewModel() {
    private val _insets = MutableLiveData<Insets>()
    val insets: LiveData<Insets> = _insets

    fun setInsets(insets: Insets) {
        _insets.postValue(insets);
    }

    /**
     * Whether the user hid the media chrome for this album. Each pager page draws its own
     * options bar, so the hidden state has to live here: a page created or swiped to after
     * the tap would otherwise come up with the bar showing again.
     */
    private val _chromeHidden = MutableLiveData(false)
    val chromeHidden: LiveData<Boolean> = _chromeHidden

    fun setChromeHidden(hidden: Boolean) {
        if (_chromeHidden.value == hidden) {
            return
        }
        _chromeHidden.value = hidden
    }

    fun isChromeHidden(): Boolean = _chromeHidden.value == true
}
