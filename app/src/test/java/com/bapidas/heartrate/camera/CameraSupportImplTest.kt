package com.bapidas.heartrate.camera

import android.content.Context
import android.os.PowerManager
import com.bapidas.heartrate.core.api.HeartRateCoreEngine
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class CameraSupportImplTest {

    @Mock
    private lateinit var context: Context
    @Mock
    private lateinit var powerManager: PowerManager
    @Mock
    private lateinit var wakeLock: PowerManager.WakeLock
    @Mock
    private lateinit var coreEngine: HeartRateCoreEngine

    private lateinit var cameraSupportImpl: CameraSupportImpl

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        `when`(context.getSystemService(Context.POWER_SERVICE)).thenReturn(powerManager)
        `when`(powerManager.newWakeLock(anyInt(), anyString())).thenReturn(wakeLock)
        cameraSupportImpl = CameraSupportImpl(context, coreEngine)
    }

    @Test
    fun `isCameraInUse returns false initially`() {
        assertEquals(false, cameraSupportImpl.isCameraInUse)
    }
}
