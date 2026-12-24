package com.bapidas.heartrate.camera

import android.content.Context
import com.bapidas.heartrate.core.api.HeartRateCoreEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CameraSupportImpl @Inject constructor(
    @ApplicationContext context: Context,
    coreEngine: HeartRateCoreEngine
) : CameraSupport {

    private val delegate: CameraSupport = CameraNew(context, coreEngine)

    override fun open(): CameraSupport {
        return delegate.open()
    }

    override fun close() {
        delegate.close()
    }

    override val isCameraInUse: Boolean
        get() = delegate.isCameraInUse

    override fun addOnPreviewListener(callBack: PreviewListener) {
        delegate.addOnPreviewListener(callBack)
    }
}
